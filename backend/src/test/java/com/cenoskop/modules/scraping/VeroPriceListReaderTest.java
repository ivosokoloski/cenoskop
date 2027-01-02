package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VeroPriceListReaderTest {

    private static final String BASE_URL = "https://pricelist.vero.com.mk/";

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    /** The fake internet: address -> HTML. */
    private final Map<String, String> pages = new HashMap<>();

    private final PageFetcher fakeFetcher = url -> pages.get(url);
    private final VeroPriceListReader reader = new VeroPriceListReader(fakeFetcher, new VeroPriceListParser());

    @Test
    void reads_a_price_list_with_one_page() {
        pages.put(BASE_URL + "89_1.html", page(row("МЛЕКО 1Л", "65")));

        List<PublishedPrice> prices = reader.read("89", TODAY);

        assertThat(prices).containsExactly(published("МЛЕКО 1Л", "65"));
    }

    /** Joins rows and links into one page that was updated today. */
    private static String page(String... parts) {
        return pageFrom("2/1/2027", parts);
    }

    private static String pageFrom(String date, String... parts) {
        return "<p>Последно ажурирање: " + date + " 8:01</p><table>" + String.join("", parts) + "</table>";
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

        List<PublishedPrice> prices = reader.read("89", TODAY);

        assertThat(prices).containsExactly(published("МЛЕКО 1Л", "65"), published("ЛЕБ 500ГР", "40"));
    }

    @Test
    void ambiguous_name_on_two_pages_is_removed() {
        pages.put(BASE_URL + "89_1.html", page(row("ЛЕБ 500ГР", "40"), linkToNext("89_2.html")));
        pages.put(BASE_URL + "89_2.html", page(row("ЛЕБ 500ГР", "42")));

        List<PublishedPrice> prices = reader.read("89", TODAY);

        assertThat(prices).isEmpty();
    }

    @Test
    void stops_when_pages_never_end() {
        pages.put(BASE_URL + "89_1.html", page(row("ЛЕБ 500ГР", "40"), linkToNext("89_1.html")));

        assertThatThrownBy(() -> reader.read("89", TODAY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Too many pages for store 89");
    }

    @Test
    void page_without_products_is_an_error() {
        pages.put(BASE_URL + "89_1.html", page(row("МЛЕКО 1Л", "65"), linkToNext("89_2.html")));
        pages.put(BASE_URL + "89_2.html", "<html>Maintenance</html>");

        assertThatThrownBy(() -> reader.read("89", TODAY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No products on page 89_2.html");
    }

    @Test
    void list_that_was_not_updated_today_is_an_error() {
        pages.put(BASE_URL + "89_1.html", pageFrom("1/1/2027", row("МЛЕКО 1Л", "65")));

        assertThatThrownBy(() -> reader.read("89", TODAY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Page 89_1.html is from 2027-01-01, not from 2027-01-02");
    }
}
