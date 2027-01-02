package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;

import com.cenoskop.TestcontainersConfiguration;
import com.cenoskop.modules.scraping.domain.RunStatus;
import com.cenoskop.modules.scraping.domain.RunSummary;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ScrapeRunRepositoryIT {

    private static final OffsetDateTime HALF_PAST_TEN = OffsetDateTime.parse("2026-12-31T10:30:00+01:00");

    @Autowired
    ScrapeRunRepository runs;

    @Autowired
    JdbcClient jdbc;

    @Test
    void started_run_is_running() {
        runs.start("vero", HALF_PAST_TEN);

        assertThat(savedRuns()).containsExactly(new SavedRun("vero", "RUNNING", false, 0, 0, 0));
    }

    @Test
    void finished_run_has_the_results() {
        long runId = runs.start("vero", HALF_PAST_TEN);
        runs.finish(runId, RunStatus.PARTIAL, HALF_PAST_TEN.plusHours(1), 14, 0, 100);

        assertThat(savedRuns()).containsExactly(new SavedRun("vero", "PARTIAL", true, 14, 0, 100));
    }

    @Test
    void finds_the_latest_run() {
        saveRun(HALF_PAST_TEN.minusDays(1), RunStatus.SUCCEEDED, 1000);
        saveRun(HALF_PAST_TEN, RunStatus.PARTIAL, 900);

        assertThat(runs.findLatest("vero"))
                .contains(new RunSummary(LocalDate.of(2026, 12, 31), RunStatus.PARTIAL, 900));
    }

    @Test
    void normal_products_ignore_runs_that_did_not_succeed() {
        saveRun(HALF_PAST_TEN.minusDays(2), RunStatus.SUCCEEDED, 1000);
        saveRun(HALF_PAST_TEN.minusDays(1), RunStatus.PARTIAL, 300);
        saveRun(HALF_PAST_TEN, RunStatus.SUCCEEDED, 950);

        assertThat(runs.findNormalProducts("vero", LocalDate.of(2026, 12, 31))).isEqualTo(1000);
    }

    @Test
    void one_bad_day_does_not_become_normal() {
        saveRun(HALF_PAST_TEN.minusDays(2), RunStatus.SUCCEEDED, 1000);
        saveRun(HALF_PAST_TEN.minusDays(1), RunStatus.SUCCEEDED, 300);
        saveRun(HALF_PAST_TEN, RunStatus.SUCCEEDED, 320);

        assertThat(runs.findNormalProducts("vero", LocalDate.of(2026, 12, 31))).isEqualTo(1000);
    }

    @Test
    void lasting_drop_becomes_normal_after_seven_successful_runs() {
        saveRun(HALF_PAST_TEN.minusDays(8), RunStatus.SUCCEEDED, 1000);
        for (int daysAgo = 7; daysAgo >= 1; daysAgo--) {
            saveRun(HALF_PAST_TEN.minusDays(daysAgo), RunStatus.SUCCEEDED, 300);
        }

        assertThat(runs.findNormalProducts("vero", LocalDate.of(2026, 12, 31))).isEqualTo(300);
    }

    private void saveRun(OffsetDateTime startedAt, RunStatus status, int productsSaved) {
        long runId = runs.start("vero", startedAt);
        runs.finish(runId, status, startedAt.plusMinutes(5), 14, 0, productsSaved);
    }

    private record SavedRun(
            String chainCode,
            String status,
            boolean finished,
            int storesSucceeded,
            int storesFailed,
            int productsSaved) {}

    private List<SavedRun> savedRuns() {
        return jdbc.sql("""
                SELECT chain_code, status, finished_at IS NOT NULL AS finished,
                       stores_succeeded, stores_failed, products_saved
                FROM scrape_run
                """).query(SavedRun.class).list();
    }
}
