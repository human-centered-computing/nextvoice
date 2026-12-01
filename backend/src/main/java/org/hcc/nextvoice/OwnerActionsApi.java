package org.hcc.nextvoice;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/nextvoice/feedback")
class OwnerActionsApi {
 private final OwnerActions service;OwnerActionsApi(OwnerActions service){this.service=service;}
 @PostMapping("/{id}/supplements") ResponseEntity<?> supplement(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody CenterApi.Message request){return ok(service.act(jwt.getSubject(),id,key,"SUPPLEMENT",request.version(),request.message()));}
 @PostMapping("/{id}/reopen") ResponseEntity<?> reopen(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody CenterApi.Message request){return ok(service.act(jwt.getSubject(),id,key,"REOPEN",request.version(),request.message()));}
 private static ResponseEntity<?> ok(Object body){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);}
}
