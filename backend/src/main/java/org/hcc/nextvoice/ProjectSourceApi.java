package org.hcc.nextvoice;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/nextvoice/integration/feedback")
class ProjectSourceApi {
 private final CenterAuthorization access;private final FeedbackRepository repository;private final String institution;
 ProjectSourceApi(CenterAuthorization access,FeedbackRepository repository,@Value("${nextvoice.nextorg.institution-id}") String institution){this.access=access;this.repository=repository;this.institution=institution;}
 @GetMapping("/{id}") ResponseEntity<?> source(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){access.require(jwt,"projects");var f=repository.findByPublicId(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("feedbackId",f.publicId,"institutionId",institution,"version",f.caseVersion));}
}
