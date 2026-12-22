package org.hcc.nextvoice;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
class CenterService {
    private final FeedbackRepository feedback;
    private final ClosureRepository closures;
    private final ResultEvents resultEvents;
    private final IdentityDirectory identities;
    private final CaseEventRepository events;
    private final FeedbackService views;
    private final CenterAuthorization authorization;
    private final UnitDirectory units;
    private final TransactionTemplate transaction;
    CenterService(FeedbackRepository feedback,CaseEventRepository events,FeedbackService views,CenterAuthorization authorization,UnitDirectory units,TransactionTemplate transaction,IdentityDirectory identities,ClosureRepository closures,ResultEvents resultEvents){
        this.resultEvents=resultEvents;
        this.closures=closures;
        this.identities=identities;this.feedback=feedback;this.events=events;this.views=views;this.authorization=authorization;this.units=units;this.transaction=transaction;
    }
    java.util.List<IdentityDirectory.Person> people(Jwt identity,String query){authorization.require(identity,"create");return identities.search(query);}
    record NewCase(FeedbackApi.Detail detail,boolean created){}
    NewCase createFor(Jwt identity,String beneficiary,UUID key,FeedbackApi.Create request,CenterApi.IntakeChannel intakeChannel){authorization.require(identity,"create");var result=views.createAs(beneficiary,identity.getSubject(),"NEXTVOICE_CENTER",key,request,intakeChannel,()->identities.user(beneficiary).displayName());return new NewCase(views.detail(result.feedback(),true),result.created());}
    FeedbackApi.Listing list(Jwt identity,String status,int page,int size){
        authorization.require(identity,"view");if(page<0||page>100000||size<1||size>50)bad();
        if(status!=null&&status.isBlank())status=null;
        if(status!=null&&!Set.of("RECEIVED","ASSIGNED","RESOLVED").contains(status))bad();
        var paging=PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt","id"));
        var rows=status==null?feedback.findAll(paging):feedback.findByStatus(status,paging);
        return new FeedbackApi.Listing(rows.getContent().stream().map(views::item).toList(),page,size,rows.getTotalElements(),rows.hasNext());
    }
    FeedbackApi.Detail detail(Jwt identity,UUID id){authorization.require(identity,"view");return views.detail(find(id),true);}
    FeedbackApi.Detail act(Jwt identity,UUID id,UUID key,String operation,long version,String unitId,String message){
        String permission=switch(operation){case "ASSIGNED"->"assign";case "RESPONDED"->"respond";case "RESOLVED"->"resolve";default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST);};
        authorization.require(identity,permission);if(version<0||message==null||message.strip().length()<10||message.length()>10000)bad();
        String text=message.strip();String hash=hash(operation+"\u0000"+version+"\u0000"+(unitId==null?"":unitId)+"\u0000"+text);
        var prior=events.findByFeedbackIdAndRequestKey(id,key);if(prior.isPresent())return replay(id,hash,prior.get());
        FeedbackApi.Destination destination=null;
        if(operation.equals("ASSIGNED")){if(unitId==null||unitId.isBlank())bad();destination=units.destination(unitId);}
        final var selected=destination;
        try{
            transaction.executeWithoutResult(status->{
                Feedback value=find(id);if(value.caseVersion!=version||value.status.equals("RESOLVED"))conflict();
                Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(!now.isAfter(value.caseUpdatedAt))now=value.caseUpdatedAt.plus(1,ChronoUnit.MICROS);value.caseUpdatedAt=now;
                if(selected!=null){value.currentUnitId=selected.unitId();value.currentUnitName=selected.unitName();value.currentUnitKind=selected.unitKind();value.status="ASSIGNED";}
                if(operation.equals("RESOLVED")){value.status="RESOLVED";value.resolvedAt=now;}
                feedback.saveAndFlush(value);
                CaseEvent event=new CaseEvent();event.id=UUID.randomUUID();event.feedbackId=id;event.requestKey=key;event.payloadHash=hash;event.operation=operation;event.message=text;event.audience=operation.equals("ASSIGNED")?"UNIT":"SUBMITTER";event.actor=identity.getSubject();
                event.unitId=value.currentUnitId;event.unitName=value.currentUnitName;event.unitKind=value.currentUnitKind;event.caseVersion=value.caseVersion;event.createdAt=now;events.saveAndFlush(event);
                if(operation.equals("RESOLVED")){var closure=new ClosureRequest();closure.id=UUID.randomUUID();closure.feedbackId=id;closure.requestKey=key;closure.requestedVersion=value.caseVersion;closure.state="REQUESTED";closure.createdAt=now;closures.saveAndFlush(closure);resultEvents.enqueue(closure,id,"voice.closure_invited.v1");}
            });
        }catch(DataIntegrityViolationException|ObjectOptimisticLockingFailureException error){
            var duplicate=events.findByFeedbackIdAndRequestKey(id,key);if(duplicate.isPresent())return replay(id,hash,duplicate.get());conflict();
        }
        return views.detail(find(id),true);
    }
    private FeedbackApi.Detail replay(UUID id,String hash,CaseEvent event){if(!hash.equals(event.payloadHash))conflict();return views.detail(find(id),true);}
    private Feedback find(UUID id){return feedback.findByPublicId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"feedback_not_found"));}
    private static void bad(){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_center_request");}
    private static void conflict(){throw new ResponseStatusException(HttpStatus.CONFLICT,"case_changed_resolved_or_request_conflict");}
    private static String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception impossible){throw new IllegalStateException(impossible);}}
}
