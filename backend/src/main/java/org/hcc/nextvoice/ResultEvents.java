package org.hcc.nextvoice;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
class ResultEvents {
 private final ResultOutboxRepository outbox;private final ObjectMapper json;private final String institution;
 ResultEvents(ResultOutboxRepository outbox,ObjectMapper json,@Value("${nextvoice.nextorg.institution-id}") String institution){this.outbox=outbox;this.json=json;this.institution=institution;}
 void enqueue(ClosureRequest c,UUID feedbackId,String type){var event=new ResultOutbox();event.id=UUID.randomUUID();event.assessmentId=c.id;event.feedbackId=feedbackId;event.createdAt=c.assessmentUpdatedAt==null?c.createdAt:c.assessmentUpdatedAt;
  Map<String,Object> payload=new LinkedHashMap<>();payload.put("eventId",event.id);payload.put("type",type);payload.put("institutionId",institution);payload.put("assessmentId",c.id);payload.put("feedbackId",feedbackId);payload.put("solutionVersion",c.requestedVersion);payload.put("closureDecision",c.state);payload.put("ratingStatus",c.assessmentStatus==null?"INVITED":c.assessmentStatus);payload.put("score",c.score);payload.put("scale","NV-USEFULNESS-1-10-v1");payload.put("method","HUMAN_SELF_REPORT");payload.put("revision",c.assessmentRevision);payload.put("invitedAt",c.createdAt.toString());payload.put("answeredAt",c.assessmentUpdatedAt==null?null:c.assessmentUpdatedAt.toString());
  try{event.payload=json.writeValueAsString(payload);}catch(Exception error){throw new IllegalStateException(error);}outbox.saveAndFlush(event);
 }
}
