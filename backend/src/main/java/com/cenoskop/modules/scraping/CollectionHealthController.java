package com.cenoskop.modules.scraping;

import com.cenoskop.modules.scraping.domain.CollectionHealth;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the daily check on GitHub whether today's prices were collected (ADR-0020). */
@RestController
class CollectionHealthController {

    private final CollectionHealthService service;

    CollectionHealthController(CollectionHealthService service) {
        this.service = service;
    }

    @GetMapping("/api/health/collection")
    ResponseEntity<?> collection() {
        CollectionReport report = service.check();
        if (report.health() == CollectionHealth.OK) {
            return ResponseEntity.ok(report);
        }

        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "Today's price collection is not healthy.");
        problem.setProperty("code", "COLLECTION_" + report.health());
        return ResponseEntity.of(problem).build();
    }
}
