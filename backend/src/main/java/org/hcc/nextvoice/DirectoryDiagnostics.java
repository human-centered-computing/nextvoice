package org.hcc.nextvoice;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Set;

@Service
class DirectoryDiagnostics {
    enum Reason { DIRECTORY_NOT_CONFIGURED, DIRECTORY_AUTH_FAILED, DIRECTORY_UNAVAILABLE, DIRECTORY_INVALID_RESPONSE, DIRECTORY_TIMEOUT, OWNER_DIRECTORY_UNAVAILABLE, OWNER_SESSION_UNAVAILABLE }
    private static final long INTERVAL = Duration.ofMinutes(1).toNanos();
    private final EnumMap<Reason, Long> recent = new EnumMap<>(Reason.class);
    private final URI endpoint;
    private final String key;
    private final String version;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    private final org.slf4j.Logger log = LoggerFactory.getLogger(DirectoryDiagnostics.class);

    DirectoryDiagnostics(@Value("${NEXTVOICE_DIAGNOSTICS_URL:}") String root,
                         @Value("${NEXTVOICE_DIAGNOSTICS_KEY:}") String key, ObjectProvider<BuildProperties> buildInfo) {
        this.key = key;
        this.endpoint = parse(root);
        var build = buildInfo.getIfAvailable();
        version = build == null ? null : build.getVersion();
    }

    private static URI parse(String root) {
        try {
            var uri = URI.create(root);
            return Set.of("http", "https").contains(uri.getScheme()) && uri.getHost() != null &&
                    uri.getRawUserInfo() == null && uri.getRawQuery() == null && uri.getRawFragment() == null &&
                    (uri.getPath().isBlank() || "/".equals(uri.getPath()))
                    ? uri.resolve("/api/module-diagnostics/nextvoice") : null;
        } catch (IllegalArgumentException | NullPointerException ignored) { return null; }
    }

    synchronized void report(Reason reason) {
        long now = System.nanoTime();
        Long last = recent.get(reason);
        if (last != null && now - last < INTERVAL) return;
        recent.put(reason, now);
        // No request data, identifiers, exception messages, or URLs are logged.
        log.warn("nextvoice diagnostic {} status=503", reason);
        if (endpoint == null || key.isBlank()) return;
        try {
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "text/plain")
                    .header("X-NextLog-Diagnostic-Key", key);
            if (version != null) request.header("X-NextLog-Module-Version", version);
            http.sendAsync(request.POST(HttpRequest.BodyPublishers.ofString(reason.name())).build(), HttpResponse.BodyHandlers.discarding()).whenComplete((response, error) -> {
                if (error != null || response.statusCode() != 204)
                    log.warn("nextvoice diagnostic delivery not confirmed");
            });
        } catch (RuntimeException ignored) {
            log.warn("nextvoice diagnostic delivery not confirmed");
        }
    }
}
