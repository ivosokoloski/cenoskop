package com.cenoskop.modules.catalog.domain;

/** What to do with the price history after reading a published price. */
public enum PriceDecision {
    /** Nothing changed, so the current period continues. */
    KEEP_CURRENT,
    REPLACE_CURRENT,
    START_FIRST
}
