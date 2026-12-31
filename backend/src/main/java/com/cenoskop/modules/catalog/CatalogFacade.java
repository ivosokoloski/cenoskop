package com.cenoskop.modules.catalog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/** The only entrance to the catalog for other modules. */
@Service
public class CatalogFacade {

    private final PriceListService priceLists;
    private final StoreRepository stores;

    CatalogFacade(PriceListService priceLists, StoreRepository stores) {
        this.priceLists = priceLists;
        this.stores = stores;
    }

    /** A product as the chain published it. regularPrice may be null. */
    public record PublishedProduct(String name, BigDecimal price, BigDecimal regularPrice) {}

    /** The codes of all stores of a chain, for example "89" and "91" for "vero". */
    public List<String> storeCodes(String chainCode) {
        return stores.findCodes(chainCode);
    }

    /**
     * Saves the whole price list of one store. Products that are not in the list have no price from that day on.
     *
     * @param chainCode for example "vero"
     * @param storeCode the code the chain uses for the store, for example "89"
     */
    public void savePriceList(String chainCode, String storeCode, List<PublishedProduct> products, LocalDate day) {
        priceLists.save(chainCode, storeCode, products, day);
    }
}
