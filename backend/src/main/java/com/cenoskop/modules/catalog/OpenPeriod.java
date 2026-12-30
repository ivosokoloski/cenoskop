package com.cenoskop.modules.catalog;

import com.cenoskop.modules.catalog.domain.Prices;
import java.time.LocalDate;

/** The price period that is still valid, so it has no end date. */
record OpenPeriod(long id, Prices prices, LocalDate validFrom) {}
