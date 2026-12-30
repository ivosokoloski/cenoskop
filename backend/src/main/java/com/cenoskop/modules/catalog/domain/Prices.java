package com.cenoskop.modules.catalog.domain;

import java.math.BigDecimal;

/**
 * The two prices a chain publishes for a product (ADR-0015).
 *
 * @param price what the customer pays that day
 * @param regularPrice the price without a discount, or null if the chain does not publish it
 */
public record Prices(BigDecimal price, BigDecimal regularPrice) {
    public Prices {
        price = price.setScale(2);
        if (regularPrice != null) {
            regularPrice = regularPrice.setScale(2);
        }
    }
}
