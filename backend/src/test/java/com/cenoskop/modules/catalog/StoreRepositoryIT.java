package com.cenoskop.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.cenoskop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class StoreRepositoryIT {

    @Autowired
    StoreRepository stores;

    @Test
    void finds_the_14_vero_stores() {
        assertThat(stores.findCodes("vero")).hasSize(14).startsWith("89", "91").endsWith("164");
    }
}
