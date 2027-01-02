package com.cenoskop.modules.scraping.domain;

import java.time.LocalDate;

/** The result of one collection: on which day, how it went and how many products were saved. */
public record RunSummary(LocalDate day, RunStatus status, int productsSaved) {}
