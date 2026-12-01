package org.hcc.nextvoice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/nextvoice/feedback")
class ClosureApi {
 record Answer(@Min(0) long version,@NotBlank String decision,@NotBlank String ratingStatus,@Min(1) @Max(10) Integer score,@Size(max=5000) String comment){}
 record Amendment(@Min(1) long revision,@NotBlank String ratingStatus,@Min(1) @Max(10) Integer score,@Size(max=5000) String comment){}
 private final ClosureService service;ClosureApi(ClosureService service){this.service=service;}
 @PostMapping("/{id}/closure/{requestId}") ResponseEntity<FeedbackApi.Detail> respond(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@PathVariable UUID requestId,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Answer answer){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.respond(identity.getSubject(),id,requestId,key,answer));}
 @PutMapping("/{id}/closure/{requestId}/assessment") ResponseEntity<FeedbackApi.Detail> amend(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@PathVariable UUID requestId,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Amendment answer){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.amend(identity.getSubject(),id,requestId,key,answer));}
 @GetMapping("/{id}/closures") ResponseEntity<?> history(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.history(identity.getSubject(),id));}
 @GetMapping("/{id}/closure/{requestId}/revisions") ResponseEntity<?> revisions(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@PathVariable UUID requestId){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.revisions(identity.getSubject(),id,requestId));}

}
