package org.hcc.nextvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.StreamReadConstraints;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class IdentityDirectory {
    record Person(String id,String username,String displayName){}
    @JsonIgnoreProperties(ignoreUnknown=true)
    record User(String id,String username,String firstName,String lastName,Boolean enabled,String serviceAccountClientId){}
    private final String base;
    private final IdentityReaderToken tokens;
    private final ObjectMapper json;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build();
    IdentityDirectory(@Value("${nextvoice.identity.admin-url}") String base,IdentityReaderToken tokens,ObjectMapper json){this.base=base.replaceAll("/$","");this.tokens=tokens;this.json=tools.jackson.databind.json.JsonMapper.builder(tools.jackson.core.json.JsonFactory.builder().streamReadConstraints(StreamReadConstraints.builder().maxDocumentLength(1_048_576).maxStringLength(20000).maxNestingDepth(12).build()).build()).configureForJackson2().build();}
    boolean configured(){return !base.isBlank();}
    List<Person> search(String query){
        if(query==null||query.strip().length()<2||query.length()>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"identity_search_minimum_two_characters");
        byte[] body=fetch("/users?search="+URLEncoder.encode(query.strip(),StandardCharsets.UTF_8)+"&max=20&briefRepresentation=true");
        try{return Arrays.stream(json.readValue(body,User[].class)).filter(this::eligible).limit(20).map(this::person).toList();}catch(Exception invalid){throw unavailable();}
    }
    Person user(String id){
        byte[] body=fetch("/users/"+URLEncoder.encode(id,StandardCharsets.UTF_8));
        try{User user=json.readValue(body,User.class);if(!eligible(user)||!id.equals(user.id()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"beneficiary_unavailable");return person(user);}
        catch(ResponseStatusException rejected){throw rejected;}catch(Exception invalid){throw unavailable();}
    }
    private boolean eligible(User user){return Boolean.TRUE.equals(user.enabled())&&user.id()!=null&&user.username()!=null&&!user.username().isBlank()&&user.serviceAccountClientId()==null&&!user.username().toLowerCase(Locale.ROOT).startsWith("service-account-");}
    private Person person(User user){String name=((user.firstName()==null?"":user.firstName())+" "+(user.lastName()==null?"":user.lastName())).strip();if(name.isBlank())name=user.username();return new Person(user.id(),user.username(),name.substring(0,name.offsetByCodePoints(0,Math.min(name.codePointCount(0,name.length()),200))));}
    private byte[] fetch(String path){
        try{
            if(base.isBlank())throw new IllegalStateException("Identity lookup not configured");
            for(int attempt=0;attempt<2;attempt++){
                var request=HttpRequest.newBuilder(URI.create(base+path)).timeout(Duration.ofSeconds(3)).header("Authorization","Bearer "+tokens.token()).header("Accept","application/json").GET().build();
                var response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
                try(var input=response.body()){
                    if(response.statusCode()==401&&attempt==0){tokens.invalidate();continue;}
                    if(response.statusCode()==404)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"beneficiary_unavailable");
                    if(response.statusCode()!=200)throw new IllegalStateException("Identity lookup unavailable");byte[] body=input.readNBytes(1_048_577);if(body.length>1_048_576)throw new IllegalStateException("Identity response too large");return body;
                }
            }
        }catch(ResponseStatusException rejected){throw rejected;}catch(InterruptedException interrupted){Thread.currentThread().interrupt();throw unavailable();}catch(Exception failure){throw unavailable();}
        throw unavailable();
    }
    private static ResponseStatusException unavailable(){return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"identity_directory_unavailable");}
}
