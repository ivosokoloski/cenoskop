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
     * @param normalProducts how many products a normal collection saves
     */
    public static CollectionHealth of(LocalDate today, RunSummary latest, int normalProducts) {
        // The newest collection is from another day, so today there was none.
        if (!latest.day().equals(today)) {
            return MISSING;
        }

        if (latest.status() != RunStatus.SUCCEEDED) {
            return NOT_SUCCEEDED;
        }
        if (latest.productsSaved() * 100 < normalProducts * 80) {
            return TOO_FEW_PRODUCTS;
        }

        return OK;
    }
}
