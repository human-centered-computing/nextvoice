package org.hcc.nextvoice;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OwnerIdentityTests {
    private static Jwt token(String client, String scope) {
        return Jwt.withTokenValue("synthetic-token").header("alg","RS256")
            .subject("synthetic-owner").claim("azp",client).claim("scope",scope).build();
    }

    @Test void onlyMatchingLiveBrowserSessionMayUseLocalOwnerVerification() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var code = new AtomicInteger(200);
        var count = new AtomicInteger();
        var response = new AtomicReference<>("{\"sub\":\"synthetic-owner\"}");
        server.createContext("/realms/test/protocol/openid-connect/userinfo", exchange -> {
            try {
                count.incrementAndGet();
                if (!"Bearer synthetic-token".equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                    exchange.sendResponseHeaders(401, -1);
                    return;
                }
                var body = response.get().getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(code.get(), body.length);
                exchange.getResponseBody().write(body);
            } finally { exchange.close(); }
        });
        server.start();
        try {
            var directory = mock(IdentityDirectory.class);
            var diagnostics = mock(DirectoryDiagnostics.class);
            var auth = new OwnerIdentity(directory, diagnostics, JsonMapper.builder().build(), "nextlife-web",
                "http://127.0.0.1:" + server.getAddress().getPort() + "/realms/test");
            var owner = token("nextlife-web","openid profile");
            auth.verify(owner);
            assertStatus(HttpStatus.FORBIDDEN, () -> auth.verify(token("reader-service","openid")));
            assertStatus(HttpStatus.FORBIDDEN, () -> auth.verify(token("nextlife-web","profile")));
            assertEquals(1, count.get());
            response.set("{\"sub\":\"different-owner\"}");
            assertStatus(HttpStatus.FORBIDDEN, () -> auth.verify(owner));
            response.set("{\"sub\":\"synthetic-owner\",\"preferred_username\":\"service-account-local\"}");
            assertStatus(HttpStatus.FORBIDDEN, () -> auth.verify(owner));
            code.set(401);
            assertStatus(HttpStatus.FORBIDDEN, () -> auth.verify(owner));
            code.set(503);
            assertStatus(HttpStatus.SERVICE_UNAVAILABLE, () -> auth.verify(owner));
            verify(diagnostics).report(DirectoryDiagnostics.Reason.OWNER_SESSION_UNAVAILABLE);
            when(directory.configured()).thenReturn(true);
            auth.verify(owner);
            verify(directory).user("synthetic-owner");
            assertEquals(5, count.get());
        } finally { server.stop(0); }
    }

    @Test void configuredBrowserMayNotForwardTokensToAnUntrustedHttpIssuer() {
        assertThrows(IllegalArgumentException.class, () -> new OwnerIdentity(mock(IdentityDirectory.class),
            mock(DirectoryDiagnostics.class), JsonMapper.builder().build(), "nextlife-web", "http://remote.example.invalid/id"));
    }

    private static void assertStatus(HttpStatus status, Runnable body) {
        assertEquals(status, assertThrows(ResponseStatusException.class, body::run).getStatusCode());
    }
}
