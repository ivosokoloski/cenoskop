package com.cenoskop.modules.catalog;

import com.cenoskop.modules.catalog.domain.PriceChangeRule;
import com.cenoskop.modules.catalog.domain.PriceDecision;
import com.cenoskop.modules.catalog.domain.Prices;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saves published prices as periods. */
@Service
class PriceHistoryService {

    private final PricePeriodRepository periods;

    PriceHistoryService(PricePeriodRepository periods) {
        this.periods = periods;
    }

    @Transactional
    public void savePrice(long storeId, long storeProductId, Prices published, LocalDate today) {
        OpenPeriod open = periods.findOpen(storeId, storeProductId).orElse(null);
        Prices current = open == null ? null : open.prices();
        PriceDecision decision = PriceChangeRule.decide(current, published);

        switch (decision) {
            case START_FIRST -> periods.start(storeId, storeProductId, published, today);
            case KEEP_CURRENT -> {
                // nothing to do
            }
            case REPLACE_CURRENT -> {
                if (open == null) {
                    periods.start(storeId, storeProductId, published, today);
                } else if (open.validFrom().equals(today)) {
                    periods.correct(open.id(), published);
                } else {
                    // Close the current period
                    periods.close(open.id(), today);
                    // Start a new period
                    periods.start(storeId, storeProductId, published, today);
                }
            }
        }
    }
}
