package org.hcc.nextvoice;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.support.TransactionTemplate;
@Component
class ResultDelivery {
 private final ResultOutboxRepository repository;private final ObjectMapper json;private final String base;private final ClientCredentialsToken token;private final TransactionTemplate tx;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build();
 ResultDelivery(ResultOutboxRepository repository,ObjectMapper json,TransactionTemplate tx,@Value("${nextvoice.result.url:}") String base,@Value("${nextvoice.result.token-url:}") String tokenUrl,@Value("${nextvoice.result.client-id:nextvoice-result-writer}") String client,@Value("${nextvoice.result.client-secret:}") String secret){this.repository=repository;this.json=json;this.tx=tx;this.base=base.replaceAll("/$","");this.token=new ClientCredentialsToken(tokenUrl,client,secret,json);}
 @Scheduled(fixedDelayString="${nextvoice.result.interval:5000}") void deliver(){
  if(base.isBlank())return;
  for(var event:repository.findFirst50ByDeliveredAtIsNullOrderByCreatedAtAsc()){
   try{boolean accepted=false;
    for(int attempt=0;attempt<2;attempt++){
     var request=HttpRequest.newBuilder(URI.create(base+"/api/nextresult/assessments/events")).timeout(Duration.ofSeconds(5)).header("Authorization","Bearer "+token.token()).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(event.payload)).build();
     var response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());try(var input=response.body()){
      if(response.statusCode()==401&&attempt==0){token.invalidate();continue;}
      byte[] bytes=input.readNBytes(16385);if(response.statusCode()!=200||bytes.length>16384)break;var ack=json.readTree(bytes);accepted=ack.path("accepted").asBoolean()&&event.id.toString().equals(ack.path("eventId").asText());break;
     }
    }
    if(!accepted)return;
    tx.executeWithoutResult(status->{var current=repository.findById(event.id).orElseThrow();if(current.deliveredAt==null){current.deliveredAt=Instant.now();repository.save(current);}});
   }catch(InterruptedException interrupted){Thread.currentThread().interrupt();return;}catch(Exception unavailable){return;}
  }
 }
}
