package com.cenoskop.modules.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PriceChangeRuleTest {

    @Test
    void same_prices_keep_the_current_period() {
        Prices current = prices("59.00", "65.00");
        Prices published = prices("59.00", "65.00");

        PriceDecision decision = PriceChangeRule.decide(current, published);

        assertThat(decision).isEqualTo(PriceDecision.KEEP_CURRENT);
    }

    private static Prices prices(String price, String regularPrice) {
        return new Prices(new BigDecimal(price), new BigDecimal(regularPrice));
    }

    @Test
    void changed_price_starts_a_new_period() {
        Prices current = prices("59.00", "65.00");
        Prices published = prices("55.00", "65.00");

        PriceDecision decision = PriceChangeRule.decide(current, published);
        assertThat(decision).isEqualTo(PriceDecision.REPLACE_CURRENT);
    }

    @Test
    void changed_regular_price_starts_a_new_period() {
        Prices current = prices("59.00", "65.00");
        Prices published = prices("59.00", "69.00");

        PriceDecision decision = PriceChangeRule.decide(current, published);
        assertThat(decision).isEqualTo(PriceDecision.REPLACE_CURRENT);
    }

    @Test
    void first_seen_product_starts_a_period() {
        Prices published = prices("59.00", "69.00");

        PriceDecision decision = PriceChangeRule.decide(null, published);
        assertThat(decision).isEqualTo(PriceDecision.START_FIRST);
    }

    @Test
    void same_amount_with_different_decimals_is_not_a_change() {
        Prices current = prices("59.00", "65.00");
        Prices published = prices("59", "65");

        PriceDecision decision = PriceChangeRule.decide(current, published);
        assertThat(decision).isEqualTo(PriceDecision.KEEP_CURRENT);
    }
}
