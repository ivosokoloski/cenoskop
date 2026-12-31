package com.cenoskop.modules.scraping;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Collects one store when the application starts. Only for trying it out: --collect-store=89 */
@Component
@Profile("local")
@ConditionalOnProperty("collect-store")
class LocalCollectRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(LocalCollectRunner.class);

    private final VeroPriceCollector collector;
    private final String storeCode;

    LocalCollectRunner(VeroPriceCollector collector, @Value("${collect-store}") String storeCode) {
        this.collector = collector;
        this.storeCode = storeCode;
    }

    @Override
    public void run(ApplicationArguments args) {
        int saved = collector.collect(storeCode);
        log.info("Saved {} products of the Vero store {}", saved, storeCode);
    }
}
