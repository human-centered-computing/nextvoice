package org.hcc.nextvoice;
import java.util.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
class OwnerActions {
 private final FeedbackService views;private final FeedbackRepository feedback;private final CaseEventRepository events;private final TransactionTemplate tx;private final ClosureRepository closures;
 OwnerActions(FeedbackService views,FeedbackRepository feedback,CaseEventRepository events,TransactionTemplate tx,ClosureRepository closures){this.closures=closures;this.views=views;this.feedback=feedback;this.events=events;this.tx=tx;}
 FeedbackApi.Detail act(String owner,UUID id,UUID key,String operation,long version,String message){
  if(version<0||message==null||message.strip().length()<10||message.length()>10000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  views.find(owner,id);String text=message.strip();String hash=hash(owner+"\u0000"+operation+"\u0000"+version+"\u0000"+text);
  var prior=events.findByFeedbackIdAndRequestKey(id,key);if(prior.isPresent())return replay(owner,id,hash,prior.get());
  try{tx.executeWithoutResult(status->{var f=views.find(owner,id);if(f.caseVersion!=version||(operation.equals("REOPEN")?!f.status.equals("RESOLVED"):f.status.equals("RESOLVED")))conflict();
   if(operation.equals("REOPEN")&&closures.findFirstByFeedbackIdOrderByCreatedAtDesc(id).map(c->c.state.equals("REQUESTED")).orElse(false))conflict();
   Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(!now.isAfter(f.caseUpdatedAt))now=f.caseUpdatedAt.plus(1,ChronoUnit.MICROS);f.caseUpdatedAt=now;
   if(operation.equals("REOPEN")){f.status=f.currentUnitId==null?"RECEIVED":"ASSIGNED";f.resolvedAt=null;}
   feedback.saveAndFlush(f);var event=new CaseEvent();event.id=UUID.randomUUID();event.feedbackId=id;event.requestKey=key;event.payloadHash=hash;event.operation="RESPONDED";event.audience="SUBMITTER";event.origin="OWNER";event.message=text;event.actor=owner;event.unitId=f.currentUnitId;event.unitName=f.currentUnitName;event.unitKind=f.currentUnitKind;event.caseVersion=f.caseVersion;event.createdAt=now;events.saveAndFlush(event);
  });}catch(ObjectOptimisticLockingFailureException|DataIntegrityViolationException failed){var duplicate=events.findByFeedbackIdAndRequestKey(id,key);if(duplicate.isPresent())return replay(owner,id,hash,duplicate.get());conflict();}
  return views.detail(views.find(owner,id));
 }
 private FeedbackApi.Detail replay(String owner,UUID id,String hash,CaseEvent event){if(!hash.equals(event.payloadHash))conflict();return views.detail(views.find(owner,id));}
 private static String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 private static void conflict(){throw new ResponseStatusException(HttpStatus.CONFLICT,"feedback_changed_or_action_not_available");}
}
