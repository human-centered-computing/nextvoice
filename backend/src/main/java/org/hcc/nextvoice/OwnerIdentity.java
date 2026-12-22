package org.hcc.nextvoice;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Service
class OwnerIdentity {
    private final IdentityDirectory directory;
    private final DirectoryDiagnostics diagnostics;
    private final ObjectMapper json;
    private final String browserClient;
    private final URI userInfo;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
        .followRedirects(HttpClient.Redirect.NEVER).build();

    OwnerIdentity(IdentityDirectory directory, DirectoryDiagnostics diagnostics, ObjectMapper json,
        @Value("${NEXTVOICE_OWNER_BROWSER_CLIENT:}") String browserClient,
        @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer) {
        this.directory = directory;
        this.diagnostics = diagnostics;
        this.json = json;
        this.browserClient = browserClient;
        this.userInfo = browserClient.isBlank() ? null : endpoint(issuer);
    }

    private static URI endpoint(String issuer) {
        URI base = URI.create(issuer);
        if (base.getHost() == null || base.getRawUserInfo() != null || base.getRawQuery() != null ||
            base.getRawFragment() != null || !(base.getScheme().equals("https") ||
            base.getScheme().equals("http") && (base.getHost().equals("nextlife.localhost") ||
            base.getHost().equals("127.0.0.1"))))
            throw new IllegalArgumentException("Unsafe NextID issuer for browser owner verification");
        return URI.create(issuer.replaceAll("/$", "") + "/protocol/openid-connect/userinfo");
    }

    void verify(Jwt identity) {
        if (userInfo == null || directory.configured()) {
            try { directory.user(identity.getSubject()); }
            catch (ResponseStatusException e) {
                if (e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE)
                    diagnostics.report(DirectoryDiagnostics.Reason.OWNER_DIRECTORY_UNAVAILABLE);
                throw e;
            }
            return;
        }
        // This opt-in client must be a managed public browser client with no
        // service accounts, direct grants or token exchange. No other client uses this path.
        String scope = identity.getClaimAsString("scope");
        if (!browserClient.equals(identity.getClaimAsString("azp")) || scope == null ||
            !Arrays.asList(scope.split(" ")).contains("openid")) reject();
        try {
            var req = HttpRequest.newBuilder(userInfo).timeout(Duration.ofSeconds(3))
                .header("Authorization", "Bearer " + identity.getTokenValue()).header("Accept", "application/json").GET().build();
            var res = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
            try (var body = res.body()) {
                if (res.statusCode() == 401 || res.statusCode() == 403) reject();
                if (res.statusCode() != 200) throw unavailable();
                byte[] bytes = body.readNBytes(16_385);
                if (bytes.length > 16_384) throw unavailable();
                var verified = json.readTree(bytes);
                if (!verified.isObject() || !identity.getSubject().equals(verified.path("sub").asText()) ||
                        verified.path("preferred_username").asText("").toLowerCase(java.util.Locale.ROOT).startsWith("service-account-")) reject();
            }
        } catch (ResponseStatusException e) { throw e; }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw unavailable(); }
        catch (Exception e) { throw unavailable(); }
    }

    private static void reject() { throw new ResponseStatusException(HttpStatus.FORBIDDEN, "owner_session_not_verified"); }
    private ResponseStatusException unavailable() {
        diagnostics.report(DirectoryDiagnostics.Reason.OWNER_SESSION_UNAVAILABLE);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "owner_identity_unavailable");
    }
}
