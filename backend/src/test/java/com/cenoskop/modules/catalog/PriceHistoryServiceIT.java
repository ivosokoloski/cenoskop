package com.cenoskop.modules.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.cenoskop.TestcontainersConfiguration;
import com.cenoskop.modules.catalog.domain.Prices;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PriceHistoryServiceIT {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);

    @Autowired
    PriceHistoryService service;

    @Autowired
    JdbcClient jdbc;

    private long storeId;
    private long milkId;

    @BeforeEach
    void createStoreAndProduct() {
        long chainId = jdbc.sql("INSERT INTO chain (code, name) VALUES ('test-chain', 'Test chain') RETURNING id")
                .query(Long.class)
                .single();
        storeId = insertForChain(chainId, """
                INSERT INTO store (chain_id, external_code, name)
                VALUES (:chainId, '89', 'Test store') RETURNING id
                """);
        milkId = insertForChain(chainId, """
                INSERT INTO store_product (chain_id, name, normalized_name)
                VALUES (:chainId, 'Milk', 'MILK') RETURNING id
                """);
    }

    @Test
    void first_price_starts_a_period() {
        service.savePrice(storeId, milkId, prices("59", "65"), DEC_1);

        assertThat(savedPeriods()).containsExactly(period("59.00", "65.00", DEC_1, null));
    }

    @Test
    void same_price_adds_nothing() {
        service.savePrice(storeId, milkId, prices("59", "65"), DEC_1);
        service.savePrice(storeId, milkId, prices("59", "65"), DEC_10);

        assertThat(savedPeriods()).containsExactly(period("59.00", "65.00", DEC_1, null));
    }

    @Test
    void changed_price_closes_the_old_period() {
        service.savePrice(storeId, milkId, prices("59", "65"), DEC_1);
        service.savePrice(storeId, milkId, prices("55", "65"), DEC_10);

        assertThat(savedPeriods())
                .containsExactly(period("59.00", "65.00", DEC_1, DEC_10), period("55.00", "65.00", DEC_10, null));
    }

    @Test
    void second_change_on_the_same_day_corrects_the_price() {
        service.savePrice(storeId, milkId, prices("59", "65"), DEC_1);
        service.savePrice(storeId, milkId, prices("55", "65"), DEC_1);

        assertThat(savedPeriods()).containsExactly(period("55.00", "65.00", DEC_1, null));
    }

    /** One row of price_period, without the ids. */
    private record SavedPeriod(BigDecimal price, BigDecimal regularPrice, LocalDate validFrom, LocalDate validTo) {}

    private List<SavedPeriod> savedPeriods() {
        return jdbc.sql("SELECT price, regular_price, valid_from, valid_to FROM price_period ORDER BY valid_from")
                .query(SavedPeriod.class)
                .list();
    }

    private static SavedPeriod period(String price, String regularPrice, LocalDate validFrom, LocalDate validTo) {
        return new SavedPeriod(new BigDecimal(price), new BigDecimal(regularPrice), validFrom, validTo);
    }

    private static Prices prices(String price, String regularPrice) {
        return new Prices(new BigDecimal(price), new BigDecimal(regularPrice));
    }

    private long insertForChain(long chainId, String sql) {
        return jdbc.sql(sql).param("chainId", chainId).query(Long.class).single();
    }
}
