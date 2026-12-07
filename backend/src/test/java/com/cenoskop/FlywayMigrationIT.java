package com.cenoskop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class FlywayMigrationIT {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void extensions_are_installed() {
        // pg_extension lists the extensions installed in the database.
        List<String> names = jdbc.queryForList("select extname from pg_extension", String.class);

        assertThat(names).contains("vector", "pg_trgm", "btree_gist");
    }
}
