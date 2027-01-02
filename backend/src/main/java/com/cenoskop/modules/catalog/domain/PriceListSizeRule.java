package com.cenoskop.modules.catalog.domain;

/** Decides whether a price list is too short to be the whole list of a store. */
public final class PriceListSizeRule {

    private PriceListSizeRule() {}

    /** A list with fewer than half of the valid prices is probably incomplete (ADR-0021). */
    public static boolean looksIncomplete(int published, int open) {
        return published * 2 < open;
    }
}
