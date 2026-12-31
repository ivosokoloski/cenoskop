package com.cenoskop.modules.scraping;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cenoskop.modules.catalog.CatalogFacade;
import com.cenoskop.modules.scraping.domain.RunStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class VeroDailyCollectionTest {

    private final CatalogFacade catalog = mock(CatalogFacade.class);
    private final VeroPriceCollector collector = mock(VeroPriceCollector.class);
    private final ScrapeRunRepository runs = mock(ScrapeRunRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-31T09:30:00Z"), ZoneId.of("Europe/Skopje"));
    private final VeroDailyCollection dailyCollection = new VeroDailyCollection(catalog, collector, runs, clock);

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

    @Test
    void records_the_result_of_the_run() {
        OffsetDateTime now = OffsetDateTime.now(clock);
        when(runs.start("vero", now)).thenReturn(7L);
        when(catalog.storeCodes("vero")).thenReturn(List.of("89", "91", "94"));
        when(collector.collect("89")).thenReturn(100);
        when(collector.collect("91")).thenThrow(new IllegalStateException("site is down"));
        when(collector.collect("94")).thenReturn(50);

        dailyCollection.collectAll();

        verify(runs).finish(7L, RunStatus.PARTIAL, now, 2, 1, 150);
    }
}
