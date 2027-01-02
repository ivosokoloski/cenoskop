package com.cenoskop.modules.catalog;

import com.cenoskop.modules.catalog.CatalogFacade.PublishedProduct;
import com.cenoskop.modules.catalog.domain.PriceListSizeRule;
import com.cenoskop.modules.catalog.domain.Prices;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saves the whole price list of a store: everything or nothing. */
@Service
class PriceListService {

    private final StoreRepository stores;
    private final StoreProductRepository storeProducts;
    private final PriceHistoryService priceHistory;
    private final PricePeriodRepository periods;
    private final CollectedDayRepository collectedDays;

    PriceListService(
            StoreRepository stores,
            StoreProductRepository storeProducts,
            PriceHistoryService priceHistory,
            PricePeriodRepository periods,
            CollectedDayRepository collectedDays) {
        this.stores = stores;
        this.storeProducts = storeProducts;
        this.priceHistory = priceHistory;
        this.periods = periods;
        this.collectedDays = collectedDays;
    }

    @Transactional
    public void save(String chainCode, String storeCode, List<PublishedProduct> products, LocalDate day) {
        if (products.isEmpty()) {
            throw new IllegalArgumentException("Empty price list for " + chainCode + " " + storeCode);
        }
        StoreRepository.Store store = stores.find(chainCode, storeCode)
                .orElseThrow(() -> new IllegalArgumentException("Unknown store " + chainCode + " " + storeCode));

        int open = periods.countOpen(store.id());
        if (PriceListSizeRule.looksIncomplete(products.size(), open)) {
            throw new IllegalStateException("Only " + products.size() + " products for " + chainCode + " " + storeCode
                    + ", expected about " + open);
        }
        List<Long> publishedProductIds = new ArrayList<>();
        for (PublishedProduct product : products) {
            long productId = storeProducts.findOrCreate(store.chainId(), product.name());
            publishedProductIds.add(productId);

            Prices prices = new Prices(product.price(), product.regularPrice());
            priceHistory.savePrice(store.id(), productId, prices, day);
        }

        periods.closeMissing(store.id(), publishedProductIds, day);
        collectedDays.add(store.id(), day);
    }
}
