package com.cenoskop.core.health;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Asks the database a trivial question to find out whether it answers. */
@Component
class DatabaseHealth {

    private final JdbcClient jdbcClient;

    // Constructor injection: Spring sees one constructor and passes the JdbcClient bean to it.
    DatabaseHealth(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Returns normally if the database answers, otherwise Spring throws a DataAccessException. */
    void check() {
        jdbcClient.sql("SELECT 1").query(Integer.class).single();
    }
}
