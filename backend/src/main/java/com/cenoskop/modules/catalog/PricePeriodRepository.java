package com.cenoskop.modules.catalog;

import com.cenoskop.modules.catalog.domain.Prices;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** SQL for the price history. It does not decide anything, see PriceHistoryService. */
@Repository
class PricePeriodRepository {

    private final JdbcClient jdbcClient;

    PricePeriodRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    Optional<OpenPeriod> findOpen(long storeId, long storeProductId) {
        return jdbcClient
                .sql("""
                        SELECT id, price, regular_price, valid_from
                        FROM price_period
                        WHERE store_id = :storeId
                          AND store_product_id = :storeProductId
                          AND valid_to IS NULL
                        """)
                .param("storeId", storeId)
                .param("storeProductId", storeProductId)
                .query((row, rowNumber) -> new OpenPeriod(
                        row.getLong("id"),
                        new Prices(row.getBigDecimal("price"), row.getBigDecimal("regular_price")),
                        row.getObject("valid_from", LocalDate.class)))
                .optional();
    }

    /** How many products have a valid price in this store now. */
    int countOpen(long storeId) {
        return jdbcClient
                .sql("""
                        SELECT count(*)
                        FROM price_period
                        WHERE store_id = :storeId
                          AND valid_to IS NULL
                        """)
                .param("storeId", storeId)
                .query(Integer.class)
                .single();
    }

    void start(long storeId, long storeProductId, Prices prices, LocalDate validFrom) {
        jdbcClient
                .sql("""
                        INSERT INTO price_period (store_id, store_product_id, price, regular_price, valid_from)
                        VALUES (:storeId, :storeProductId, :price, :regularPrice, :validFrom)
                        """)
                .param("storeId", storeId)
                .param("storeProductId", storeProductId)
                .param("price", prices.price())
                .param("regularPrice", prices.regularPrice())
                .param("validFrom", validFrom)
                .update();
    }

    void close(long periodId, LocalDate validTo) {
        jdbcClient
                .sql("""
                        UPDATE price_period
                        SET valid_to = :validTo
                        WHERE id = :periodId
                        """)
                .param("periodId", periodId)
                .param("validTo", validTo)
                .update();
    }

    void correct(long periodId, Prices prices) {
        jdbcClient
                .sql("""
                        UPDATE price_period
                        SET price = :price, regular_price = :regularPrice
                        WHERE id = :periodId
                        """)
                .param("periodId", periodId)
                .param("price", prices.price())
                .param("regularPrice", prices.regularPrice())
                .update();
    }

    /** Ends the open periods of the products that are not in today's price list (ADR-0018). */
    void closeMissing(long storeId, List<Long> publishedProductIds, LocalDate day) {
        jdbcClient
                .sql("""
                        UPDATE price_period
                        SET valid_to = :day
                        WHERE store_id = :storeId
                          AND valid_to IS NULL
                          AND valid_from < :day
                          AND store_product_id NOT IN (:publishedProductIds)
                        """)
                .param("day", day)
                .param("storeId", storeId)
                .param("publishedProductIds", publishedProductIds)
                .update();
    }
}
