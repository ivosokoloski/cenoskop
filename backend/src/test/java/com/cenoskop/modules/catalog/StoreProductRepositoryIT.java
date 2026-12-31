package com.cenoskop.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.cenoskop.TestcontainersConfiguration;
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
class StoreProductRepositoryIT {

    @Autowired
    StoreProductRepository products;

    @Autowired
    JdbcClient jdbc;

    @Test
    void new_product_is_added() {
        long chainId = insertChain("test-chain");

        products.findOrCreate(chainId, "МЛЕКО 1Л");

        assertThat(savedNames()).containsExactly("МЛЕКО 1Л");
    }

    @Test
    void same_product_is_not_added_twice() {
        long chainId = insertChain("test-chain");

        long firstProductId = products.findOrCreate(chainId, "МЛЕКО 1Л");
        long secondProductId = products.findOrCreate(chainId, "Млеко   1л");

        assertThat(firstProductId).isEqualTo(secondProductId);
        assertThat(savedNames()).containsExactly("Млеко   1л");
    }

    @Test
    void two_chains_have_separate_products() {
        long chainId = insertChain("test-chain");
        long chainId2 = insertChain("test-chain2");

        long firstProduct = products.findOrCreate(chainId, "МЛЕКО 1Л");
        long seconudProduct = products.findOrCreate(chainId2, "МЛЕКО 1Л");

        assertThat(firstProduct).isNotEqualTo(seconudProduct);
    }

    private List<String> savedNames() {
        return jdbc.sql("SELECT name FROM store_product ORDER BY id")
                .query(String.class)
                .list();
    }

    private long insertChain(String code) {
        return jdbc.sql("INSERT INTO chain (code, name) VALUES (:code, 'Test chain') RETURNING id")
                .param("code", code)
                .query(Long.class)
                .single();
    }
}
