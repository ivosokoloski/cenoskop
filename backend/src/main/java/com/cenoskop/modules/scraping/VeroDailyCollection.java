package com.cenoskop.modules.scraping;

import com.cenoskop.modules.catalog.CatalogFacade;
import com.cenoskop.modules.scraping.domain.RunStatus;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Collects the prices of all Vero stores. */
@Component
class VeroDailyCollection {

    private static final String CHAIN_CODE = "vero";
    private static final Logger log = LoggerFactory.getLogger(VeroDailyCollection.class);

    private final CatalogFacade catalog;
    private final VeroPriceCollector collector;
    private final ScrapeRunRepository runs;
    private final Clock clock;

    VeroDailyCollection(CatalogFacade catalog, VeroPriceCollector collector, ScrapeRunRepository runs, Clock clock) {
        this.catalog = catalog;
        this.collector = collector;
        this.runs = runs;
        this.clock = clock;
    }

    @Scheduled(cron = "${cenoskop.collection.cron}", zone = "Europe/Skopje")
    void collectAll() {
        long runId = runs.start(CHAIN_CODE, OffsetDateTime.now(clock));
        List<String> storeCodes = catalog.storeCodes(CHAIN_CODE);
        int storesSucceeded = 0;
        int storesFailed = 0;
        int productsSaved = 0;

        for (String storeCode : storeCodes) {
            try {
                productsSaved += collector.collect(storeCode);
                storesSucceeded++;
            } catch (Exception e) {
                log.error("Failed to collect prices for store {}", storeCode, e);
                storesFailed++;
            }
        }

        RunStatus status = RunStatus.of(storesSucceeded, storesFailed);
        runs.finish(runId, status, OffsetDateTime.now(clock), storesSucceeded, storesFailed, productsSaved);
    }
}
