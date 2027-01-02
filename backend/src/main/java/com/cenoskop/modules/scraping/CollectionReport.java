package com.cenoskop.modules.scraping;

import com.cenoskop.modules.scraping.domain.CollectionHealth;
import java.time.LocalDate;

/** What GET /api/health/collection returns. The day is null if prices were never collected. */
record CollectionReport(CollectionHealth health, LocalDate day, int productsSaved) {}
