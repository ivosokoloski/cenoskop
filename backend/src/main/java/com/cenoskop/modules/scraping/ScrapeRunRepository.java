package com.cenoskop.modules.scraping;

import com.cenoskop.modules.scraping.domain.RunStatus;
import com.cenoskop.modules.scraping.domain.RunSummary;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL for the record of every collection (ADR-0019). */
@Repository
class ScrapeRunRepository {

    private final JdbcClient jdbcClient;

    ScrapeRunRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Adds a running collection and returns its id. */
    long start(String chainCode, OffsetDateTime startedAt) {
        return jdbcClient
                .sql("""
                        INSERT INTO scrape_run (chain_code, status, started_at)
                        VALUES (:chainCode, :status, :startedAt)
                        RETURNING id
                        """)
                .param("chainCode", chainCode)
                .param("status", RunStatus.RUNNING.name())
                .param("startedAt", startedAt)
                .query(Long.class)
                .single();
    }

    void finish(
            long runId,
            RunStatus status,
            OffsetDateTime finishedAt,
            int storesSucceeded,
            int storesFailed,
            int productsSaved) {
        jdbcClient
                .sql("""
                        UPDATE scrape_run
                        SET status = :status,
                            finished_at = :finishedAt,
                            stores_succeeded = :storesSucceeded,
                            stores_failed = :storesFailed,
                            products_saved = :productsSaved
                        WHERE id = :runId
                        """)
                .param("runId", runId)
                .param("status", status.name())
                .param("finishedAt", finishedAt)
                .param("storesSucceeded", storesSucceeded)
                .param("storesFailed", storesFailed)
                .param("productsSaved", productsSaved)
                .update();
    }

    /** The newest collection of a chain; empty if there has never been one. */
    Optional<RunSummary> findLatest(String chainCode) {
        return jdbcClient
                .sql("""
                        SELECT (started_at AT TIME ZONE 'Europe/Skopje')::date AS day, status, products_saved
                        FROM scrape_run
                        WHERE chain_code = :chainCode
                        ORDER BY started_at DESC
                        LIMIT 1
                        """)
                .param("chainCode", chainCode)
                .query(RunSummary.class)
                .optional();
    }

    /**
     * How many products a normal collection saves: the best of the last 7 successful collections before the given day.
     * One bad day therefore never becomes the new normal. Returns 0 if there is no successful collection yet.
     */
    int findNormalProducts(String chainCode, LocalDate day) {
        return jdbcClient
                .sql("""
                        SELECT COALESCE(MAX(products_saved), 0)
                        FROM (
                            SELECT products_saved
                            FROM scrape_run
                            WHERE chain_code = :chainCode
                              AND status = 'SUCCEEDED'
                              AND (started_at AT TIME ZONE 'Europe/Skopje')::date < :day
                            ORDER BY started_at DESC
                            LIMIT 7
                        ) AS last_successful
                        """)
                .param("chainCode", chainCode)
                .param("day", day)
                .query(Integer.class)
                .single();
    }
}
