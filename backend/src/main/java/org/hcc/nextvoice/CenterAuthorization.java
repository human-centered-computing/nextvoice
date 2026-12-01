package org.hcc.nextvoice;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
@Component
class CenterAuthorization {
    private final String institution;
    CenterAuthorization(@Value("${nextvoice.nextorg.institution-id}") String institution){this.institution=institution;}
    void require(Jwt principal,String action){
        Object realm=principal.getClaims().get("realm_access");Object roleValues=realm instanceof Map<?,?> map?map.get("roles"):null;
        if(!(roleValues instanceof Collection<?> roles)||!roles.contains("nextvoice.center.view")||!roles.contains("nextvoice.center."+action))deny();
        scope(principal);
    }
    void scope(Jwt principal){
        Object scopes=principal.getClaims().get("institution_ids");
        if(institution.isBlank()||(!institution.equals(principal.getClaims().get("institution_id"))&&!(scopes instanceof Collection<?> values&&values.contains(institution))))deny();
    }
    private static void deny(){throw new ResponseStatusException(HttpStatus.FORBIDDEN,"center_permission_or_scope_required");}
}
