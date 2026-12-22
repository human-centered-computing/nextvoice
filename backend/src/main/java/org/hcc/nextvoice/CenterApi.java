package org.hcc.nextvoice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/nextvoice/center/feedback")
class CenterApi {
    record Assignment(@Min(0) long version,@NotBlank @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._:-]{0,99}") String unitId,@NotBlank @Size(min=10,max=10000) String message){}
    record Message(@Min(0) long version,@NotBlank @Size(min=10,max=10000) String message){}
    enum IntakeChannel { PHONE, IN_PERSON, EMAIL, OTHER }
    record OnBehalf(@NotBlank @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._:@-]{0,199}") String beneficiaryId,@NotNull @Valid FeedbackApi.Create feedback,IntakeChannel intakeChannel){}
    private final CenterService service;
    CenterApi(CenterService service){this.service=service;}
    @GetMapping("/beneficiaries") ResponseEntity<java.util.List<IdentityDirectory.Person>> people(@AuthenticationPrincipal Jwt identity,@RequestParam String query){return ok(service.people(identity,query));}
    @PostMapping ResponseEntity<FeedbackApi.Detail> createFor(@AuthenticationPrincipal Jwt identity,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody OnBehalf request){var result=service.createFor(identity,request.beneficiaryId(),key,request.feedback(),request.intakeChannel());return ResponseEntity.status(result.created()?HttpStatus.CREATED:HttpStatus.OK).cacheControl(CacheControl.noStore()).body(result.detail());}
    @GetMapping ResponseEntity<FeedbackApi.Listing> list(@AuthenticationPrincipal Jwt identity,@RequestParam(required=false) String status,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return ok(service.list(identity,status,page,size));}
    @GetMapping("/{id}") ResponseEntity<FeedbackApi.Detail> detail(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id){return ok(service.detail(identity,id));}
    @PostMapping("/{id}/assign") ResponseEntity<FeedbackApi.Detail> assign(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Assignment request){return ok(service.act(identity,id,key,"ASSIGNED",request.version(),request.unitId(),request.message()));}
    @PostMapping("/{id}/respond") ResponseEntity<FeedbackApi.Detail> respond(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Message request){return ok(service.act(identity,id,key,"RESPONDED",request.version(),null,request.message()));}
    @PostMapping("/{id}/resolve") ResponseEntity<FeedbackApi.Detail> resolve(@AuthenticationPrincipal Jwt identity,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@Valid @RequestBody Message request){return ok(service.act(identity,id,key,"RESOLVED",request.version(),null,request.message()));}
    private static <T> ResponseEntity<T> ok(T value){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(value);}
}
