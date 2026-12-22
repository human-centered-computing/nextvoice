package org.hcc.nextvoice;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
@Service
class RepresentativeService {
 record Membership(UUID id,String unitId,String unitName,String unitKind,String userId,String displayName,boolean active,long version){}
 private final UnitRepresentativeRepository reps;private final RepresentativeAuditRepository audit;private final CenterAuthorization auth;private final IdentityDirectory identities;private final UnitDirectory units;private final FeedbackRepository feedback;private final CaseEventRepository events;private final FeedbackService views;private final TransactionTemplate tx;
 RepresentativeService(UnitRepresentativeRepository reps,RepresentativeAuditRepository audit,CenterAuthorization auth,IdentityDirectory identities,UnitDirectory units,FeedbackRepository feedback,CaseEventRepository events,FeedbackService views,TransactionTemplate tx){this.reps=reps;this.audit=audit;this.auth=auth;this.identities=identities;this.units=units;this.feedback=feedback;this.events=events;this.views=views;this.tx=tx;}
 List<IdentityDirectory.Person> people(Jwt jwt,String query){auth.require(jwt,"representatives");return identities.search(query);}
 List<Membership> managed(Jwt jwt,String unit){auth.require(jwt,"representatives");return reps.findByUnitIdOrderByDisplayNameAsc(unit).stream().map(this::view).toList();}
 List<Membership> mine(Jwt jwt){auth.scope(jwt);return reps.findByUserSubjectAndActiveTrue(jwt.getSubject()).stream().map(this::view).toList();}
 Membership add(Jwt jwt,String unit,String user){
  auth.require(jwt,"representatives");var destination=units.destination(unit);var person=identities.user(user);
  try{return tx.execute(status->{UnitRepresentative r=new UnitRepresentative();r.id=UUID.randomUUID();r.unitId=destination.unitId();r.unitName=destination.unitName();r.unitKind=destination.unitKind();r.userSubject=person.id();r.displayName=person.displayName();r.active=true;r.changedAt=Instant.now().truncatedTo(ChronoUnit.MICROS);reps.saveAndFlush(r);record(r,jwt);return view(r);});}
  catch(DataIntegrityViolationException error){throw new ResponseStatusException(HttpStatus.CONFLICT,"representative_already_exists");}
 }
 Membership state(Jwt jwt,UUID id,long version,boolean active){
  auth.require(jwt,"representatives");return tx.execute(status->{var r=reps.locked(id).orElseThrow(()->error(HttpStatus.NOT_FOUND));if(r.version!=version)throw error(HttpStatus.CONFLICT);
   if(r.active!=active){if(active){units.destination(r.unitId);identities.user(r.userSubject);}r.active=active;r.changedAt=Instant.now().truncatedTo(ChronoUnit.MICROS);reps.saveAndFlush(r);record(r,jwt);}return view(r);});
 }
 FeedbackApi.Listing cases(Jwt jwt,int page,int size){
  auth.scope(jwt);if(page<0||page>100000||size<1||size>50)throw error(HttpStatus.BAD_REQUEST);
  var ids=reps.findByUserSubjectAndActiveTrue(jwt.getSubject()).stream().map(r->r.unitId).toList();if(ids.isEmpty())return new FeedbackApi.Listing(List.of(),page,size,0,false);
  var rows=feedback.findByCurrentUnitIdIn(ids,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"caseUpdatedAt","id")));
  return new FeedbackApi.Listing(rows.getContent().stream().map(views::item).toList(),page,size,rows.getTotalElements(),rows.hasNext());
 }
 FeedbackApi.Detail detail(Jwt jwt,UUID id){auth.scope(jwt);return tx.execute(status->{var f=find(id);authorize(jwt,f);return unitView(f);});}
 FeedbackApi.Detail support(Jwt jwt,UUID id,UUID key,long version,String message){
  auth.scope(jwt);if(version<0||message==null||message.strip().length()<10||message.length()>10000)throw error(HttpStatus.BAD_REQUEST);
  String text=message.strip();String hash=hash(jwt.getSubject()+"\u0000"+version+"\u0000"+text);
  try{return tx.execute(status->{var f=find(id);authorize(jwt,f);var prior=events.findByFeedbackIdAndRequestKey(id,key);
   if(prior.isPresent()){if(!hash.equals(prior.get().payloadHash))throw error(HttpStatus.CONFLICT);return unitView(f);}
   if(!f.status.equals("ASSIGNED")||f.caseVersion!=version)throw error(HttpStatus.CONFLICT);
   Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);if(!now.isAfter(f.caseUpdatedAt))now=f.caseUpdatedAt.plus(1,ChronoUnit.MICROS);f.caseUpdatedAt=now;feedback.saveAndFlush(f);
   var e=new CaseEvent();e.id=UUID.randomUUID();e.feedbackId=id;e.requestKey=key;e.payloadHash=hash;e.operation="RESPONDED";e.origin="UNIT";e.audience="CENTER";e.actor=jwt.getSubject();e.message=text;e.unitId=f.currentUnitId;e.unitName=f.currentUnitName;e.unitKind=f.currentUnitKind;e.caseVersion=f.caseVersion;e.createdAt=now;events.saveAndFlush(e);return unitView(f);
  });}catch(DataIntegrityViolationException|ObjectOptimisticLockingFailureException error){throw error(HttpStatus.CONFLICT);}
 }
 private void authorize(Jwt jwt,Feedback f){if(f.currentUnitId==null||reps.authorized(f.currentUnitId,jwt.getSubject()).isEmpty())throw error(HttpStatus.NOT_FOUND);}
 private Feedback find(UUID id){return feedback.findByPublicId(id).orElseThrow(()->error(HttpStatus.NOT_FOUND));}
 private FeedbackApi.Detail unitView(Feedback f){var d=views.detail(f,true);var actions=events.findByFeedbackIdOrderByCaseVersionAsc(f.publicId).stream().filter(e->e.audience.equals("SUBMITTER")||f.currentUnitId.equals(e.unitId)).map(e->new FeedbackApi.Action(e.operation,e.message,e.unitName,e.unitKind,e.createdAt,e.caseVersion,e.audience,e.origin)).toList();return new FeedbackApi.Detail(d.id(),d.trackingNumber(),d.kind(),d.title(),d.description(),d.status(),d.language(),d.createdAt(),d.destination(),d.caseVersion(),d.assignment(),actions,d.createdVia(),d.beneficiaryLabel(),d.closure()==null?null:new FeedbackApi.Closure(d.closure().id(),d.closure().state(),d.closure().requestedAt(),null,null,null,null,0,null),null);}
 private Membership view(UnitRepresentative r){return new Membership(r.id,r.unitId,r.unitName,r.unitKind,r.userSubject,r.displayName,r.active,r.version);}
 private void record(UnitRepresentative r,Jwt jwt){var a=new RepresentativeAudit();a.id=UUID.randomUUID();a.membershipId=r.id;a.actor=jwt.getSubject();a.active=r.active;a.version=r.version;a.createdAt=r.changedAt;audit.save(a);}
 private static ResponseStatusException error(HttpStatus status){return new ResponseStatusException(status,"unit_membership_or_case_state");}
 private static String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception error){throw new IllegalStateException(error);}}
}
