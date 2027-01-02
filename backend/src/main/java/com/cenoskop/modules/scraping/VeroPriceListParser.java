package com.cenoskop.modules.scraping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

/** Reads one page of a Vero price list. It only parses HTML and never uses the network. */
@Component
class VeroPriceListParser {

    private static final int COLUMN_COUNT = 10;
    private static final int NAME_COLUMN = 0;
    private static final int PRICE_COLUMN = 1;
    private static final int REGULAR_PRICE_COLUMN = 5;
    private static final Pattern UPDATED = Pattern.compile("Последно ажурирање: (\\d{1,2}/\\d{1,2}/\\d{4})");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d/M/uuuu");

    List<PublishedPrice> parse(String html) {
        Document page = Jsoup.parse(html);
        List<PublishedPrice> prices = new ArrayList<>();

        for (Element row : page.select("tr")) {
            Elements cells = row.select("> td");
            // The logo, the title and the header are also table rows, but not products.
            if (cells.size() != COLUMN_COUNT) {
                continue;
            }
            String name = cells.get(NAME_COLUMN).text();
            BigDecimal price = new BigDecimal(cells.get(PRICE_COLUMN).text());
            BigDecimal regularPrice =
                    new BigDecimal(cells.get(REGULAR_PRICE_COLUMN).text());
            prices.add(new PublishedPrice(name, price, regularPrice));
        }
        return prices;
    }

    String nextPage(String html) {
        Document page = Jsoup.parse(html);
        Element nextPageLink = page.selectFirst("a:contains(🠊)");
        if (nextPageLink != null) {
            return nextPageLink.attr("href");
        }
        return null;
    }

    /** The day on which the chain last updated this page. */
    LocalDate updatedOn(String html) {
        Matcher matcher = UPDATED.matcher(Jsoup.parse(html).text());
        if (!matcher.find()) {
            throw new IllegalStateException("The page has no update date");
        }
        return LocalDate.parse(matcher.group(1), DATE);
    }
}
