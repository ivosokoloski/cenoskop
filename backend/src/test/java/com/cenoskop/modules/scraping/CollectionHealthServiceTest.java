package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cenoskop.modules.scraping.domain.CollectionHealth;
import com.cenoskop.modules.scraping.domain.RunStatus;
import com.cenoskop.modules.scraping.domain.RunSummary;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CollectionHealthServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    private final ScrapeRunRepository runs = mock(ScrapeRunRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2027-01-02T10:00:00Z"), ZoneId.of("Europe/Skopje"));
    private final CollectionHealthService service = new CollectionHealthService(runs, clock);

    @Test
    void never_collected_is_missing() {
        when(runs.findLatest("vero")).thenReturn(Optional.empty());

        assertThat(service.check()).isEqualTo(new CollectionReport(CollectionHealth.MISSING, null, 0));
    }

    @Test
    void compares_with_the_previous_products() {
        when(runs.findLatest("vero")).thenReturn(Optional.of(new RunSummary(TODAY, RunStatus.SUCCEEDED, 500)));
        when(runs.findPreviousProducts("vero", TODAY)).thenReturn(1000);

        assertThat(service.check()).isEqualTo(new CollectionReport(CollectionHealth.TOO_FEW_PRODUCTS, TODAY, 500));
    }
}
