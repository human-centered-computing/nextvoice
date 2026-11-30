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
    FeedbackService(FeedbackRepository repository,TransactionTemplate transaction) { this.repository=repository;this.transaction=transaction; }
    Created create(String owner,UUID key,FeedbackApi.Create request) {
        String title=request.title().strip(),description=request.description().strip();
        if(title.isBlank()||description.length()<10)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_feedback");
        String hash=hash(request.kind()+"\u0000"+title+"\u0000"+description+"\u0000"+request.language());
        var existing=repository.findByOwnerAndRequestKey(owner,key);
        if(existing.isPresent())return replay(existing.get(),hash);
        Feedback feedback=new Feedback();feedback.publicId=UUID.randomUUID();feedback.owner=owner;feedback.requestKey=key;
        feedback.kind=request.kind().name();feedback.title=title;feedback.description=description;feedback.language=request.language();
        feedback.status="RECEIVED";feedback.createdAt=Instant.now();feedback.payloadHash=hash;
        try { return new Created(transaction.execute(status -> repository.saveAndFlush(feedback)),true); }
        catch(DataIntegrityViolationException error) {
            var duplicate=repository.findByOwnerAndRequestKey(owner,key);
            if(duplicate.isPresent())return replay(duplicate.get(),hash);
            throw error;
        }
    }
    private Created replay(Feedback feedback,String hash) {
        if(!feedback.payloadHash.equals(hash))throw new ResponseStatusException(HttpStatus.CONFLICT,"idempotency_conflict");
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
    FeedbackApi.Item item(Feedback f) {return new FeedbackApi.Item(f.publicId,number(f),f.kind,f.title,f.status,f.language,f.createdAt);}
    FeedbackApi.Detail detail(Feedback f) {return new FeedbackApi.Detail(f.publicId,number(f),f.kind,f.title,f.description,f.status,f.language,f.createdAt);}
    private String number(Feedback f) {return String.format(Locale.ROOT,"NV-%08d",f.id);}
    private static String hash(String value) {
        try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException error) {throw new IllegalStateException(error);}
    }
}
