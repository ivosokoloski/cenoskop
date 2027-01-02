package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class VeroPriceListParserTest {

    private final VeroPriceListParser parser = new VeroPriceListParser();

    @Test
    void reads_name_and_price_of_every_product() throws IOException {
        List<PublishedPrice> prices = parser.parse(readPage("vero-page.html"));

        assertThat(prices)
                .containsExactly(
                        new PublishedPrice("УЗО ПИЛАВАС 1Л", new BigDecimal("479"), new BigDecimal("755")),
                        new PublishedPrice(
                                "CEDALKA ZA LIMON PVC SO STAKLEN SAD 300ml",
                                new BigDecimal("59"),
                                new BigDecimal("59")));
    }

    /** Reads a saved page from src/test/resources/scraping. */
    private static String readPage(String fileName) throws IOException {
        try (InputStream in = VeroPriceListParserTest.class.getResourceAsStream("/scraping/" + fileName)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void finds_the_next_page() throws IOException {
        String nextPage = parser.nextPage(readPage("vero-page.html"));

        assertThat(nextPage).isEqualTo("89_2.html");
    }

    @Test
    void last_page_has_no_next_page() {
        String nextPage = parser.nextPage("<a href=\"89_7.html\">🠈</a>");

        assertThat(nextPage).isNull();
    }

    @Test
    void reads_the_update_date() throws IOException {
        LocalDate updatedOn = parser.updatedOn(readPage("vero-page.html"));
        assertThat(updatedOn).isEqualTo(LocalDate.of(2026, 12, 29));
    }
}
