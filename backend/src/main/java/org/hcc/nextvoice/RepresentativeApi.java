package org.hcc.nextvoice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/nextvoice")
class RepresentativeApi {
 record Add(@NotBlank @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._:-]{0,99}") String unitId,@NotBlank @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._:@-]{0,199}") String userId){}
 record State(@Min(0) long version,@NotNull Boolean active){}
 private final RepresentativeService service;
 RepresentativeApi(RepresentativeService service){this.service=service;}
 @GetMapping("/center/representatives/people") ResponseEntity<?> people(@AuthenticationPrincipal Jwt jwt,@RequestParam String query){return ok(service.people(jwt,query));}
 @GetMapping("/center/representatives") ResponseEntity<?> list(@AuthenticationPrincipal Jwt jwt,@RequestParam String unitId){return ok(service.managed(jwt,unitId));}
 @PostMapping("/center/representatives") ResponseEntity<?> add(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Add request){return ok(service.add(jwt,request.unitId(),request.userId()));}
 @PutMapping("/center/representatives/{id}") ResponseEntity<?> state(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody State request){return ok(service.state(jwt,id,request.version(),request.active()));}
 @GetMapping("/representative/memberships") ResponseEntity<?> mine(@AuthenticationPrincipal Jwt jwt){return ok(service.mine(jwt));}
 @GetMapping("/representative/feedback") ResponseEntity<?> cases(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return ok(service.cases(jwt,page,size));}
 @GetMapping("/representative/feedback/{id}") ResponseEntity<?> detail(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ok(service.detail(jwt,id));}
 @PostMapping("/representative/feedback/{id}/support") ResponseEntity<?> support(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody CenterApi.Message request){return ok(service.support(jwt,id,key,request.version(),request.message()));}
 private static ResponseEntity<?> ok(Object value){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(value);}
}
