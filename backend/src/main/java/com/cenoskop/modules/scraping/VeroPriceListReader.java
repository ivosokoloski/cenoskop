package com.cenoskop.modules.scraping;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Reads the whole price list of one Vero store, page by page. */
@Component
class VeroPriceListReader {

    private static final String BASE_URL = "https://pricelist.vero.com.mk/";
    private static final int MAX_PAGES = 100;

    private final PageFetcher fetcher;
    private final VeroPriceListParser parser;

    VeroPriceListReader(PageFetcher fetcher, VeroPriceListParser parser) {
        this.fetcher = fetcher;
        this.parser = parser;
    }

    /**
     * @param storeCode the number Vero uses for the store in its links, for example
     *                  "89" for Vero 1
     */
    List<PublishedPrice> read(String storeCode) {
        ArrayList<PublishedPrice> allPrices = new ArrayList<>();
        String page = storeCode + "_1.html";
        int pageCount = 0;
        while (page != null) {
            if (pageCount++ >= MAX_PAGES) {
                throw new IllegalStateException("Too many pages for store " + storeCode);
            }
            String html = fetcher.fetch(BASE_URL + page);
            List<PublishedPrice> prices = parser.parse(html);
            allPrices.addAll(prices);
            page = parser.nextPage(html);
        }
        return AmbiguousNameRule.keepCertain(allPrices);
    }
}
