package com.cenoskop.core.time;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ClockConfig {

    /** The server runs in UTC, but "today" on a price list means today in Macedonia. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Europe/Skopje"));
    }
}
