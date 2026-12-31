package com.cenoskop.modules.scraping.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RunStatusTest {

    @Test
    void all_stores_succeeded() {
        assertThat(RunStatus.of(14, 0)).isEqualTo(RunStatus.SUCCEEDED);
    }

    @Test
    void some_stores_failed() {
        assertThat(RunStatus.of(13, 1)).isEqualTo(RunStatus.PARTIAL);
    }

    @Test
    void no_store_succeeded() {
        assertThat(RunStatus.of(0, 14)).isEqualTo(RunStatus.FAILED);
    }

    @Test
    void no_stores_at_all() {
        assertThat(RunStatus.of(0, 0)).isEqualTo(RunStatus.FAILED);
    }
}
