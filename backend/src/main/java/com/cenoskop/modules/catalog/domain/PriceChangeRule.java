package com.cenoskop.modules.catalog.domain;

/** Decides whether a published price changes the price history. */
public final class PriceChangeRule {

    private PriceChangeRule() {}

    /**
     * @param current the prices of the open period, or null if the product has no open period in this store
     * @param published the prices the store publishes today
     */
    public static PriceDecision decide(Prices current, Prices published) {

        if (current == null) {
            return PriceDecision.START_FIRST;
        }
        if (current.equals(published)) {
            return PriceDecision.KEEP_CURRENT;
        }
        return PriceDecision.REPLACE_CURRENT;
    }
}
