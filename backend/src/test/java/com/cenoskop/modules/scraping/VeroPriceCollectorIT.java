package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.cenoskop.TestcontainersConfiguration;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/** From the HTML of Vero to rows in the database, without the internet. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class VeroPriceCollectorIT {

    /** 23:30 in UTC on 31 December is already 00:30 on 1 January in Skopje. */
    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneId.of("Europe/Skopje"));
        }
    }

    /** Replaces the real download with a fake one. */
    @MockitoBean
    PageFetcher fetcher;

    @Autowired
    VeroPriceCollector collector;

    @Autowired
    JdbcClient jdbc;

    @Test
    void saves_the_published_prices_with_the_date_in_skopje() {
        when(fetcher.fetch("https://pricelist.vero.com.mk/89_1.html"))
                .thenReturn(
                        "<p>Последно ажурирање: 1/1/2027 8:02</p><table><tr><td>МЛЕКО 1Л</td><td>59</td><td></td><td></td><td></td><td>65</td>"
                                + "<td></td><td></td><td></td><td></td></tr></table>");

        collector.collect("89");

        assertThat(savedPrices())
                .containsExactly(new SavedPrice(
                        "МЛЕКО 1Л", new BigDecimal("59.00"), new BigDecimal("65.00"), LocalDate.of(2027, 1, 1)));
    }

    private record SavedPrice(String name, BigDecimal price, BigDecimal regularPrice, LocalDate validFrom) {}

    private List<SavedPrice> savedPrices() {
        return jdbc.sql("""
                        SELECT store_product.name, price_period.price, price_period.regular_price, price_period.valid_from
                        FROM price_period
                        JOIN store_product ON store_product.id = price_period.store_product_id
                        """).query(SavedPrice.class).list();
    }
}
