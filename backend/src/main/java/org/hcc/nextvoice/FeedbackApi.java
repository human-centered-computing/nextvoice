package org.hcc.nextvoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nextvoice/feedback")
class FeedbackApi {
    enum Kind { PROBLEM, SUGGESTION, REQUEST, COMPLAINT, OBJECTION, OTHER, APPRECIATION, THANKS }
    record Create(@NotNull Kind kind, @NotBlank @Size(max=160) String title,
                  @NotBlank @Size(min=10,max=10000) String description,
                  @NotNull @Pattern(regexp="en|tr|de|ar") String language,
                  @Pattern(regexp="[A-Za-z0-9][A-Za-z0-9._:-]{0,99}") String unitId, UUID qrPresetId) { }
    record Destination(String type,String id,String unitId,String unitName,String unitKind) { }
    record Item(UUID id, String trackingNumber, String kind, String title, String status, String language, Instant createdAt, Destination destination,long caseVersion,Destination assignment,String createdVia,String beneficiaryLabel,String closureState,String intakeChannel) { }
    record Detail(UUID id, String trackingNumber, String kind, String title, String description,
                  String status, String language, Instant createdAt, Destination destination,long caseVersion,Destination assignment,List<Action> events,String createdVia,String beneficiaryLabel,Closure closure,String intakeChannel) { }
    record Closure(UUID id,String state,Instant requestedAt,Instant respondedAt,String ratingStatus,Integer score,String comment,long assessmentRevision,Instant assessmentUpdatedAt){}
    record Action(String operation,String message,String unitName,String unitKind,Instant createdAt,long caseVersion,String audience,String origin){}
    record Listing(List<Item> items, int page, int pageSize, long total, boolean hasNext) { }
    private final FeedbackService service;private final OwnerTracking tracking;private final QrProjects qrProjects;
    FeedbackApi(FeedbackService service,OwnerTracking tracking,QrProjects qrProjects) { this.service=service;this.tracking=tracking;this.qrProjects=qrProjects; }
    @PostMapping
    ResponseEntity<Detail> create(@AuthenticationPrincipal Jwt principal, @RequestHeader("Idempotency-Key") UUID key,
                                  @Valid @RequestBody Create request) {
        var result=service.create(principal.getSubject(),key,request,qrProjects.projectFor(principal,request.qrPresetId()));
        var response=ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .cacheControl(CacheControl.noStore()).location(URI.create("/api/nextvoice/feedback/"+result.feedback().publicId));
        return response.body(service.detail(result.feedback()));
    }
    @GetMapping
    ResponseEntity<Listing> list(@AuthenticationPrincipal Jwt principal, @RequestParam(defaultValue="0") int page,
                                 @RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="") String query,@RequestParam(defaultValue="") String kind,@RequestParam(defaultValue="") String state) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracking.list(principal.getSubject(),page,size,query,kind,state));
    }
    @GetMapping("/summary") ResponseEntity<?> summary(@AuthenticationPrincipal Jwt principal){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracking.counts(principal.getSubject()));}
    @GetMapping("/{id}")
    ResponseEntity<Detail> detail(@AuthenticationPrincipal Jwt principal,@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.detail(service.find(principal.getSubject(),id)));
    }
}
