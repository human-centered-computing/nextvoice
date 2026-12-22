package org.hcc.nextvoice;

import java.net.URI;
import java.net.http.*;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Component
class QrProjects {
    private final JdbcClient jdbc;
    private final CenterAuthorization center;
    private final ObjectMapper json;
    private final String source;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
        .followRedirects(HttpClient.Redirect.NEVER).build();

    QrProjects(JdbcClient jdbc, CenterAuthorization center, ObjectMapper json,
            @Value("${NEXTVOICE_QR_PROJECT_URL:}") String source) {
        this.jdbc=jdbc;this.center=center;this.json=json;this.source=source.replaceAll("/$","");
    }
    void authorizePreset(Jwt identity,UUID project) {
        if (project==null) return;
        center.require(identity,"projects");
        requireRole(identity,"nextproject.update");
        requireRole(identity,"nextproject.view");
        if (source.isBlank()) throw unavailable();
        try {
            URI uri=URI.create(source);
            if (uri.getHost()==null || uri.getUserInfo()!=null || uri.getQuery()!=null ||
                uri.getFragment()!=null || !uri.getPath().isEmpty() ||
                !("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()) &&
                  (("hcc-nextproject-api".equals(uri.getHost()) && uri.getPort()==8103) || "127.0.0.1".equals(uri.getHost())))) throw unavailable();
            var request=HttpRequest.newBuilder(URI.create(source+"/api/nextproject/projects/"+project+"/qr-target"))
                .timeout(Duration.ofSeconds(3)).header("Authorization","Bearer "+identity.getTokenValue()).GET().build();
            var res=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
            try(var body=res.body()){
                if(res.statusCode()==404||res.statusCode()==403)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"qr_project_not_available");
                if(res.statusCode()!=200)throw unavailable();
                byte[] data=body.readNBytes(2049);
                if(data.length>2048||!project.toString().equals(json.readTree(data).path("id").asText()))throw unavailable();
            }
        } catch(ResponseStatusException e){throw e;}
        catch(InterruptedException e){Thread.currentThread().interrupt();throw unavailable();}
        catch(Exception e){throw unavailable();}
    }
    UUID projectFor(Jwt owner,UUID preset) {
        if(preset==null)return null;
        // Every QR submission selects only the immutable destination in the saved preset.
        // The public preset response and submitted data never contain a project ID.
        var rows=jdbc.sql("select project_id from voice_feedback_qr_presets where id=:id")
            .param("id",preset).query((row,index)->Optional.ofNullable(row.getObject(1,UUID.class))).list();
        if(rows.size()!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"qr_preset_not_found");
        var project=rows.getFirst().orElse(null);
        if(project!=null)center.scope(owner);
        return project;
    }
    List<Map<String,Object>> links(Jwt jwt,UUID project,int page) {
        center.scope(jwt);
        requireRole(jwt,"nextproject.view");
        if(page<0||page>100000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return jdbc.sql("""
            select public_id,case_version,created_at from voice_feedback where qr_project_id=:project
            order by created_at desc,public_id limit 50 offset :offset
            """).param("project",project).param("offset",page*50)
            .query((row,index)->Map.<String,Object>of("feedbackId",row.getObject(1,UUID.class),
                 "sourceVersion",row.getLong(2),"createdAt",row.getObject(3,java.time.OffsetDateTime.class).toInstant())).list();
    }
    private static void requireRole(Jwt id,String role){
        Object realm=id.getClaims().get("realm_access");
        if(!(realm instanceof Map<?,?> m)||!(m.get("roles") instanceof Collection<?> values)||!values.contains(role))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    private static ResponseStatusException unavailable(){return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"qr_project_directory_unavailable");}
}

@RestController @RequestMapping("/api/nextvoice/integration/projects")
class QrProjectLinksApi {
    private final QrProjects projects;
    QrProjectLinksApi(QrProjects projects){this.projects=projects;}
    @GetMapping("/{project}/qr-feedback") ResponseEntity<?> list(@AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID project,@RequestParam(defaultValue="0") int page){
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(projects.links(jwt,project,page));
    }
}
