package com.cenoskop.modules.scraping;

import com.cenoskop.modules.scraping.domain.RunStatus;
import java.time.OffsetDateTime;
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
}
