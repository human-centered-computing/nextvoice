package org.hcc.nextvoice;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;
@Service
class ClosureService {
 private final ClosureRepository closures;private final FeedbackRepository cases;private final FeedbackService views;private final TransactionTemplate tx;private final ResultEvents resultEvents;private final OwnerIdentity identities;private final AssessmentRevisionRepository revisions;
 ClosureService(ClosureRepository closures,FeedbackRepository cases,FeedbackService views,TransactionTemplate tx,ResultEvents resultEvents,OwnerIdentity identities,AssessmentRevisionRepository revisions){this.revisions=revisions;this.identities=identities;this.resultEvents=resultEvents;this.closures=closures;this.cases=cases;this.views=views;this.tx=tx;}
 FeedbackApi.Detail respond(Jwt identity,UUID id,UUID requestId,UUID key,ClosureApi.Answer answer){
  String owner=identity.getSubject();
  if(!Set.of("CONFIRM","REVIEW").contains(answer.decision())||!Set.of("RESPONDED","DECLINED","NOT_APPLICABLE").contains(answer.ratingStatus()))bad();
  if(answer.ratingStatus().equals("RESPONDED")?(answer.score()==null||answer.score()<1||answer.score()>10):answer.score()!=null)bad();
  String comment=answer.comment()==null?"":answer.comment().strip();if(answer.decision().equals("REVIEW")&&comment.length()<10)bad();
  String hash=hash(answer.version()+"\u0000"+answer.decision()+"\u0000"+answer.ratingStatus()+"\u0000"+answer.score()+"\u0000"+comment);
  try{return tx.execute(status->{
   var c=closures.locked(requestId).filter(value->value.feedbackId.equals(id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Feedback f=views.find(owner,id);
   if(c.responseKey!=null){if(c.responseKey.equals(key)&&hash.equals(c.responseHash))return views.detail(f);conflict();}
   if(!c.state.equals("REQUESTED")||!f.status.equals("RESOLVED")||f.caseVersion!=answer.version()||closures.findFirstByFeedbackIdOrderByCreatedAtDesc(id).filter(value->value.id.equals(requestId)).isEmpty())conflict();
   identities.verify(identity);
   Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(!now.isAfter(f.caseUpdatedAt))now=f.caseUpdatedAt.plus(1,ChronoUnit.MICROS);f.caseUpdatedAt=now;
   c.state=answer.decision().equals("CONFIRM")?"CONFIRMED":"REJECTED";c.respondedAt=now;c.responseKey=key;c.responseHash=hash;c.assessmentStatus=answer.ratingStatus();c.ratingStatus=answer.ratingStatus();c.assessmentRevision=1;c.assessmentUpdatedAt=now;c.score=answer.score();c.comment=comment.isBlank()?null:comment;
   if(c.state.equals("REJECTED")){f.status=f.currentUnitId==null?"RECEIVED":"ASSIGNED";f.resolvedAt=null;}
   cases.saveAndFlush(f);closures.saveAndFlush(c);record(c,key,hash);
   resultEvents.enqueue(c,id,"voice.benefit_assessed.v1");return views.detail(f);
  });}catch(ObjectOptimisticLockingFailureException error){conflict();return null;}
 }

 FeedbackApi.Detail amend(Jwt identity,UUID id,UUID requestId,UUID key,ClosureApi.Amendment answer){
  String owner=identity.getSubject();
  if(!Set.of("RESPONDED","DECLINED","NOT_APPLICABLE","WITHDRAWN").contains(answer.ratingStatus()))bad();
  if(answer.ratingStatus().equals("RESPONDED")?(answer.score()==null||answer.score()<1||answer.score()>10):answer.score()!=null)bad();
  String comment=answer.ratingStatus().equals("WITHDRAWN")?"":answer.comment()==null?"":answer.comment().strip();
  String hash=hash("AMEND\u0000"+answer.revision()+"\u0000"+answer.ratingStatus()+"\u0000"+answer.score()+"\u0000"+comment);
  return tx.execute(status->{var c=closures.locked(requestId).filter(value->value.feedbackId.equals(id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Feedback f=views.find(owner,id);
   var prior=revisions.findByRequestIdAndRequestKey(requestId,key);if(prior.isPresent()){if(!prior.get().payloadHash.equals(hash))conflict();return views.detail(f);}
   if(c.respondedAt==null||c.assessmentRevision!=answer.revision())conflict();identities.verify(identity);
   Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(c.assessmentUpdatedAt!=null&&!now.isAfter(c.assessmentUpdatedAt))now=c.assessmentUpdatedAt.plus(1,ChronoUnit.MICROS);
   c.assessmentRevision++;c.assessmentUpdatedAt=now;c.assessmentStatus=answer.ratingStatus();c.ratingStatus=answer.ratingStatus().equals("WITHDRAWN")?"DECLINED":answer.ratingStatus();c.score=answer.score();c.comment=comment.isBlank()?null:comment;
   closures.saveAndFlush(c);record(c,key,hash);resultEvents.enqueue(c,id,answer.ratingStatus().equals("WITHDRAWN")?"voice.benefit_withdrawn.v1":"voice.benefit_revised.v1");return views.detail(f);
  });
 }
 java.util.List<FeedbackApi.Closure> history(String owner,UUID id){views.find(owner,id);return closures.findByFeedbackIdOrderByCreatedAtDesc(id).stream().map(c->new FeedbackApi.Closure(c.id,c.state,c.createdAt,c.respondedAt,c.assessmentStatus,c.score,c.comment,c.assessmentRevision,c.assessmentUpdatedAt)).toList();}
 java.util.List<java.util.Map<String,Object>> revisions(String owner,UUID id,UUID requestId){views.find(owner,id);var c=closures.findById(requestId).filter(value->value.feedbackId.equals(id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));return revisions.findByRequestIdOrderByRevisionAsc(c.id).stream().map(r->{java.util.Map<String,Object> row=new java.util.LinkedHashMap<>();row.put("revision",r.revision);row.put("ratingStatus",r.ratingStatus);row.put("score",r.score);row.put("comment",r.comment);row.put("createdAt",r.createdAt);return row;}).toList();}
 private void record(ClosureRequest c,UUID key,String hash){var revision=new AssessmentRevision();revision.requestId=c.id;revision.revision=c.assessmentRevision;revision.requestKey=key;revision.payloadHash=hash;revision.ratingStatus=c.assessmentStatus;revision.score=c.score;revision.comment=c.comment;revision.createdAt=c.assessmentUpdatedAt;revisions.saveAndFlush(revision);}
 private static String hash(String text){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 private static void bad(){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_closure_assessment");}
 private static void conflict(){throw new ResponseStatusException(HttpStatus.CONFLICT,"closure_changed_or_answered");}
}
