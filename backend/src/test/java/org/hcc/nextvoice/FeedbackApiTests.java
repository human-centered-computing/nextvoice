package org.hcc.nextvoice;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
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
        directory.start();properties.add("nextvoice.nextorg.token-url",()->"http://127.0.0.1:"+directory.getAddress().getPort()+"/token");
        properties.add("nextvoice.nextorg.client-id",()->"synthetic-reader");properties.add("nextvoice.nextorg.client-secret",()->"synthetic-secret");
        properties.add("nextvoice.nextorg.url",()->"http://127.0.0.1:"+directory.getAddress().getPort());
    }
    @AfterAll static void stopDirectory() {if(directory!=null)directory.stop(0);}
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired FeedbackRepository repository;
    @Autowired OrgReaderToken readerTokens;
    @BeforeEach void clean() {repository.deleteAll();directoryStatus.set(200);directoryBody.set(CATALOG);readerTokens.invalidate();tokenStatus.set(200);tokenRequests.set(0);directory401s.set(0);issuedToken.set(null);lastDirectoryBearer.set(null);}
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
        var forged=json.readTree(body("Forged identity"));((com.fasterxml.jackson.databind.node.ObjectNode)forged).put("owner","participant-b");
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
            var data=json.readTree(body("Positive feedback"));((com.fasterxml.jackson.databind.node.ObjectNode)data).put("kind",kind);
            var result=json.readTree(create("participant-a",UUID.randomUUID(),json.writeValueAsString(data),201));
            assertEquals(kind,result.get("kind").asText());assertEquals("CENTRAL",result.at("/destination/type").asText());
            assertEquals("central-feedback",result.at("/destination/id").asText());assertTrue(result.at("/destination/unitId").isNull());
        }
    }
    String routed(String id) throws Exception {
        var data=(com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(body("Unit feedback"));data.put("unitId",id);return json.writeValueAsString(data);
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
}
