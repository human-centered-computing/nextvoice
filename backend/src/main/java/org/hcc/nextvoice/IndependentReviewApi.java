package org.hcc.nextvoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@ConditionalOnProperty(name="nextvoice.independent-review.enabled", havingValue="true")
@RequestMapping("/api/nextvoice")
class IndependentReviewApi {
    record Request(@Min(0) long version, @NotBlank @Size(max=5000) String reason) {}
    private final IndependentReviews reviews;

    IndependentReviewApi(IndependentReviews reviews) { this.reviews = reviews; }

    @PostMapping("/feedback/{id}/independent-reviews")
    ResponseEntity<IndependentReviews.Review> request(@AuthenticationPrincipal Jwt identity, @PathVariable UUID id,
            @RequestHeader("Idempotency-Key") UUID key, @Valid @RequestBody Request request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(reviews.request(identity.getSubject(), id, key, request));
    }

    @GetMapping("/feedback/{id}/independent-reviews")
    ResponseEntity<?> history(@AuthenticationPrincipal Jwt identity, @PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(reviews.history(identity.getSubject(), id));
    }

    @GetMapping("/center/independent-reviews")
    ResponseEntity<IndependentReviews.Queue> queue(@AuthenticationPrincipal Jwt identity,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(reviews.queue(identity, page, size));
    }
}
