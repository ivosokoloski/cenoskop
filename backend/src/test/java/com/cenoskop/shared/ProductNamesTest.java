package com.cenoskop.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductNamesTest {

    @Test
    void clean_name_stays_the_same() {
        assertThat(ProductNames.normalize("МЛЕКО 1Л")).isEqualTo("МЛЕКО 1Л");
    }

    @Test
    void removes_spaces_at_both_ends() {
        assertThat(ProductNames.normalize(" МЛЕКО 1Л ")).isEqualTo("МЛЕКО 1Л");
    }

    @Test
    void joins_repeated_spaces() {
        assertThat(ProductNames.normalize(" МЛЕКО    1Л ")).isEqualTo("МЛЕКО 1Л");
    }

    @Test
    void uses_upper_case() {
        assertThat(ProductNames.normalize("млеко 1л")).isEqualTo("МЛЕКО 1Л");
    }
}
