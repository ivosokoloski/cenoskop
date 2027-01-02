package com.cenoskop.modules.scraping.domain;

import java.time.LocalDate;

/** Whether today's collection is fine, or why it is not (ADR-0020). */
public enum CollectionHealth {
    OK,
    MISSING,
    NOT_SUCCEEDED,
    TOO_FEW_PRODUCTS;

    /**
     * @param latest the newest collection
     * @param previousProducts how many products the successful collection before it saved
     */
    public static CollectionHealth of(LocalDate today, RunSummary latest, int previousProducts) {
        // The newest collection is from another day, so today there was none.
        if (!latest.day().equals(today)) {
            return MISSING;
        }

        if (latest.status() != RunStatus.SUCCEEDED) {
            return NOT_SUCCEEDED;
        }
        if (latest.productsSaved() * 100 < previousProducts * 80) {
            return TOO_FEW_PRODUCTS;
        }

        return OK;
    }
}
