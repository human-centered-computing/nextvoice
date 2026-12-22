package org.hcc.nextvoice;

import tools.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.*;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.*;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="nextvoice.independent-review.enabled=true") @AutoConfigureMockMvc @ActiveProfiles("test")
@Import(FeedbackApiTests.Tokens.class)
class FeedbackApiTests {
    static final String ISSUER="https://identity.example.invalid/realms/test";
    static final RSAKey KEY=key();
    static RSAKey key() {
        try {var generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);var pair=generator.generateKeyPair();
            return new RSAKey.Builder((RSAPublicKey)pair.getPublic()).privateKey((RSAPrivateKey)pair.getPrivate()).keyID("synthetic-test-key").build();}
        catch(GeneralSecurityException e) {throw new IllegalStateException(e);}
    }
    @TestConfiguration static class Tokens {
        @Bean JwtDecoder jwtDecoder() throws Exception {
            var decoder=NimbusJwtDecoder.withPublicKey(KEY.toRSAPublicKey()).build();
            decoder.setJwtValidator(SecurityConfiguration.validators(ISSUER,"nextvoice-api"));return decoder;
        }
    }
    static final String CATALOG="{\"institutionId\":\"synthetic.example\",\"units\":[{\"id\":\"faculty-a\",\"name\":\"Synthetic Faculty\",\"parentId\":null,\"active\":true,\"selectable\":true,\"category\":\"ACADEMIC\",\"kind\":\"UNIT\"},{\"id\":\"program-a\",\"name\":\"Synthetic Program\",\"parentId\":null,\"active\":true,\"selectable\":true,\"category\":\"PROGRAMS\",\"kind\":\"PROGRAM\"},{\"id\":\"inactive\",\"name\":\"Inactive Unit\",\"parentId\":null,\"active\":false,\"selectable\":true,\"category\":\"ACADEMIC\",\"kind\":\"UNIT\"},{\"id\":\"category\",\"name\":\"Category\",\"parentId\":null,\"active\":true,\"selectable\":false,\"category\":\"ACADEMIC\",\"kind\":\"CATEGORY\"}]}";
    static final AtomicInteger directoryStatus=new AtomicInteger(200);
    static final AtomicReference<String> directoryBody=new AtomicReference<>(CATALOG);
    static final String BENEFICIARY="11111111-1111-4111-8111-111111111111";
    static final AtomicInteger identityStatus=new AtomicInteger(200);
    static final java.util.concurrent.atomic.AtomicBoolean beneficiaryEnabled=new java.util.concurrent.atomic.AtomicBoolean(true);
    static HttpServer directory;
    static final AtomicInteger tokenStatus=new AtomicInteger(200),tokenRequests=new AtomicInteger(),directory401s=new AtomicInteger();
    static final AtomicReference<String> issuedToken=new AtomicReference<>(),lastDirectoryBearer=new AtomicReference<>();
    @DynamicPropertySource static void directoryProperties(DynamicPropertyRegistry properties) throws Exception {
        directory=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        directory.createContext("/api/nextorg/routing-targets",exchange->{
            lastDirectoryBearer.set(exchange.getRequestHeaders().getFirst("Authorization"));
            if(directory401s.getAndUpdate(value->Math.max(0,value-1))>0||!("Bearer "+issuedToken.get()).equals(lastDirectoryBearer.get())){exchange.sendResponseHeaders(401,-1);exchange.close();return;}
            byte[] data=directoryBody.get().getBytes(StandardCharsets.UTF_8);exchange.getResponseHeaders().add("Content-Type","application/json");
            exchange.sendResponseHeaders(directoryStatus.get(),data.length);exchange.getResponseBody().write(data);exchange.close();
        });
        directory.createContext("/token",exchange->{
            String form=new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
            if(!form.contains("grant_type=client_credentials")||!form.contains("client_id=synthetic-reader")||!form.contains("client_secret=synthetic-secret")){exchange.sendResponseHeaders(400,-1);exchange.close();return;}
            issuedToken.set("synthetic-reader-"+tokenRequests.incrementAndGet());
            byte[] response=("{\"access_token\":\""+issuedToken.get()+"\",\"token_type\":\"Bearer\",\"expires_in\":300}").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(tokenStatus.get(),response.length);exchange.getResponseBody().write(response);exchange.close();
        });
        directory.createContext("/identity-token",exchange->{
            String form=new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
            if(!form.contains("client_id=synthetic-identity-reader")||!form.contains("client_secret=synthetic-identity-secret")){exchange.sendResponseHeaders(400,-1);exchange.close();return;}
            byte[] bytes="{\"access_token\":\"synthetic-identity-token\",\"token_type\":\"Bearer\",\"expires_in\":300}".getBytes(StandardCharsets.UTF_8);exchange.sendResponseHeaders(200,bytes.length);exchange.getResponseBody().write(bytes);exchange.close();
        });
        directory.createContext("/identity/users",exchange->{
            if(!"Bearer synthetic-identity-token".equals(exchange.getRequestHeaders().getFirst("Authorization"))){exchange.sendResponseHeaders(401,-1);exchange.close();return;}
            String user="{\"id\":\""+BENEFICIARY+"\",\"username\":\"synthetic-beneficiary\",\"firstName\":\"Synthetic\",\"lastName\":\"Beneficiary\",\"enabled\":"+beneficiaryEnabled.get()+",\"email\":\"private@example.invalid\",\"attributes\":{\"privateField\":[\"not returned\"]}}";
            String body=exchange.getRequestURI().getPath().equals("/identity/users")?"["+user+",{\"id\":\"technical\",\"username\":\"service-account-test\",\"enabled\":true,\"serviceAccountClientId\":\"technical-client\"}]":user;
            byte[] bytes=body.getBytes(StandardCharsets.UTF_8);exchange.sendResponseHeaders(identityStatus.get(),bytes.length);exchange.getResponseBody().write(bytes);exchange.close();
        });
        directory.createContext("/api/nextproject/projects", exchange->{
            String[] path=exchange.getRequestURI().getPath().split("/");
            if(path.length!=6||!"qr-target".equals(path[5])||exchange.getRequestHeaders().getFirst("Authorization")==null){
                exchange.sendResponseHeaders(403,-1);exchange.close();return;}
            var body=("{\"id\":\""+path[4]+"\"}").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200,body.length);exchange.getResponseBody().write(body);exchange.close();
        });
        properties.add("NEXTVOICE_QR_PROJECT_URL",()->"http://127.0.0.1:"+directory.getAddress().getPort());
        directory.start();properties.add("nextvoice.nextorg.token-url",()->"http://127.0.0.1:"+directory.getAddress().getPort()+"/token");
        properties.add("nextvoice.identity.admin-url",()->"http://127.0.0.1:"+directory.getAddress().getPort()+"/identity");
        properties.add("nextvoice.identity.token-url",()->"http://127.0.0.1:"+directory.getAddress().getPort()+"/identity-token");
        properties.add("nextvoice.identity.client-id",()->"synthetic-identity-reader");properties.add("nextvoice.identity.client-secret",()->"synthetic-identity-secret");
        properties.add("nextvoice.nextorg.client-id",()->"synthetic-reader");properties.add("nextvoice.nextorg.client-secret",()->"synthetic-secret");
        properties.add("nextvoice.nextorg.url",()->"http://127.0.0.1:"+directory.getAddress().getPort());
    }
    @AfterAll static void stopDirectory() {if(directory!=null)directory.stop(0);}
    @Autowired MockMvc mvc;
    @Autowired org.springframework.jdbc.core.simple.JdbcClient reviewJdbc;
    @Autowired ObjectMapper json;
    @Autowired FeedbackRepository repository;
    @Autowired CaseEventRepository caseEvents;
    @Autowired OrgReaderToken readerTokens;
    @Autowired IdentityReaderToken identityTokens;
    @Autowired ClosureRepository closures;
    @Autowired AssessmentRevisionRepository assessmentRevisions;
    @Autowired ResultOutboxRepository resultOutbox;
    @Autowired UnitRepresentativeRepository representatives;
    @Autowired RepresentativeAuditRepository representativeAudit;
    @BeforeEach void clean() {reviewJdbc.sql("DELETE FROM voice_feedback_qr_presets").update();reviewJdbc.sql("DELETE FROM voice_independent_reviews").update();resultOutbox.deleteAll();assessmentRevisions.deleteAll();closures.deleteAll();representativeAudit.deleteAll();representatives.deleteAll();caseEvents.deleteAll();repository.deleteAll();directoryStatus.set(200);directoryBody.set(CATALOG);readerTokens.invalidate();identityTokens.invalidate();identityStatus.set(200);beneficiaryEnabled.set(true);tokenStatus.set(200);tokenRequests.set(0);directory401s.set(0);issuedToken.set(null);lastDirectoryBearer.set(null);}
    String token(String owner) {return token(owner,ISSUER,"nextvoice-api",Instant.now().plusSeconds(600));}
    String token(String owner,String issuer,String audience,Instant expires) {
        var encoder=new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(KEY)));
        var claims=JwtClaimsSet.builder().issuer(issuer).subject(owner).audience(List.of(audience)).issuedAt(expires.minusSeconds(600)).expiresAt(expires).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(),claims)).getTokenValue();
    }
    String body(String title) throws Exception {return json.writeValueAsString(Map.of("kind","PROBLEM","title",title,"description","Synthetic feedback used only in tests.","language","en"));}
    String create(String owner,UUID key,String body,int status) throws Exception {
        return mvc.perform(post("/api/nextvoice/feedback").header("Authorization","Bearer "+token(owner)).header("Idempotency-Key",key)
            .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().is(status)).andReturn().getResponse().getContentAsString();
    }
    @Test void anyAuthenticatedParticipantCanSubmitAndTrack() throws Exception {
        var submitted=json.readTree(create("participant-a",UUID.randomUUID(),body("An individual issue"),201));
        assertTrue(submitted.get("trackingNumber").asText().startsWith("NV-"));
        assertEquals("RECEIVED",submitted.get("status").asText());assertFalse(submitted.has("owner"));
        mvc.perform(get("/api/nextvoice/feedback/"+submitted.get("id").asText()).header("Authorization","Bearer "+token("participant-a")))
            .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
            .andExpect(jsonPath("$.description").value("Synthetic feedback used only in tests."));
    }
    @Test void anonymousCannotReadOrSubmit() throws Exception {
        mvc.perform(get("/api/nextvoice/feedback")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/nextvoice/feedback").contentType(MediaType.APPLICATION_JSON).content(body("No identity"))).andExpect(status().isUnauthorized());
    }
    @Test void otherUserCannotReadOrListTheRecord() throws Exception {
        var record=json.readTree(create("participant-a",UUID.randomUUID(),body("Private entry"),201));
        mvc.perform(get("/api/nextvoice/feedback/"+record.get("id").asText()).header("Authorization","Bearer "+token("participant-b"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/nextvoice/feedback").header("Authorization","Bearer "+token("participant-b"))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }
    @Test void replayCreatesOneRecordAndConflictIsRejected() throws Exception {
        UUID key=UUID.randomUUID();String original=create("participant-a",key,body("Same request"),201);
        assertEquals(json.readTree(original).get("id"),json.readTree(create("participant-a",key,body("Same request"),200)).get("id"));
        create("participant-a",key,body("Changed request"),409);assertEquals(1,repository.count());
        create("participant-b",key,body("Another owner"),201);assertEquals(2,repository.count());
    }
    @Test void concurrentRetryProducesOneRecord() throws Exception {
        UUID key=UUID.randomUUID();String content=body("Concurrent request");var start=new CountDownLatch(1);
        try(var executor=Executors.newFixedThreadPool(2)) {
            Callable<Integer> submit=()->{start.await();return mvc.perform(post("/api/nextvoice/feedback").header("Authorization","Bearer "+token("participant-a"))
                .header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(content)).andReturn().getResponse().getStatus();};
            var one=executor.submit(submit);var two=executor.submit(submit);start.countDown();
            var results=List.of(one.get(10,TimeUnit.SECONDS),two.get(10,TimeUnit.SECONDS));
            assertTrue(results.contains(201));assertTrue(results.stream().allMatch(s->s==200||s==201));assertEquals(1,repository.count());
        }
    }
    @Test void validatesContentAndRejectsForgedOwner() throws Exception {
        create("participant-a",UUID.randomUUID(),body(" "),400);
        create("participant-a",UUID.randomUUID(),body("x".repeat(161)),400);
        var forged=json.readTree(body("Forged identity"));((tools.jackson.databind.node.ObjectNode)forged).put("owner","participant-b");
        create("participant-a",UUID.randomUUID(),json.writeValueAsString(forged),400);assertEquals(0,repository.count());
    }
    @Test void rejectsWrongIssuerAudienceExpiredAndMissingSubject() throws Exception {
        for(String invalid:List.of(token("participant-a","https://other.example.invalid","nextvoice-api",Instant.now().plusSeconds(600)),
            token("participant-a",ISSUER,"other-api",Instant.now().plusSeconds(600)),token("participant-a",ISSUER,"nextvoice-api",Instant.now().minusSeconds(120)),token("",ISSUER,"nextvoice-api",Instant.now().plusSeconds(600)))) {
            mvc.perform(get("/api/nextvoice/feedback").header("Authorization","Bearer "+invalid)).andExpect(status().isUnauthorized());
        }
    }
    @Test void doesNotAcceptUnsignedToken() throws Exception {
        mvc.perform(get("/api/nextvoice/feedback").header("Authorization","Bearer eyJhbGciOiJub25lIn0.eyJzdWIiOiJhIn0.")).andExpect(status().isUnauthorized());
    }
    @Test void boundsPaginationAndPreservesStableOrdering() throws Exception {
        create("participant-a",UUID.randomUUID(),body("First entry"),201);create("participant-a",UUID.randomUUID(),body("Second entry"),201);
        mvc.perform(get("/api/nextvoice/feedback?size=1").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.hasNext").value(true)).andExpect(jsonPath("$.items[0].title").value("Second entry"));
        mvc.perform(get("/api/nextvoice/feedback?size=10000").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isBadRequest());
    }
    @Test void healthDoesNotExposeRecordsAndUnsupportedOperationsAreUnavailable() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.components").doesNotExist());
        mvc.perform(delete("/api/nextvoice/feedback/"+UUID.randomUUID()).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isMethodNotAllowed());
    }
    @Test void appreciationAndThanksAreExplicitKindsAndUnselectedRoutesCentrally() throws Exception {
        for(String kind:List.of("APPRECIATION","THANKS")) {
            var data=json.readTree(body("Positive feedback"));((tools.jackson.databind.node.ObjectNode)data).put("kind",kind);
            var result=json.readTree(create("participant-a",UUID.randomUUID(),json.writeValueAsString(data),201));
            assertEquals(kind,result.get("kind").asText());assertEquals("CENTRAL",result.at("/destination/type").asText());
            assertEquals("central-feedback",result.at("/destination/id").asText());assertTrue(result.at("/destination/unitId").isNull());
        }
    }
    String routed(String id) throws Exception {
        var data=(tools.jackson.databind.node.ObjectNode)json.readTree(body("Unit feedback"));data.put("unitId",id);return json.writeValueAsString(data);
    }
    @Test void acceptsOnlyActiveSelectableNextOrgEntriesAndPreservesTheirKinds() throws Exception {
        var unit=json.readTree(create("participant-a",UUID.randomUUID(),routed("faculty-a"),201));
        assertEquals("Synthetic Faculty",unit.at("/destination/unitName").asText());assertEquals("UNIT",unit.at("/destination/unitKind").asText());
        var program=json.readTree(create("participant-a",UUID.randomUUID(),routed("program-a"),201));
        assertEquals("PROGRAM",program.at("/destination/unitKind").asText());
        for(String invalid:List.of("missing","inactive","category"))create("participant-a",UUID.randomUUID(),routed(invalid),400);
        assertEquals(2,repository.count());
    }
    @Test void directoryOutageDoesNotPreventCentralIntakeButNeverSilentlyReroutesSelectedUnit() throws Exception {
        directoryStatus.set(503);create("participant-a",UUID.randomUUID(),routed("faculty-a"),503);
        create("participant-a",UUID.randomUUID(),body("Central feedback still works"),201);assertEquals(1,repository.count());
    }
    @Test void rejectsForeignInstitutionDirectoryAndRetainsIdempotentUnitSnapshot() throws Exception {
        UUID key=UUID.randomUUID();var first=json.readTree(create("participant-a",key,routed("faculty-a"),201));
        directoryStatus.set(503);var replay=json.readTree(create("participant-a",key,routed("faculty-a"),200));
        assertEquals(first,replay);create("participant-a",key,body("Different routing"),409);
        directoryStatus.set(200);directoryBody.set(CATALOG.replace("synthetic.example","other.example"));
        create("participant-a",UUID.randomUUID(),routed("faculty-a"),503);assertEquals(1,repository.count());
    }

    @Test void userWithoutOrgRolesUsesOnlyCachedWorkloadTokenForTargets() throws Exception {
        for(int i=0;i<2;i++)mvc.perform(get("/api/nextvoice/units").header("Authorization","Bearer "+token("ordinary-participant"))).andExpect(status().isOk());
        assertEquals(1,tokenRequests.get());assertEquals("Bearer synthetic-reader-1",lastDirectoryBearer.get());
        assertNotEquals("Bearer "+token("ordinary-participant"),lastDirectoryBearer.get());
    }
    @Test void readerTokenFailureLeavesCentralIntakeAvailableAndDoesNotLeakSecret() throws Exception {
        tokenStatus.set(503);String failed=create("participant-a",UUID.randomUUID(),routed("faculty-a"),503);
        assertFalse(failed.contains("synthetic-secret"));assertFalse(failed.contains("synthetic-reader-"));
        create("participant-a",UUID.randomUUID(),body("Central despite reader outage"),201);assertEquals(1,repository.count());
    }
    @Test void revokedReaderTokenIsRefreshedOnceWithoutForwardingUserIdentity() throws Exception {
        directory401s.set(1);create("participant-a",UUID.randomUUID(),routed("faculty-a"),201);
        assertEquals(2,tokenRequests.get());assertEquals("Bearer synthetic-reader-2",lastDirectoryBearer.get());
    }
    String operator(String scope,String... roles){return operatorAs("synthetic-center-operator",scope,roles);}
    String operatorAs(String subject,String scope,String... roles){
        var encoder=new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(KEY)));
        var claims=JwtClaimsSet.builder().issuer(ISSUER).subject(subject).audience(List.of("nextvoice-api")).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(600)).claim("institution_id",scope).claim("realm_access",Map.of("roles",List.of(roles))).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(),claims)).getTokenValue();
    }
    String operator(){return operator("synthetic.example","nextvoice.center.view","nextvoice.center.assign","nextvoice.center.respond","nextvoice.center.resolve","nextvoice.center.create");}
    tools.jackson.databind.JsonNode newCase() throws Exception{return json.readTree(create("participant-a",UUID.randomUUID(),body("Center test feedback"),201));}
    String action(String identity,String id,String operation,UUID key,Map<String,Object> data,int expected) throws Exception{
        return mvc.perform(post("/api/nextvoice/center/feedback/"+id+"/"+operation).header("Authorization","Bearer "+identity).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(data))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
    }
    private static final String REVIEW_QUEUE="/api/nextvoice/center/independent-reviews";
    private org.springframework.test.web.servlet.ResultActions requestReview(String subject,String path,UUID key,long version,String reason) throws Exception {
        return mvc.perform(post(path).header("Authorization","Bearer "+token(subject)).header("Idempotency-Key",key)
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("version",version,"reason",reason))));
    }
    @Test void independentReviewOwnerRequestIsSeparateVersionedAndIdempotent() throws Exception {
        String id=newCase().get("id").asText();
        String path="/api/nextvoice/feedback/"+id+"/independent-reviews";
        String reason="The final response should be reviewed independently.";
        UUID key=UUID.randomUUID();
        requestReview("participant-a",path,key,0,reason).andExpect(status().isConflict());
        action(operator(),id,"resolve",UUID.randomUUID(),Map.of("version",0,"message","The original center provided a resolution."),200);
        requestReview("participant-b",path,key,1,reason).andExpect(status().isNotFound());
        requestReview("participant-a",path,key,0,reason).andExpect(status().isConflict());
        requestReview("participant-a",path,key,1,"too short").andExpect(status().isBadRequest());
        String first=requestReview("participant-a",path,key,1,reason).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control","no-store")).andExpect(jsonPath("$.resolutionVersion").value(1))
            .andExpect(jsonPath("$.owner").doesNotExist()).andReturn().getResponse().getContentAsString();
        assertEquals(json.readTree(first),json.readTree(requestReview("participant-a",path,key,1,reason).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()));
        requestReview("participant-a",path,key,1,"A changed reason for independent review.").andExpect(status().isConflict());
        requestReview("participant-a",path,UUID.randomUUID(),1,reason).andExpect(status().isConflict());
        mvc.perform(get(path).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(path).header("Authorization","Bearer "+token("participant-b"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("participant-a")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.caseVersion").value(1)).andExpect(jsonPath("$.status").value("RESOLVED"));
        assertEquals(1,caseEvents.count());
        assertEquals(1,closures.count());
    }
    @Test void independentQueueExcludesOriginalRespondersDecidersAndOwnersEvenWithRole() throws Exception {
        String id=newCase().get("id").asText();
        action(operatorAs("earlier-responder","synthetic.example","nextvoice.center.view","nextvoice.center.respond"),id,"respond",UUID.randomUUID(),
            Map.of("version",0,"message","The first responder provided a substantial response."),200);
        action(operator(),id,"resolve",UUID.randomUUID(),Map.of("version",1,"message","Original decider finished the case resolution."),200);
        requestReview("participant-a","/api/nextvoice/feedback/"+id+"/independent-reviews",UUID.randomUUID(),2,"The original decision requires independent review.").andExpect(status().isOk());
        String[] roles={"nextvoice.center.view","nextvoice.center.independent-review"};
        mvc.perform(get(REVIEW_QUEUE).header("Authorization","Bearer "+operator())).andExpect(status().isForbidden());
        mvc.perform(get(REVIEW_QUEUE).header("Authorization","Bearer "+operatorAs("independent","another.example",roles))).andExpect(status().isForbidden());
        for(String excluded:List.of("participant-a","synthetic-center-operator","earlier-responder")) {
            mvc.perform(get(REVIEW_QUEUE).header("Authorization","Bearer "+operatorAs(excluded,"synthetic.example",roles)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        }
        mvc.perform(get(REVIEW_QUEUE+"?size=1").header("Authorization","Bearer "+operatorAs("independent","synthetic.example",roles)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.items[0].feedbackId").value(id))
            .andExpect(jsonPath("$.items[0].actor").doesNotExist()).andExpect(jsonPath("$.hasNext").value(false));
    }
    @Test void centerRequiresExactViewActionAndInstitutionPermissions() throws Exception{
        String id=newCase().get("id").asText();
        for(String unauthorized:List.of(token("participant-a"),operator("synthetic.example","nextlife.admin"),operator("other.example","nextvoice.center.view")))
            mvc.perform(get("/api/nextvoice/center/feedback").header("Authorization","Bearer "+unauthorized)).andExpect(status().isForbidden());
        Map<String,Object> assignment=Map.of("version",0,"unitId","faculty-a","message","Forward to the responsible institution unit.");
        action(operator("synthetic.example","nextvoice.center.view"),id,"assign",UUID.randomUUID(),assignment,403);
        action(operator("synthetic.example","nextvoice.center.assign"),id,"assign",UUID.randomUUID(),assignment,403);
        action(operator("synthetic.example","nextvoice.center.view","nextvoice.center.assign"),id,"resolve",UUID.randomUUID(),Map.of("version",0,"message","An authorized resolution is required."),403);
        assertEquals(0,caseEvents.count());
    }
    @Test void centerCanResolveDirectlyAndOnlyOwnerSeesTheResponseWithoutActorIdentity() throws Exception{
        String id=newCase().get("id").asText();String message="The issue was resolved directly by the institution center.";
        var resolved=json.readTree(action(operator(),id,"resolve",UUID.randomUUID(),Map.of("version",0,"message",message),200));
        assertEquals("RESOLVED",resolved.get("status").asText());assertEquals(1,resolved.get("caseVersion").asInt());assertTrue(resolved.get("assignment").isNull());
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.events[0].message").value(message)).andExpect(jsonPath("$.events[0].actor").doesNotExist());
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("participant-b"))).andExpect(status().isNotFound());
    }
    @Test void centerAssignmentResponseAndResolutionPreserveOriginalDestinationAndHistory() throws Exception{
        String id=newCase().get("id").asText();
        var assigned=json.readTree(action(operator(),id,"assign",UUID.randomUUID(),Map.of("version",0,"unitId","program-a","message","The program is responsible for investigating this issue."),200));
        assertEquals("ASSIGNED",assigned.get("status").asText());assertEquals("CENTRAL",assigned.at("/destination/type").asText());assertEquals("PROGRAM",assigned.at("/assignment/unitKind").asText());
        assertEquals("UNIT",assigned.at("/events/0/audience").asText());assertTrue(assigned.at("/events/0/message").asText().contains("investigating"));
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.events[0].audience").value("UNIT")).andExpect(jsonPath("$.events[0].message").isEmpty()).andExpect(jsonPath("$.events[0].unitName").isNotEmpty());
        var response=json.readTree(action(operator(),id,"respond",UUID.randomUUID(),Map.of("version",1,"message","The program has received the case and is investigating."),200));assertEquals("ASSIGNED",response.get("status").asText());assertEquals(2,response.get("caseVersion").asInt());
        UUID key=UUID.randomUUID();Map<String,Object> finish=Map.of("version",2,"message","The program completed the remedy and verified the outcome.");
        var resolved=json.readTree(action(operator(),id,"resolve",key,finish,200));assertEquals(3,resolved.get("events").size());assertEquals(3,resolved.get("caseVersion").asInt());assertEquals("RESOLVED",resolved.get("status").asText());
        directoryStatus.set(503);assertEquals(resolved,json.readTree(action(operator(),id,"resolve",key,finish,200)));
        action(operator(),id,"respond",UUID.randomUUID(),Map.of("version",3,"message","Resolved cases require an explicit future reopening workflow."),409);
        assertEquals(3,caseEvents.count());
    }
    @Test void centerRetriesDoNotDuplicateActionsAndStaleOrChangedRequestsAreRejected() throws Exception{
        String id=newCase().get("id").asText();UUID key=UUID.randomUUID();Map<String,Object> request=Map.of("version",0,"unitId","faculty-a","message","Please investigate this case within the responsible faculty.");
        var assigned=json.readTree(action(operator(),id,"assign",key,request,200));directoryStatus.set(503);
        assertEquals(assigned,json.readTree(action(operator(),id,"assign",key,request,200)));assertEquals(1,caseEvents.count());
        action(operator(),id,"assign",key,Map.of("version",0,"unitId","faculty-a","message","A different request cannot reuse the prior operation key."),409);
        action(operator(),id,"respond",UUID.randomUUID(),Map.of("version",0,"message","A stale operator must refresh the current case revision."),409);
        assertEquals(1,caseEvents.count());
    }
    @Test void centerQueueIsPagedAndDoesNotChangePersonalTrackingScope() throws Exception{
        newCase();create("participant-b",UUID.randomUUID(),body("Another private case"),201);
        mvc.perform(get("/api/nextvoice/center/feedback?size=1&status=RECEIVED").header("Authorization","Bearer "+operator())).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get("/api/nextvoice/feedback").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/nextvoice/center/feedback?status=INVALID").header("Authorization","Bearer "+operator())).andExpect(status().isBadRequest());
    }
    @Test void concurrentCenterOperatorsCannotOverwriteTheSameCaseRevision() throws Exception{
        String id=newCase().get("id").asText();var start=new CountDownLatch(1);String identity=operator();
        try(var executor=Executors.newFixedThreadPool(2)){
            Callable<Integer> update=()->{start.await();return mvc.perform(post("/api/nextvoice/center/feedback/"+id+"/respond").header("Authorization","Bearer "+identity).header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0,\"message\":\"Concurrent operator response must not overwrite another action.\"}")).andReturn().getResponse().getStatus();};
            var first=executor.submit(update);var second=executor.submit(update);start.countDown();var statuses=List.of(first.get(10,TimeUnit.SECONDS),second.get(10,TimeUnit.SECONDS));assertTrue(statuses.contains(200));assertTrue(statuses.contains(409));assertEquals(1,caseEvents.count());
        }
    }
    @Test void centerCreatesForValidatedRegisteredOwnerWithAutomaticProvenanceAndReplay() throws Exception{
        UUID key=UUID.randomUUID();String data=json.writeValueAsString(Map.of("beneficiaryId",BENEFICIARY,"intakeChannel","PHONE","feedback",json.readTree(body("On behalf of registered beneficiary"))));
        var first=mvc.perform(post("/api/nextvoice/center/feedback").header("Authorization","Bearer "+operator()).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isCreated()).andExpect(jsonPath("$.createdVia").value("NEXTVOICE_CENTER")).andExpect(jsonPath("$.intakeChannel").value("PHONE")).andExpect(jsonPath("$.beneficiaryLabel").value("Synthetic Beneficiary")).andExpect(jsonPath("$.createdBy").doesNotExist()).andReturn().getResponse().getContentAsString();
        var record=json.readTree(first);String id=record.get("id").asText();
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token(BENEFICIARY))).andExpect(status().isOk()).andExpect(jsonPath("$.createdVia").value("NEXTVOICE_CENTER"));
        mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("synthetic-center-operator"))).andExpect(status().isNotFound());
        identityStatus.set(503);
        String replay=mvc.perform(post("/api/nextvoice/center/feedback").header("Authorization","Bearer "+operator()).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(json.readTree(first),json.readTree(replay));assertEquals(1,repository.count());assertEquals("synthetic-center-operator",repository.findAll().get(0).createdBy);
    }
    @Test void beneficiaryLookupIsMinimalScopedAndExcludesWorkloadsOrDisabledAccounts() throws Exception{
        mvc.perform(get("/api/nextvoice/center/feedback/beneficiaries?query=sy").header("Authorization","Bearer "+token("ordinary-author"))).andExpect(status().isForbidden());
        String response=mvc.perform(get("/api/nextvoice/center/feedback/beneficiaries?query=sy").header("Authorization","Bearer "+operator())).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(BENEFICIARY)).andReturn().getResponse().getContentAsString();
        assertFalse(response.contains("email"));assertFalse(response.contains("attributes"));assertFalse(response.contains("privateField"));
        beneficiaryEnabled.set(false);String data=json.writeValueAsString(Map.of("beneficiaryId",BENEFICIARY,"feedback",json.readTree(body("Disabled beneficiary"))));
        mvc.perform(post("/api/nextvoice/center/feedback").header("Authorization","Bearer "+operator()).header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isBadRequest());assertEquals(0,repository.count());
    }
    @Test void usersCannotForgeCenterOriginAndCenterCreateIsAnIndependentPermission() throws Exception{
        var forged=(tools.jackson.databind.node.ObjectNode)json.readTree(body("Forged center provenance"));forged.put("createdVia","NEXTVOICE_CENTER");create("participant-a",UUID.randomUUID(),json.writeValueAsString(forged),400);
        String data=json.writeValueAsString(Map.of("beneficiaryId",BENEFICIARY,"feedback",json.readTree(body("No create permission"))));
        mvc.perform(post("/api/nextvoice/center/feedback").header("Authorization","Bearer "+operator("synthetic.example","nextvoice.center.view","nextvoice.center.resolve")).header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(data)).andExpect(status().isForbidden());assertEquals(0,repository.count());
    }
    @Test void preRoutingSelfSubmissionKeysRemainReplayableButCannotChangeDestination() throws Exception{
        UUID key=UUID.randomUUID();String title="Legacy retry compatibility";String content=body(title);var first=json.readTree(create("participant-a",key,content,201));
        Feedback row=repository.findByCreatedByAndRequestKey("participant-a",key).orElseThrow();
        String legacy="PROBLEM\u0000"+title+"\u0000Synthetic feedback used only in tests.\u0000en";
        row.payloadHash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(legacy.getBytes(StandardCharsets.UTF_8)));repository.saveAndFlush(row);
        assertEquals(first.get("id"),json.readTree(create("participant-a",key,content,200)).get("id"));
        var changed=(tools.jackson.databind.node.ObjectNode)json.readTree(content);changed.put("unitId","faculty-a");create("participant-a",key,json.writeValueAsString(changed),409);
    }
    String representative(String user,String scope){
        var encoder=new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(KEY)));
        var claims=JwtClaimsSet.builder().issuer(ISSUER).subject(user).audience(List.of("nextvoice-api")).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(600)).claim("institution_id",scope).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(),claims)).getTokenValue();
    }
    String representativeManager(){return operator("synthetic.example","nextvoice.center.view","nextvoice.center.representatives");}
    tools.jackson.databind.JsonNode addRepresentative(String unit) throws Exception{
        return json.readTree(mvc.perform(post("/api/nextvoice/center/representatives").header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("unitId",unit,"userId",BENEFICIARY)))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }
    @Test void onlyExplicitCenterManagerCanMaintainRegisteredActiveUnitRepresentatives() throws Exception{
        String body=json.writeValueAsString(Map.of("unitId","faculty-a","userId",BENEFICIARY));
        mvc.perform(post("/api/nextvoice/center/representatives").header("Authorization","Bearer "+operator()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/nextvoice/center/representatives").header("Authorization","Bearer "+operator("other.example","nextvoice.center.view","nextvoice.center.representatives")).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        beneficiaryEnabled.set(false);mvc.perform(post("/api/nextvoice/center/representatives").header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());beneficiaryEnabled.set(true);
        var membership=addRepresentative("faculty-a");assertTrue(membership.get("active").asBoolean());assertEquals(1,representativeAudit.count());
        mvc.perform(post("/api/nextvoice/center/representatives").header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
        mvc.perform(put("/api/nextvoice/center/representatives/"+membership.get("id").asText()).header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0,\"active\":false}")).andExpect(status().isOk());
        assertEquals(2,representativeAudit.count());mvc.perform(put("/api/nextvoice/center/representatives/"+membership.get("id").asText()).header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0,\"active\":true}")).andExpect(status().isConflict());
    }
    @Test void representativeCanSupportOnlyCurrentAssignedUnitAndCannotReplyResolveOrReadOtherUnitNotes() throws Exception{
        var membership=addRepresentative("program-a");String rep=representative(BENEFICIARY,"synthetic.example");String id=newCase().get("id").asText();
        mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+rep)).andExpect(status().isNotFound());
        action(operator(),id,"assign",UUID.randomUUID(),Map.of("version",0,"unitId","faculty-a","message","Private message to the other faculty."),200);
        action(operator(),id,"assign",UUID.randomUUID(),Map.of("version",1,"unitId","program-a","message","Please investigate within the selected program."),200);
        var detail=json.readTree(mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+rep)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());assertEquals(1,detail.get("events").size());
        mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+representative("other-person","synthetic.example"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+representative(BENEFICIARY,"other.example"))).andExpect(status().isForbidden());
        UUID key=UUID.randomUUID();String note="{\"version\":2,\"message\":\"Internal program remedy proposal for the Center.\"}";
        for(int attempt=0;attempt<2;attempt++)mvc.perform(post("/api/nextvoice/representative/feedback/"+id+"/support").header("Authorization","Bearer "+rep).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(note)).andExpect(status().isOk()).andExpect(jsonPath("$.caseVersion").value(3));
        assertEquals(3,caseEvents.count());mvc.perform(get("/api/nextvoice/feedback/"+id).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.events.length()").value(2));
        mvc.perform(get("/api/nextvoice/center/feedback/"+id).header("Authorization","Bearer "+operator())).andExpect(status().isOk()).andExpect(jsonPath("$.events[2].audience").value("CENTER"));
        action(rep,id,"resolve",UUID.randomUUID(),Map.of("version",3,"message","The representative cannot close this case."),403);
        action(rep,id,"respond",UUID.randomUUID(),Map.of("version",3,"message","The representative cannot directly reply to the owner."),403);
        mvc.perform(put("/api/nextvoice/center/representatives/"+membership.get("id").asText()).header("Authorization","Bearer "+representativeManager()).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0,\"active\":false}")).andExpect(status().isOk());
        mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+rep)).andExpect(status().isNotFound());
        mvc.perform(post("/api/nextvoice/representative/feedback/"+id+"/support").header("Authorization","Bearer "+rep).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(note)).andExpect(status().isNotFound());
    }

    tools.jackson.databind.JsonNode closureCase()throws Exception{var created=json.readTree(create(BENEFICIARY,UUID.randomUUID(),body("Synthetic human closure"),201));return json.readTree(action(operator(),created.get("id").asText(),"resolve",UUID.randomUUID(),Map.of("version",0,"message","A proposed remedy ready for the owner to evaluate."),200));}
    String answer(tools.jackson.databind.JsonNode record,String owner,UUID key,Map<String,Object> answer,int expected)throws Exception{return mvc.perform(post("/api/nextvoice/feedback/"+record.get("id").asText()+"/closure/"+record.at("/closure/id").asText()).header("Authorization","Bearer "+token(owner)).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(answer))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();}
    @Test void humanOwnerConfirmsAndRatesWithoutDuplicateEvidence()throws Exception{var record=closureCase();assertEquals("REQUESTED",record.at("/closure/state").asText());assertEquals(1,resultOutbox.count());var body=Map.<String,Object>of("version",1,"decision","CONFIRM","ratingStatus","RESPONDED","score",8,"comment","This remedy was useful to me.");answer(record,"other-person",UUID.randomUUID(),body,404);UUID key=UUID.randomUUID();var confirmed=json.readTree(answer(record,BENEFICIARY,key,body,200));assertEquals("CONFIRMED",confirmed.at("/closure/state").asText());assertEquals(8,confirmed.at("/closure/score").asInt());assertEquals(2,resultOutbox.count());assertEquals(confirmed,json.readTree(answer(record,BENEFICIARY,key,body,200)));assertEquals(2,resultOutbox.count());answer(record,BENEFICIARY,UUID.randomUUID(),body,409);assertFalse(resultOutbox.findAll().getLast().payload.contains("comment"));}
    @Test void declineDoesNotBecomeZeroAndReviewReopensCase()throws Exception{var record=closureCase();var body=Map.<String,Object>of("version",1,"decision","REVIEW","ratingStatus","DECLINED","comment","The proposed solution did not meet my needs.");var reviewed=json.readTree(answer(record,BENEFICIARY,UUID.randomUUID(),body,200));assertEquals("RECEIVED",reviewed.get("status").asText());assertEquals("REJECTED",reviewed.at("/closure/state").asText());assertTrue(reviewed.at("/closure/score").isNull());assertEquals(2,resultOutbox.count());var requested=json.readTree(action(operator(),record.get("id").asText(),"resolve",UUID.randomUUID(),Map.of("version",2,"message","An improved remedy after human review."),200));assertNotEquals(record.at("/closure/id"),requested.at("/closure/id"));assertEquals(2,closures.count());}
    @Test void invalidScoresAndNonHumanIdentityCannotSubmitBenefit()throws Exception{var record=closureCase();for(Object score:List.of(0,11,8.5)){var body=Map.<String,Object>of("version",1,"decision","CONFIRM","ratingStatus","RESPONDED","score",score);answer(record,BENEFICIARY,UUID.randomUUID(),body,400);}answer(record,BENEFICIARY,UUID.randomUUID(),Map.of("version",1,"decision","CONFIRM","ratingStatus","DECLINED","score",8),400);beneficiaryEnabled.set(false);answer(record,BENEFICIARY,UUID.randomUUID(),Map.of("version",1,"decision","CONFIRM","ratingStatus","DECLINED"),400);assertEquals("REQUESTED",closures.findAll().getFirst().state);assertEquals(1,resultOutbox.count());}
    @Test void projectSourceRequiresExactCenterProjectOperationAndScope()throws Exception{String id=newCase().get("id").asText();mvc.perform(get("/api/nextvoice/integration/feedback/"+id).header("Authorization","Bearer "+operator())).andExpect(status().isForbidden());mvc.perform(get("/api/nextvoice/integration/feedback/"+id).header("Authorization","Bearer "+operator("synthetic.example","nextvoice.center.view","nextvoice.center.projects"))).andExpect(status().isOk()).andExpect(jsonPath("$.feedbackId").value(id)).andExpect(jsonPath("$.description").doesNotExist());}

    @Test void unitRepresentativeSeesClosureStateButNotOwnersRatingOrComment()throws Exception{
        addRepresentative("program-a");var created=json.readTree(create(BENEFICIARY,UUID.randomUUID(),body("Private benefit assessment"),201));String id=created.get("id").asText();action(operator(),id,"assign",UUID.randomUUID(),Map.of("version",0,"unitId","program-a","message","Please support the remedy within the program."),200);var requested=json.readTree(action(operator(),id,"resolve",UUID.randomUUID(),Map.of("version",1,"message","The proposed remedy is ready for owner confirmation."),200));answer(requested,BENEFICIARY,UUID.randomUUID(),Map.of("version",2,"decision","CONFIRM","ratingStatus","RESPONDED","score",9,"comment","A private owner assessment comment."),200);
        mvc.perform(get("/api/nextvoice/representative/feedback/"+id).header("Authorization","Bearer "+representative(BENEFICIARY,"synthetic.example"))).andExpect(status().isOk()).andExpect(jsonPath("$.closure.state").value("CONFIRMED")).andExpect(jsonPath("$.closure.score").isEmpty()).andExpect(jsonPath("$.closure.comment").isEmpty());
    }


    String ownerAction(String id,String owner,String operation,long version,UUID key,int expected)throws Exception{return mvc.perform(post("/api/nextvoice/feedback/"+id+"/"+operation).header("Authorization","Bearer "+token(owner)).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("version",version,"message","Additional information from the record owner.")))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();}
    @Test void ownerFollowupIsImmutableScopedAndReplaySafe()throws Exception{
        var record=newCase();String id=record.get("id").asText();UUID key=UUID.randomUUID();ownerAction(id,"participant-b","supplements",0,key,404);
        var updated=json.readTree(ownerAction(id,"participant-a","supplements",0,key,200));assertEquals("OWNER",updated.at("/events/0/origin").asText());assertEquals(record.get("description"),updated.get("description"));
        ownerAction(id,"participant-a","supplements",0,key,200);assertEquals(1,caseEvents.count());ownerAction(id,"participant-a","supplements",0,UUID.randomUUID(),409);ownerAction(id,"participant-a","reopen",1,UUID.randomUUID(),409);
    }
    @Test void ownerReopensConfirmedCaseButUsesClosureReplyWhilePending()throws Exception{
        var record=closureCase();String id=record.get("id").asText();ownerAction(id,BENEFICIARY,"reopen",1,UUID.randomUUID(),409);
        var confirmed=json.readTree(answer(record,BENEFICIARY,UUID.randomUUID(),Map.of("version",1,"decision","CONFIRM","ratingStatus","DECLINED"),200));
        var reopened=json.readTree(ownerAction(id,BENEFICIARY,"reopen",confirmed.get("caseVersion").asLong(),UUID.randomUUID(),200));assertEquals("RECEIVED",reopened.get("status").asText());assertEquals("CONFIRMED",reopened.at("/closure/state").asText());
        mvc.perform(get("/api/nextvoice/feedback/summary").header("Authorization","Bearer "+token(BENEFICIARY))).andExpect(status().isOk()).andExpect(jsonPath("$.open").value(1)).andExpect(jsonPath("$.closed").value(0));
    }
    @Test void trackingFiltersCountsAndSearchNeverCrossOwners()throws Exception{
        var own=newCase();create("participant-b",UUID.randomUUID(),body("Center test feedback"),201);
        for(String query:List.of("Center test",own.get("trackingNumber").asText()))mvc.perform(get("/api/nextvoice/feedback").param("query",query).param("state","OPEN").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/nextvoice/feedback").param("query","%").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        mvc.perform(get("/api/nextvoice/feedback").param("state","CLOSED").header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        var pending=closureCase();mvc.perform(get("/api/nextvoice/feedback").param("state","WAITING_CONFIRMATION").header("Authorization","Bearer "+token(BENEFICIARY))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }
    String amend(tools.jackson.databind.JsonNode record,String owner,UUID key,Map<String,Object> body,int expected)throws Exception{return mvc.perform(put("/api/nextvoice/feedback/"+record.get("id").asText()+"/closure/"+record.at("/closure/id").asText()+"/assessment").header("Authorization","Bearer "+token(owner)).header("Idempotency-Key",key).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();}
    @Test void assessmentCorrectionsAndWithdrawalKeepPrivateRevisionHistory()throws Exception{
        var record=closureCase();answer(record,BENEFICIARY,UUID.randomUUID(),Map.of("version",1,"decision","CONFIRM","ratingStatus","RESPONDED","score",8),200);
        var correction=Map.<String,Object>of("revision",1,"ratingStatus","RESPONDED","score",9,"comment","A private corrected assessment.");UUID key=UUID.randomUUID();amend(record,"other-person",key,correction,404);
        var corrected=json.readTree(amend(record,BENEFICIARY,key,correction,200));assertEquals(2,corrected.at("/closure/assessmentRevision").asInt());assertEquals(9,corrected.at("/closure/score").asInt());amend(record,BENEFICIARY,key,correction,200);amend(record,BENEFICIARY,UUID.randomUUID(),correction,409);
        var withdrawn=json.readTree(amend(record,BENEFICIARY,UUID.randomUUID(),Map.of("revision",2,"ratingStatus","WITHDRAWN"),200));assertEquals("WITHDRAWN",withdrawn.at("/closure/ratingStatus").asText());assertTrue(withdrawn.at("/closure/score").isNull());assertEquals("CONFIRMED",withdrawn.at("/closure/state").asText());assertEquals(3,assessmentRevisions.count());assertEquals(4,resultOutbox.count());
        String history="/api/nextvoice/feedback/"+record.get("id").asText()+"/closure/"+record.at("/closure/id").asText()+"/revisions";
        mvc.perform(get(history).header("Authorization","Bearer "+token("other-person"))).andExpect(status().isNotFound());mvc.perform(get(history).header("Authorization","Bearer "+token(BENEFICIARY))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
        assertTrue(resultOutbox.findAll().stream().noneMatch(e->e.payload.contains("private corrected")));
    }

    @Test void qrKeyOpensOnlyPublicPrefillAfterAuthenticationAndLibraryIsOwnerOnly() throws Exception {
        var id=UUID.randomUUID();
        String library="/api/nextvoice/center/qr-presets", open="/api/nextvoice/qr-presets/"+id;
        String owner=operator("synthetic.example","nextvoice.center.view","nextstorage.view","nextstorage.create");
        String payload=json.writeValueAsString(Map.of("kind","","topic","Asansör","place","","target","@central","text","Hazır metin.",
            "objectId",UUID.randomUUID().toString(),"version",UUID.randomUUID().toString()));
        mvc.perform(put(library+"/"+id).header("Authorization","Bearer "+operator()).contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isForbidden());
        mvc.perform(put(library+"/"+id).header("Authorization","Bearer "+owner).contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isOk()).andExpect(jsonPath("$.preset.topic").value("Asansör"));
        mvc.perform(put(library+"/"+id).header("Authorization","Bearer "+owner).contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isOk());
        mvc.perform(get(open)).andExpect(status().isUnauthorized());
        mvc.perform(get(open).header("Authorization","Bearer "+token("participant-a")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.text").value("Hazır metin."))
            .andExpect(jsonPath("$.objectId").doesNotExist()).andExpect(jsonPath("$.version").doesNotExist());
        mvc.perform(get(library).header("Authorization","Bearer "+token("participant-a"))).andExpect(status().isForbidden());
        mvc.perform(get(library).header("Authorization","Bearer "+owner)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(get("/api/nextvoice/qr-presets/"+UUID.randomUUID()).header("Authorization","Bearer "+token("participant-a")))
            .andExpect(status().isNotFound());
    }

    @Test void qrProjectUsesTheSavedAssociationAndExposesOnlyReferences() throws Exception {
        UUID project=UUID.randomUUID(), preset=UUID.randomUUID(), key=UUID.randomUUID();
        String design=operator("synthetic.example","nextvoice.center.view","nextvoice.center.projects",
            "nextstorage.view","nextstorage.create","nextproject.view","nextproject.update");
        var value=Map.of("kind","","topic","Synthetic QR","place","","target","@central","text","",
            "objectId",UUID.randomUUID(),"version",UUID.randomUUID(),"projectId",project);
        String path="/api/nextvoice/center/qr-presets/"+preset;
        var common=MediaType.APPLICATION_JSON;
        mvc.perform(put(path).header("Authorization","Bearer "+operator("synthetic.example","nextvoice.center.view","nextstorage.view","nextstorage.create"))
            .contentType(common).content(json.writeValueAsString(value))).andExpect(status().isForbidden());
        mvc.perform(put(path).header("Authorization","Bearer "+design).contentType(common).content(json.writeValueAsString(value)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.preset.projectId").value(project.toString()));
        mvc.perform(get("/api/nextvoice/qr-presets/"+preset).header("Authorization","Bearer "+token("owner")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.projectId").doesNotExist());
        var submit=Map.of("kind","PROBLEM","title","Synthetic QR source","description","Synthetic description for the QR project test.","language","en","qrPresetId",preset);
        String owner=operatorAs("synthetic-owner","synthetic.example");
        mvc.perform(post("/api/nextvoice/feedback").header("Authorization","Bearer "+token("outside-owner")).header("Idempotency-Key",key)
            .contentType(common).content(json.writeValueAsString(submit))).andExpect(status().isForbidden());
        for(int code:List.of(201,200))mvc.perform(post("/api/nextvoice/feedback").header("Authorization","Bearer "+owner).header("Idempotency-Key",key)
            .contentType(common).content(json.writeValueAsString(submit))).andExpect(status().is(code)).andExpect(jsonPath("$.projectId").doesNotExist());
        String links="/api/nextvoice/integration/projects/"+project+"/qr-feedback";
        mvc.perform(get(links).header("Authorization","Bearer "+owner)).andExpect(status().isForbidden());
        mvc.perform(get(links).header("Authorization","Bearer "+operator("other.example","nextproject.view"))).andExpect(status().isForbidden());
        mvc.perform(get(links).header("Authorization","Bearer "+operator("synthetic.example","nextproject.view")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].feedbackId").isString()).andExpect(jsonPath("$[0].description").doesNotExist());
    }
}
