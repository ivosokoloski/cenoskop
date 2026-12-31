package com.cenoskop.modules.scraping;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cenoskop.modules.catalog.CatalogFacade;
import java.util.List;
import org.junit.jupiter.api.Test;

class VeroDailyCollectionTest {

    private final CatalogFacade catalog = mock(CatalogFacade.class);
    private final VeroPriceCollector collector = mock(VeroPriceCollector.class);
    private final VeroDailyCollection dailyCollection = new VeroDailyCollection(catalog, collector);

    @Test
    void collects_every_store() {
        when(catalog.storeCodes("vero")).thenReturn(List.of("89", "91"));

        dailyCollection.collectAll();

        verify(collector).collect("89");
        verify(collector).collect("91");
    }

    @Test
    void failed_store_does_not_stop_the_others() {
        when(catalog.storeCodes("vero")).thenReturn(List.of("89", "91"));
        when(collector.collect("89")).thenThrow(new IllegalStateException("site is down"));
        dailyCollection.collectAll();

        verify(collector).collect("91");
    }
}
