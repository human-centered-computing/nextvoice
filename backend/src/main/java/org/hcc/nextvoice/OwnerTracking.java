package org.hcc.nextvoice;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.criteria.*;
@Service
class OwnerTracking {
 record Counts(long total,long open,long waiting,long closed,long legacyResolved){}
 private final FeedbackRepository feedback;private final FeedbackService views;
 OwnerTracking(FeedbackRepository feedback,FeedbackService views){this.feedback=feedback;this.views=views;}
 FeedbackApi.Listing list(String owner,int page,int size,String query,String kind,String state){if(page<0||page>100000||size<1||size>50||query.length()>100)bad();
  if(!kind.isEmpty()&&!Arrays.stream(FeedbackApi.Kind.values()).anyMatch(k->k.name().equals(kind)))bad();
  if(!Set.of("","OPEN","WAITING_CONFIRMATION","CLOSED","RESOLVED","RECEIVED","ASSIGNED").contains(state))bad();
  Specification<Feedback> scope=(root,q,cb)->cb.equal(root.get("owner"),owner);
  if(!kind.isEmpty())scope=scope.and((root,q,cb)->cb.equal(root.get("kind"),kind));
  if(!state.isEmpty())scope=scope.and(state(state));
  String text=query.strip();if(!text.isEmpty()){
   Long tracking=null;try{if(text.toUpperCase(Locale.ROOT).matches("NV-[0-9]{1,19}"))tracking=Long.parseLong(text.substring(3));}catch(NumberFormatException ignored){}
   final Long number=tracking;String pattern="%"+text.toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";
   scope=scope.and((root,q,cb)->number!=null?cb.equal(root.get("id"),number):cb.or(cb.like(cb.lower(root.get("title")),pattern,'\\'),cb.like(cb.lower(root.get("description")),pattern,'\\')));
  }
  var rows=feedback.findAll(scope,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"caseUpdatedAt","id")));return new FeedbackApi.Listing(rows.getContent().stream().map(views::item).toList(),page,size,rows.getTotalElements(),rows.hasNext());
 }
 Counts counts(String owner){Specification<Feedback> scope=(root,q,cb)->cb.equal(root.get("owner"),owner);return new Counts(feedback.count(scope),feedback.count(scope.and(state("OPEN"))),feedback.count(scope.and(state("WAITING_CONFIRMATION"))),feedback.count(scope.and(state("CLOSED"))),feedback.count(scope.and(state("RESOLVED"))));}
 private Specification<Feedback> state(String state){return (root,q,cb)->{
  if(state.equals("OPEN"))return root.get("status").in("RECEIVED","ASSIGNED");
  if(state.equals("RECEIVED")||state.equals("ASSIGNED"))return cb.equal(root.get("status"),state);
  var latest=q.subquery(java.time.Instant.class);var all=latest.from(ClosureRequest.class);latest.select(cb.greatest(all.<java.time.Instant>get("createdAt"))).where(cb.equal(all.get("feedbackId"),root.get("publicId")));
  var match=q.subquery(UUID.class);var closure=match.from(ClosureRequest.class);match.select(closure.get("id")).where(cb.equal(closure.get("feedbackId"),root.get("publicId")),cb.equal(closure.get("createdAt"),latest),cb.equal(closure.get("state"),state.equals("WAITING_CONFIRMATION")?"REQUESTED":"CONFIRMED"));
  if(state.equals("RESOLVED")){var any=q.subquery(UUID.class);var old=any.from(ClosureRequest.class);any.select(old.get("id")).where(cb.equal(old.get("feedbackId"),root.get("publicId")));return cb.and(cb.equal(root.get("status"),"RESOLVED"),cb.not(cb.exists(any)));}
  return cb.and(cb.equal(root.get("status"),"RESOLVED"),cb.exists(match));
 };}
 private static void bad(){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid_tracking_filter");}
}
