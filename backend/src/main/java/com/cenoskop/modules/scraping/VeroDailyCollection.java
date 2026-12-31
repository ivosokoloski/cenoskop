package com.cenoskop.modules.scraping;

import com.cenoskop.modules.catalog.CatalogFacade;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Collects the prices of all Vero stores. */
@Component
class VeroDailyCollection {

    private static final Logger log = LoggerFactory.getLogger(VeroDailyCollection.class);

    private final CatalogFacade catalog;
    private final VeroPriceCollector collector;

    VeroDailyCollection(CatalogFacade catalog, VeroPriceCollector collector) {
        this.catalog = catalog;
        this.collector = collector;
    }

    @Scheduled(cron = "${cenoskop.collection.cron}", zone = "Europe/Skopje")
    void collectAll() {
        List<String> storeCodes = catalog.storeCodes("vero");

        for (String storeCode : storeCodes) {
            try {
                collector.collect(storeCode);
            } catch (Exception e) {
                log.error("Failed to collect prices for store {}", storeCode, e);
            }
        }
    }
}
