package com.cenoskop.modules.catalog;

import com.cenoskop.shared.ProductNames;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL for the products of a chain. */
@Repository
class StoreProductRepository {

    private final JdbcClient jdbcClient;

    StoreProductRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Returns the id of the product with this name, and adds the product if the chain does not have it yet. */
    long findOrCreate(long chainId, String name) {
        // DO UPDATE and not DO NOTHING, because DO NOTHING would not return the id of an existing row.
        return jdbcClient
                .sql("""
                        INSERT INTO store_product (chain_id, name, normalized_name)
                        VALUES (:chainId, :name, :normalizedName)
                        ON CONFLICT (chain_id, normalized_name) DO UPDATE SET name = EXCLUDED.name
                        RETURNING id
                        """)
                .param("chainId", chainId)
                .param("name", name)
                .param("normalizedName", ProductNames.normalize(name))
                .query(Long.class)
                .single();
    }
}
