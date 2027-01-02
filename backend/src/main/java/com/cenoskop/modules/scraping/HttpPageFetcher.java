package com.cenoskop.modules.scraping;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/** Downloads pages from the internet, slowly, so that we do not overload the site of a chain. */
@Component
class HttpPageFetcher implements PageFetcher {

    private static final Logger log = LoggerFactory.getLogger(HttpPageFetcher.class);

    private static final Duration PAUSE = Duration.ofMillis(500);

    private static final int MAX_ATTEMPTS = 3;

    private final RestClient restClient;
    private final Duration retryPause;

    /** The pause before a new attempt is a setting only because tests must not wait 10 seconds. */
    HttpPageFetcher(
            RestClient scrapingRestClient, @Value("${cenoskop.collection.retry-pause:10s}") Duration retryPause) {
        this.restClient = scrapingRestClient;
        this.retryPause = retryPause;
    }

    @Override
    public String fetch(String url) {
        pause(PAUSE);
        for (int attempt = 1; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                return download(url);
            } catch (HttpServerErrorException | ResourceAccessException e) {
                log.warn("Attempt {} failed for {}", attempt, url, e);
                pause(retryPause);
            }
        }
        return download(url);
    }

    private String download(String url) {
        // A 4xx or 5xx answer throws an exception, so an error page is never read as a price list.
        byte[] body = restClient.get().uri(url).retrieve().body(byte[].class);
        if (body == null) {
            throw new IllegalStateException("Empty answer from " + url);
        }
        // Vero does not say which encoding it uses. Spring would guess wrong and break
        // the Cyrillic letters.
        return new String(body, StandardCharsets.UTF_8);
    }

    private static void pause(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            // The application is shutting down: keep the signal and stop.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while downloading", e);
        }
    }
}
