package org.hcc.nextvoice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.StreamReadConstraints;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;

/** A dedicated workload credential, never the submitter's identity. */
@Service
class OrgReaderToken {
    private final String endpoint,client,secret;
    private final ObjectMapper json;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build();
    private String cached;
    private Instant expires=Instant.EPOCH;
    OrgReaderToken(@Value("${nextvoice.nextorg.token-url}") String endpoint,@Value("${nextvoice.nextorg.client-id}") String client,
                   @Value("${nextvoice.nextorg.client-secret}") String secret,ObjectMapper json){
        this.endpoint=endpoint;this.client=client;this.secret=secret;this.json=json.copy();
        this.json.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxStringLength(16384).maxDocumentLength(32768).maxNestingDepth(8).build());
    }
    synchronized void invalidate(){cached=null;expires=Instant.EPOCH;}
    synchronized String token() throws Exception {
        if(cached!=null&&Instant.now().isBefore(expires))return cached;
        if(endpoint.isBlank()||client.isBlank()||secret.isBlank())throw new IllegalStateException("Organization reader not configured");
        URI uri=URI.create(endpoint);
        if(!java.util.Set.of("http","https").contains(uri.getScheme())||uri.getHost()==null||uri.getUserInfo()!=null)throw new IllegalStateException("Invalid token endpoint");
        String body="grant_type=client_credentials&client_id="+encode(client)+"&client_secret="+encode(secret);
        var request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(3)).header("Content-Type","application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
        try(var input=response.body()){
            if(response.statusCode()!=200)throw new IllegalStateException("Organization reader unavailable");
            var bytes=input.readNBytes(32769);if(bytes.length>32768)throw new IllegalStateException("Token response too large");
            var result=json.readTree(bytes);String token=result.path("access_token").asText();long lifetime=result.path("expires_in").asLong();
            if(token.isBlank()||token.length()>16384||!"Bearer".equalsIgnoreCase(result.path("token_type").asText())||lifetime<=0)throw new IllegalStateException("Invalid reader token response");
            cached=token;expires=Instant.now().plusSeconds(Math.max(0,Math.min(lifetime,300)-15));return cached;
        }
    }
    private static String encode(String value){return URLEncoder.encode(value,StandardCharsets.UTF_8);}
}
