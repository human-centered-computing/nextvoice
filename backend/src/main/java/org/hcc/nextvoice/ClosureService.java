package org.hcc.nextvoice;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;
@Service
class ClosureService {
 private final ClosureRepository closures;private final FeedbackRepository cases;private final FeedbackService views;private final ResultOutboxRepository outbox;private final TransactionTemplate tx;private final ObjectMapper json;private final String institution;private final ResultEvents resultEvents;private final IdentityDirectory identities;
 ClosureService(ClosureRepository closures,FeedbackRepository cases,FeedbackService views,ResultOutboxRepository outbox,TransactionTemplate tx,ObjectMapper json,@Value("${nextvoice.nextorg.institution-id}") String institution,ResultEvents resultEvents,IdentityDirectory identities){this.identities=identities;this.resultEvents=resultEvents;this.closures=closures;this.cases=cases;this.views=views;this.outbox=outbox;this.tx=tx;this.json=json;this.institution=institution;}
 FeedbackApi.Detail respond(String owner,UUID id,UUID requestId,UUID key,ClosureApi.Answer answer){
  if(!Set.of("CONFIRM","REVIEW").contains(answer.decision())||!Set.of("RESPONDED","DECLINED","NOT_APPLICABLE").contains(answer.ratingStatus()))bad();
  if(answer.ratingStatus().equals("RESPONDED")?(answer.score()==null||answer.score()<1||answer.score()>10):answer.score()!=null)bad();
  String comment=answer.comment()==null?"":answer.comment().strip();if(answer.decision().equals("REVIEW")&&comment.length()<10)bad();
  String hash=hash(answer.version()+"\u0000"+answer.decision()+"\u0000"+answer.ratingStatus()+"\u0000"+answer.score()+"\u0000"+comment);
  try{return tx.execute(status->{
   var c=closures.locked(requestId).filter(value->value.feedbackId.equals(id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Feedback f=views.find(owner,id);
   if(c.responseKey!=null){if(c.responseKey.equals(key)&&hash.equals(c.responseHash))return views.detail(f);conflict();}
   if(!c.state.equals("REQUESTED")||!f.status.equals("RESOLVED")||f.caseVersion!=answer.version()||closures.findFirstByFeedbackIdOrderByCreatedAtDesc(id).filter(value->value.id.equals(requestId)).isEmpty())conflict();
   identities.user(owner);
   Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(!now.isAfter(f.caseUpdatedAt))now=f.caseUpdatedAt.plus(1,ChronoUnit.MICROS);f.caseUpdatedAt=now;
   c.state=answer.decision().equals("CONFIRM")?"CONFIRMED":"REJECTED";c.respondedAt=now;c.responseKey=key;c.responseHash=hash;c.ratingStatus=answer.ratingStatus();c.score=answer.score();c.comment=comment.isBlank()?null:comment;
   if(c.state.equals("REJECTED")){f.status=f.currentUnitId==null?"RECEIVED":"ASSIGNED";f.resolvedAt=null;}
   cases.saveAndFlush(f);closures.saveAndFlush(c);
   resultEvents.enqueue(c,id,"voice.benefit_assessed.v1");return views.detail(f);
  });}catch(ObjectOptimisticLockingFailureException error){conflict();return null;}
 }
 private static String hash(String text){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 private static void bad(){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_closure_assessment");}
 private static void conflict(){throw new ResponseStatusException(HttpStatus.CONFLICT,"closure_changed_or_answered");}
}
