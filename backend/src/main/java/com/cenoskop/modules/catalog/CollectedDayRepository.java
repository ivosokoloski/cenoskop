package com.cenoskop.modules.catalog;

import java.time.LocalDate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL for the days on which a store was collected (ADR-0023). */
@Repository
class CollectedDayRepository {

    private final JdbcClient jdbcClient;

    CollectedDayRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Adding the same day again changes nothing. */
    void add(long storeId, LocalDate day) {
        jdbcClient.sql("""
                        INSERT INTO collected_day (store_id, day)
                        VALUES (:storeId, :day)
                        ON CONFLICT DO NOTHING
                        """).param("storeId", storeId).param("day", day).update();
    }
}
