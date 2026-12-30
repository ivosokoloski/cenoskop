package com.cenoskop.modules.scraping;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Downloads pages from the internet, slowly, so that we do not overload the site of a chain. */
@Component
class HttpPageFetcher implements PageFetcher {

    private static final Duration PAUSE = Duration.ofMillis(500);

    private final RestClient restClient;

    HttpPageFetcher(RestClient scrapingRestClient) {
        this.restClient = scrapingRestClient;
    }

    @Override
    public String fetch(String url) {
        pause();
        // A 4xx or 5xx answer throws an exception, so an error page is never read as a price list.
        byte[] body = restClient.get().uri(url).retrieve().body(byte[].class);
        if (body == null) {
            throw new IllegalStateException("Empty answer from " + url);
        }
        // Vero does not say which encoding it uses. Spring would guess wrong and break the Cyrillic letters.
        return new String(body, StandardCharsets.UTF_8);
    }

    private static void pause() {
        try {
            Thread.sleep(PAUSE);
        } catch (InterruptedException e) {
            // The application is shutting down: keep the signal and stop.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while downloading", e);
        }
    }
}
