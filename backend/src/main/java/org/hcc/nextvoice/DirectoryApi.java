package org.hcc.nextvoice;

import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
class DirectoryApi {
    private final UnitDirectory directory;
    DirectoryApi(UnitDirectory directory) {this.directory=directory;}
    @GetMapping("/api/nextvoice/units")
    ResponseEntity<UnitDirectory.Catalog> units(@AuthenticationPrincipal Jwt principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(directory.catalog(principal.getTokenValue()));
    }
}
