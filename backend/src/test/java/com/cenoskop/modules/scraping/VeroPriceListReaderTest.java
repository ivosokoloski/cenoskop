package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VeroPriceListReaderTest {

    private static final String BASE_URL = "https://pricelist.vero.com.mk/";

    /** The fake internet: address -> HTML. */
    private final Map<String, String> pages = new HashMap<>();

    private final PageFetcher fakeFetcher = url -> pages.get(url);
    private final VeroPriceListReader reader = new VeroPriceListReader(fakeFetcher, new VeroPriceListParser());

    @Test
    void reads_a_price_list_with_one_page() {
        pages.put(BASE_URL + "89_1.html", page(row("МЛЕКО 1Л", "65")));

        List<PublishedPrice> prices = reader.read("89");

        assertThat(prices).containsExactly(published("МЛЕКО 1Л", "65"));
    }

    /** Joins rows and links into one page. */
    private static String page(String... parts) {
        return "<table>" + String.join("", parts) + "</table>";
    }

    /** A product without a discount: both prices are the same. */
    private static String row(String name, String price) {
        return "<tr><td>" + name + "</td><td>" + price + "</td><td></td><td></td><td></td><td>" + price
                + "</td><td></td><td></td><td></td><td></td></tr>";
    }

    private static String linkToNext(String href) {
        return "<tr><td><a href=\"" + href + "\">🠊</a></td></tr>";
    }

    private static PublishedPrice published(String name, String price) {
        return new PublishedPrice(name, new BigDecimal(price), new BigDecimal(price));
    }

    @Test
    void reads_all_pages() {
        pages.put(BASE_URL + "89_1.html", page(row("МЛЕКО 1Л", "65"), linkToNext("89_2.html")));
        pages.put(BASE_URL + "89_2.html", page(row("ЛЕБ 500ГР", "40")));

        List<PublishedPrice> prices = reader.read("89");

        assertThat(prices).containsExactly(published("МЛЕКО 1Л", "65"), published("ЛЕБ 500ГР", "40"));
    }

    @Test
    void ambiguous_name_on_two_pages_is_removed() {
        pages.put(BASE_URL + "89_1.html", page(row("ЛЕБ 500ГР", "40"), linkToNext("89_2.html")));
        pages.put(BASE_URL + "89_2.html", page(row("ЛЕБ 500ГР", "42")));

        List<PublishedPrice> prices = reader.read("89");

        assertThat(prices).isEmpty();
    }

    @Test
    void stops_when_pages_never_end() {
        pages.put(BASE_URL + "89_1.html", page(row("ЛЕБ 500ГР", "40"), linkToNext("89_1.html")));

        assertThatThrownBy(() -> reader.read("89"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Too many pages for store 89");
    }
}
