package com.cenoskop.modules.scraping.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CollectionHealthTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    @Test
    void successful_run_today_is_ok() {
        RunSummary latest = new RunSummary(TODAY, RunStatus.SUCCEEDED, 1000);

        assertThat(CollectionHealth.of(TODAY, latest, 1000)).isEqualTo(CollectionHealth.OK);
    }

    @Test
    void no_run_today_is_missing() {
        RunSummary latest = new RunSummary(TODAY.minusDays(1), RunStatus.SUCCEEDED, 1000);

        assertThat(CollectionHealth.of(TODAY, latest, 1000)).isEqualTo(CollectionHealth.MISSING);
    }

    @Test
    void partial_run_is_not_ok() {
        RunSummary latest = new RunSummary(TODAY, RunStatus.PARTIAL, 1000);

        assertThat(CollectionHealth.of(TODAY, latest, 1000)).isEqualTo(CollectionHealth.NOT_SUCCEEDED);
    }

    @Test
    void big_drop_is_not_ok() {
        RunSummary latest = new RunSummary(TODAY, RunStatus.SUCCEEDED, 799);

        assertThat(CollectionHealth.of(TODAY, latest, 1000)).isEqualTo(CollectionHealth.TOO_FEW_PRODUCTS);
    }

    @Test
    void small_drop_is_ok() {
        RunSummary latest = new RunSummary(TODAY, RunStatus.SUCCEEDED, 800);

        assertThat(CollectionHealth.of(TODAY, latest, 1000)).isEqualTo(CollectionHealth.OK);
    }
}
