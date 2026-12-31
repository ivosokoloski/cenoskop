package com.cenoskop.modules.scraping.domain;

/** How a collection of all stores of a chain went (ADR-0019). */
public enum RunStatus {
    RUNNING,
    SUCCEEDED,
    PARTIAL,
    FAILED;

    /** The status of a finished collection. */
    public static RunStatus of(int storesSucceeded, int storesFailed) {
        if (storesSucceeded == 0) {
            return FAILED;
        }
        if (storesFailed > 0) {
            return PARTIAL;
        }
        return SUCCEEDED;
    }
}
