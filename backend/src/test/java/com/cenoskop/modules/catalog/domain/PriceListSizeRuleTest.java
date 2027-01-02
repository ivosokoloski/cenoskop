package com.cenoskop.modules.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PriceListSizeRuleTest {

    @Test
    void less_than_half_looks_incomplete() {
        assertThat(PriceListSizeRule.looksIncomplete(499, 1000)).isTrue();
    }

    @Test
    void half_is_accepted() {
        assertThat(PriceListSizeRule.looksIncomplete(500, 1000)).isFalse();
    }

    @Test
    void first_list_is_accepted() {
        assertThat(PriceListSizeRule.looksIncomplete(500, 0)).isFalse();
    }
}
