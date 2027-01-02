package com.cenoskop.modules.scraping;

import com.cenoskop.modules.catalog.CatalogFacade;
import com.cenoskop.modules.catalog.CatalogFacade.PublishedProduct;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Downloads today's price list of a Vero store and saves it in the catalog. */
@Component
class VeroPriceCollector {

    private static final String CHAIN_CODE = "vero";

    private final VeroPriceListReader reader;
    private final CatalogFacade catalog;
    private final Clock clock;

    VeroPriceCollector(VeroPriceListReader reader, CatalogFacade catalog, Clock clock) {
        this.reader = reader;
        this.catalog = catalog;
        this.clock = clock;
    }

    /** Returns how many products were saved. */
    int collect(String storeCode) {
        LocalDate today = LocalDate.now(clock);
        List<PublishedPrice> prices = reader.read(storeCode, today);

        List<PublishedProduct> products = new ArrayList<>();
        for (PublishedPrice price : prices) {
            products.add(new PublishedProduct(price.name(), price.price(), price.regularPrice()));
        }
        catalog.savePriceList(CHAIN_CODE, storeCode, products, today);

        return prices.size();
    }
}
