package com.cenoskop.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cenoskop.TestcontainersConfiguration;
import com.cenoskop.modules.catalog.CatalogFacade.PublishedProduct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** Uses the store Vero 1 ("vero", "89") from migration V3. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PriceListServiceIT {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_2 = LocalDate.of(2026, 12, 2);
    private static final LocalDate DEC_3 = LocalDate.of(2026, 12, 3);

    @Autowired
    CatalogFacade catalog;

    @Autowired
    JdbcClient jdbc;

    @Test
    void unknown_store_is_rejected() {
        assertThatThrownBy(
                        () -> catalog.savePriceList("vero", "no-such-store", List.of(product("МЛЕКО 1Л", "65")), DEC_1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown store");
    }

    @Test
    void saves_every_product() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40")), DEC_1);
        assertThat(savedPeriods())
                .containsExactly(period("МЛЕКО 1Л", "65.00", DEC_1, null), period("ЛЕБ 500ГР", "40.00", DEC_1, null));
    }

    @Test
    void missing_product_is_ended() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40")), DEC_1);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_2);

        assertThat(savedPeriods())
                .containsExactly(period("МЛЕКО 1Л", "65.00", DEC_1, null), period("ЛЕБ 500ГР", "40.00", DEC_1, DEC_2));
    }

    @Test
    void returned_product_starts_a_new_period() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40")), DEC_1);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_2);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40")), DEC_3);

        assertThat(savedPeriods())
                .containsExactly(
                        period("МЛЕКО 1Л", "65.00", DEC_1, null),
                        period("ЛЕБ 500ГР", "40.00", DEC_1, DEC_2),
                        period("ЛЕБ 500ГР", "40.00", DEC_3, null));
    }

    @Test
    void empty_price_list_changes_nothing() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_1);

        assertThatThrownBy(() -> catalog.savePriceList("vero", "89", List.of(), DEC_2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Empty price list");
        assertThat(savedPeriods()).containsExactly(period("МЛЕКО 1Л", "65.00", DEC_1, null));
    }

    @Test
    void incomplete_price_list_changes_nothing() {
        catalog.savePriceList(
                "vero",
                "89",
                List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40"), product("СОЛ 1КГ", "30")),
                DEC_1);

        assertThatThrownBy(() -> catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "70")), DEC_2))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only 1 products for vero 89, expected about 3");
        assertThat(savedPeriods())
                .containsExactly(
                        period("МЛЕКО 1Л", "65.00", DEC_1, null),
                        period("ЛЕБ 500ГР", "40.00", DEC_1, null),
                        period("СОЛ 1КГ", "30.00", DEC_1, null));
    }

    @Test
    void only_days_with_a_saved_list_are_collected() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_1);
        assertThatThrownBy(() -> catalog.savePriceList("vero", "89", List.of(), DEC_2));
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_3);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_3);

        assertThat(collectedDays()).containsExactly(DEC_1, DEC_3);
    }

    @Test
    void product_that_was_missing_for_weeks_returns_with_todays_price() {
        LocalDate dec30 = LocalDate.of(2026, 12, 30);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "40")), DEC_1);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_2);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_3);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65"), product("ЛЕБ 500ГР", "48")), dec30);

        assertThat(savedPeriods())
                .containsExactly(
                        period("МЛЕКО 1Л", "65.00", DEC_1, null),
                        period("ЛЕБ 500ГР", "40.00", DEC_1, DEC_2),
                        period("ЛЕБ 500ГР", "48.00", dec30, null));
    }

    /** DEC_2 was not collected. The period stays one, and collected_day tells that we saw nothing on that day. */
    @Test
    void day_without_a_collection_does_not_split_a_period() {
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_1);
        catalog.savePriceList("vero", "89", List.of(product("МЛЕКО 1Л", "65")), DEC_3);

        assertThat(savedPeriods()).containsExactly(period("МЛЕКО 1Л", "65.00", DEC_1, null));
        assertThat(collectedDays()).containsExactly(DEC_1, DEC_3);
    }

    private List<LocalDate> collectedDays() {
        return jdbc.sql("SELECT day FROM collected_day ORDER BY day")
                .query(LocalDate.class)
                .list();
    }

    private static PublishedProduct product(String name, String price) {
        return new PublishedProduct(name, new BigDecimal(price), new BigDecimal(price));
    }

    private record SavedPeriod(String name, BigDecimal price, LocalDate validFrom, LocalDate validTo) {}

    private static SavedPeriod period(String name, String price, LocalDate validFrom, LocalDate validTo) {
        return new SavedPeriod(name, new BigDecimal(price), validFrom, validTo);
    }

    private List<SavedPeriod> savedPeriods() {
        return jdbc.sql("""
                SELECT store_product.name, price_period.price, price_period.valid_from, price_period.valid_to
                FROM price_period
                JOIN store_product ON store_product.id = price_period.store_product_id
                ORDER BY price_period.id
                """).query(SavedPeriod.class).list();
    }
}
