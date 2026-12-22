package org.hcc.nextvoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/nextvoice")
class FeedbackQrApi {
    private static final int SIZE = 30;
    record Preset(@NotNull @Pattern(regexp="|PROBLEM|SUGGESTION|REQUEST|COMPLAINT|OBJECTION|OTHER|APPRECIATION|THANKS") String kind,
                  @NotNull @Size(max=72) String topic, @NotNull @Size(max=48) String place,
                  @NotNull @Pattern(regexp="|@central|[A-Za-z0-9][A-Za-z0-9._:-]{0,99}") String target,
                  @NotNull @Size(max=250) String text, @NotNull UUID objectId, @NotNull UUID version, UUID projectId) { }
    record PublicPreset(String kind,String topic,String place,String target,String text) { }
    record Saved(UUID id, Preset preset, Instant createdAt) { }
    record Page(List<Saved> items, boolean hasNext) { }
    private final JdbcClient jdbc;
    private final UnitDirectory directory;
    private final CenterAuthorization authorization;
    private final QrProjects projects;
    FeedbackQrApi(JdbcClient jdbc,UnitDirectory directory,CenterAuthorization authorization,QrProjects projects) {
        this.jdbc=jdbc;this.directory=directory;this.authorization=authorization;this.projects=projects;
    }

    @GetMapping("/center/qr-presets") ResponseEntity<Page> list(@AuthenticationPrincipal Jwt identity,@RequestParam(defaultValue="0") int page) {
        String owner=authorize(identity,false);
        if(page<0||page>10000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var rows=jdbc.sql("""
          SELECT * FROM voice_feedback_qr_presets WHERE owner_subject=:owner
          ORDER BY created_at DESC,id LIMIT :limit OFFSET :offset
          """).param("owner",owner).param("limit",SIZE+1).param("offset",page*SIZE).query(FeedbackQrApi::read).list();
        return ok(new Page(rows.subList(0,Math.min(rows.size(),SIZE)),rows.size()>SIZE));
    }

    @PutMapping("/center/qr-presets/{id}") ResponseEntity<Saved> save(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,
                                                   @Valid @RequestBody Preset value) {
        String owner=authorize(identity,true);
        if(!validLabel(value.topic())||!validLabel(value.place())||
            value.text().replace("\n","").replace("\t","").matches("(?s).*[\\p{Cc}\\p{Cf}].*"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if(!value.target().isEmpty()&&!value.target().equals("@central")){
            authorization.scope(identity);
            directory.destination(value.target());
        }
        projects.authorizePreset(identity,value.projectId());
        try {
            jdbc.sql("""
              INSERT INTO voice_feedback_qr_presets(owner_subject,id,kind,topic,place,target,prepared_text,storage_object_id,storage_version,created_at,project_id)
              VALUES (:owner,:id,:kind,:topic,:place,:target,:text,:object,:version,:date,:project)
              """).param("owner",owner).param("id",id).param("kind",value.kind()).param("topic",value.topic())
                .param("place",value.place()).param("target",value.target()).param("text",value.text()).param("object",value.objectId())
                .param("version",value.version()).param("date",OffsetDateTime.now(ZoneOffset.UTC)).param("project",value.projectId()).update();
        } catch(DuplicateKeyException ignored) { /* Same owner + request ID: compare payload below. */ }
        var saved=jdbc.sql("SELECT * FROM voice_feedback_qr_presets WHERE owner_subject=:owner AND id=:id")
          .param("owner",owner).param("id",id).query(FeedbackQrApi::read).optional()
          .orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT));
        if(!value.equals(saved.preset()))throw new ResponseStatusException(HttpStatus.CONFLICT);
        return ok(saved);
    }

    @GetMapping("/qr-presets/{id}") ResponseEntity<PublicPreset> open(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id) {
        if(identity==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var value=jdbc.sql("SELECT kind,topic,place,target,prepared_text FROM voice_feedback_qr_presets WHERE id=:id")
          .param("id",id).query((rs,row)->new PublicPreset(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)))
          .optional().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ok(value);
    }

    private static boolean validLabel(String label){return label.matches("[\\p{L}\\p{M}\\p{N} .,’'()&–—\\-]*");}
    private static Saved read(java.sql.ResultSet rs,int row) throws java.sql.SQLException {
        return new Saved(rs.getObject("id",UUID.class),
            new Preset(rs.getString("kind"),rs.getString("topic"),rs.getString("place"),rs.getString("target"),rs.getString("prepared_text"),
                rs.getObject("storage_object_id",UUID.class),rs.getObject("storage_version",UUID.class),rs.getObject("project_id",UUID.class)),
            rs.getObject("created_at",OffsetDateTime.class).toInstant());
    }
    private static String authorize(Jwt identity,boolean write){
        Object realm=identity.getClaims().get("realm_access");
        Object raw=realm instanceof Map<?,?> map?map.get("roles"):null;
        if(!(raw instanceof Collection<?> roles)||!roles.contains("nextvoice.center.view")||
            (write&&!(roles.contains("nextstorage.view")&&roles.contains("nextstorage.create"))))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return identity.getSubject();
    }
    private static <T> ResponseEntity<T> ok(T value){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(value);}
}
