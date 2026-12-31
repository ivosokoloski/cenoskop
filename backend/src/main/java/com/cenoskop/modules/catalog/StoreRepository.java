package com.cenoskop.modules.catalog;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL for stores. */
@Repository
class StoreRepository {

    private final JdbcClient jdbcClient;

    StoreRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    record Store(long id, long chainId) {}

    Optional<Store> find(String chainCode, String storeCode) {
        return jdbcClient
                .sql("""
                        SELECT store.id, store.chain_id
                        FROM store
                        JOIN chain ON chain.id = store.chain_id
                        WHERE chain.code = :chainCode
                          AND store.external_code = :storeCode
                        """)
                .param("chainCode", chainCode)
                .param("storeCode", storeCode)
                .query(Store.class)
                .optional();
    }

    List<String> findCodes(String chainCode) {
        return jdbcClient
                .sql("""
                        SELECT store.external_code
                        FROM store
                        JOIN chain ON chain.id = store.chain_id
                        WHERE chain.code = :chainCode
                        ORDER BY store.id
                        """)
                .param("chainCode", chainCode)
                .query(String.class)
                .list();
    }
}
