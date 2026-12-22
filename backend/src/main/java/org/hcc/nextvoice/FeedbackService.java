package org.hcc.nextvoice;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
class FeedbackService {
    record Created(Feedback feedback, boolean created) { }
    private final FeedbackRepository repository;
    private final TransactionTemplate transaction;
    private final UnitDirectory units;
    private final CaseEventRepository events;
    private final ClosureRepository closures;
    FeedbackService(FeedbackRepository repository,TransactionTemplate transaction,UnitDirectory units,CaseEventRepository events,ClosureRepository closures) { this.closures=closures;this.repository=repository;this.transaction=transaction;this.units=units;this.events=events; }
    Created create(String owner,UUID key,FeedbackApi.Create request,UUID qrProjectId) {return createAs(owner,owner,"SELF",key,request,null,()->null,qrProjectId);}
    Created createAs(String owner,String creator,String via,UUID key,FeedbackApi.Create request,CenterApi.IntakeChannel intakeChannel,java.util.function.Supplier<String> beneficiary) {
        return createAs(owner,creator,via,key,request,intakeChannel,beneficiary,null);
    }
    private Created createAs(String owner,String creator,String via,UUID key,FeedbackApi.Create request,CenterApi.IntakeChannel intakeChannel,java.util.function.Supplier<String> beneficiary,UUID qrProjectId) {
        String title=request.title().strip(),description=request.description().strip();
        if(title.isBlank()||description.length()<10)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_feedback");
        String base=request.kind()+"\u0000"+title+"\u0000"+description+"\u0000"+request.language();
        String hash=hash(base+"\u0000"+(request.unitId()==null ? "" : request.unitId()));
        String legacyHash="SELF".equals(via)&&request.unitId()==null?hash(base):null;
        if(!"SELF".equals(via))hash=hash(via+"\u0000"+creator+"\u0000"+owner+"\u0000"+hash);
        if(qrProjectId!=null){hash=hash(hash+"\u0000QR\u0000"+request.qrPresetId()+"\u0000"+qrProjectId);legacyHash=null;}
        if(intakeChannel!=null)hash=hash(hash+"\u0000"+intakeChannel.name());
        var existing=repository.findByCreatedByAndRequestKey(creator,key);
        if(existing.isPresent())return replay(existing.get(),hash,legacyHash);
        String beneficiaryName=beneficiary.get();
        var destination=units.destination(request.unitId());
        Feedback feedback=new Feedback();feedback.publicId=UUID.randomUUID();feedback.owner=owner;feedback.requestKey=key;feedback.createdBy=creator;feedback.createdVia=via;feedback.beneficiaryLabel=beneficiaryName;feedback.intakeChannel=intakeChannel==null?null:intakeChannel.name();
        feedback.qrProjectId=qrProjectId;
        feedback.kind=request.kind().name();feedback.title=title;feedback.description=description;feedback.language=request.language();
        feedback.status="RECEIVED";feedback.createdAt=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);feedback.payloadHash=hash;feedback.caseUpdatedAt=feedback.createdAt;
        feedback.unitId=destination.unitId();feedback.unitName=destination.unitName();feedback.unitKind=destination.unitKind();feedback.destinationType=destination.type();feedback.destinationId=destination.id();
        try { return new Created(transaction.execute(status -> repository.saveAndFlush(feedback)),true); }
        catch(DataIntegrityViolationException error) {
            var duplicate=repository.findByCreatedByAndRequestKey(creator,key);
            if(duplicate.isPresent())return replay(duplicate.get(),hash,legacyHash);
            throw error;
        }
    }
    private Created replay(Feedback feedback,String hash,String legacyHash) {
        if(!feedback.payloadHash.equals(hash)&&!(legacyHash!=null&&"SELF".equals(feedback.createdVia)&&legacyHash.equals(feedback.payloadHash)))throw new ResponseStatusException(HttpStatus.CONFLICT,"idempotency_conflict");
        return new Created(feedback,false);
    }
    Feedback find(String owner,UUID id) {
        return repository.findByPublicIdAndOwner(id,owner).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"feedback_not_found"));
    }
    FeedbackApi.Listing list(String owner,int page,int size) {
        if(page<0||page>100000||size<1||size>50)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_page");
        var records=repository.findByOwnerOrderByCreatedAtDescIdDesc(owner,PageRequest.of(page,size));
        return new FeedbackApi.Listing(records.getContent().stream().map(this::item).toList(),page,size,records.getTotalElements(),records.hasNext());
    }
    FeedbackApi.Item item(Feedback f) {return new FeedbackApi.Item(f.publicId,number(f),f.kind,f.title,f.status,f.language,f.createdAt,new FeedbackApi.Destination(f.destinationType,f.destinationId,f.unitId,f.unitName,f.unitKind),f.caseVersion,assignment(f),f.createdVia,f.beneficiaryLabel,closures.findFirstByFeedbackIdOrderByCreatedAtDesc(f.publicId).map(c->c.state).orElse(null),f.intakeChannel);}
    FeedbackApi.Detail detail(Feedback f) {return detail(f,false);}
    FeedbackApi.Detail detail(Feedback f,boolean center) {return new FeedbackApi.Detail(f.publicId,number(f),f.kind,f.title,f.description,f.status,f.language,f.createdAt,new FeedbackApi.Destination(f.destinationType,f.destinationId,f.unitId,f.unitName,f.unitKind),f.caseVersion,assignment(f),events.findByFeedbackIdOrderByCaseVersionAsc(f.publicId).stream().filter(event->center||!"CENTER".equals(event.audience)).map(event->new FeedbackApi.Action(event.operation,center||!"UNIT".equals(event.audience)?event.message:null,event.unitName,event.unitKind,event.createdAt,event.caseVersion,event.audience,event.origin)).toList(),f.createdVia,f.beneficiaryLabel,closure(f),f.intakeChannel);}
    private FeedbackApi.Closure closure(Feedback f){return closures.findFirstByFeedbackIdOrderByCreatedAtDesc(f.publicId).map(c->new FeedbackApi.Closure(c.id,c.state,c.createdAt,c.respondedAt,c.assessmentStatus==null?c.ratingStatus:c.assessmentStatus,c.score,c.comment,c.assessmentRevision,c.assessmentUpdatedAt)).orElse(null);}
    private FeedbackApi.Destination assignment(Feedback f){return f.currentUnitId==null?null:new FeedbackApi.Destination("UNIT",f.currentUnitId,f.currentUnitId,f.currentUnitName,f.currentUnitKind);}
    private String number(Feedback f) {return String.format(Locale.ROOT,"NV-%08d",f.id);}
    private static String hash(String value) {
        try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException error) {throw new IllegalStateException(error);}
    }
}
