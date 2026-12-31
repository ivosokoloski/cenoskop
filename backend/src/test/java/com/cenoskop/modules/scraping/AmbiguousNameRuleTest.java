package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class AmbiguousNameRuleTest {

    @Test
    void different_names_are_all_kept() {
        PublishedPrice milk = published("МЛЕКО 1Л", "65", "65");
        PublishedPrice bread = published("ЛЕБ 500ГР", "40", "45");

        List<PublishedPrice> certain = AmbiguousNameRule.keepCertain(List.of(milk, bread));

        assertThat(certain).containsExactly(milk, bread);
    }

    @Test
    void same_name_with_same_prices_is_kept_once() {
        PublishedPrice milk = published("МЛЕКО 1Л", "65", "65");
        PublishedPrice milk2 = published("МЛЕКО 1Л", "65", "65");

        List<PublishedPrice> certain = AmbiguousNameRule.keepCertain(List.of(milk, milk2));

        assertThat(certain).containsExactly(milk);
    }

    @Test
    void same_name_with_different_prices_is_removed() {
        PublishedPrice milk = published("МЛЕКО 1Л", "65", "65");
        PublishedPrice bread = published("ЛЕБ 500ГР", "40", "45");
        PublishedPrice bread2 = published("ЛЕБ 500ГР", "42", "45");

        List<PublishedPrice> certain = AmbiguousNameRule.keepCertain(List.of(milk, bread, bread2));

        assertThat(certain).containsExactly(milk);
    }

    @Test
    void same_name_with_different_regular_prices_is_removed() {
        PublishedPrice bread = published("ЛЕБ 500ГР", "40", "45");
        PublishedPrice bread2 = published("ЛЕБ 500ГР", "40", "42");

        List<PublishedPrice> certain = AmbiguousNameRule.keepCertain(List.of(bread, bread2));

        assertThat(certain).isEmpty();
    }

    @Test
    void names_that_differ_only_in_case_are_ambiguous() {
        PublishedPrice milk = published("МЛЕКО 1Л", "70", "70");
        PublishedPrice sameMilk = published("Млеко 1л", "65", "65");

        List<PublishedPrice> certain = AmbiguousNameRule.keepCertain(List.of(milk, sameMilk));

        assertThat(certain).isEmpty();
    }

    private static PublishedPrice published(String name, String price, String regularPrice) {
        return new PublishedPrice(name, new BigDecimal(price), new BigDecimal(regularPrice));
    }
}
