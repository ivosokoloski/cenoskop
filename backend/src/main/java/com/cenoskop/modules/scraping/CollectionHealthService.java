package com.cenoskop.modules.scraping;

import com.cenoskop.modules.scraping.domain.CollectionHealth;
import com.cenoskop.modules.scraping.domain.RunSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Reads the last collections and checks them with the rule (ADR-0020). */
@Service
class CollectionHealthService {

    private static final String CHAIN_CODE = "vero";

    private final ScrapeRunRepository runs;
    private final Clock clock;

    CollectionHealthService(ScrapeRunRepository runs, Clock clock) {
        this.runs = runs;
        this.clock = clock;
    }

    CollectionReport check() {
        Optional<RunSummary> found = runs.findLatest(CHAIN_CODE);
        if (found.isEmpty()) {
            return new CollectionReport(CollectionHealth.MISSING, null, 0);
        }

        RunSummary latest = found.get();
        int previousProducts = runs.findPreviousProducts(CHAIN_CODE, latest.day());
        CollectionHealth health = CollectionHealth.of(LocalDate.now(clock), latest, previousProducts);
        return new CollectionReport(health, latest.day(), latest.productsSaved());
    }
}
