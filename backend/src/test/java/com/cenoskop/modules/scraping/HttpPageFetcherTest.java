package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

/** Uses a small web server on this computer instead of the real site. */
class HttpPageFetcherTest {

    private final HttpPageFetcher fetcher =
            new HttpPageFetcher(new ScrapingConfig().scrapingRestClient(), Duration.ofMillis(1));

    private HttpServer server;
    private int requests = 0;

    @BeforeEach
    void startServer() throws IOException {
        // Port 0 means "any free port".
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void reads_cyrillic_when_the_site_does_not_name_the_encoding() {
        answerWith(200, "МЛЕКО 1Л");

        assertThat(fetcher.fetch(url())).isEqualTo("МЛЕКО 1Л");
    }

    @Test
    void server_error_is_not_read_as_a_page() {
        answerWith(500, "error");

        assertThatThrownBy(() -> fetcher.fetch(url())).isInstanceOf(HttpServerErrorException.class);
    }

    @Test
    void tries_again_after_a_server_error() {
        answerWith(503, "error", 200, "МЛЕКО 1Л");

        assertThat(fetcher.fetch(url())).isEqualTo("МЛЕКО 1Л");
        assertThat(requests).isEqualTo(2);
    }

    @Test
    void waits_before_every_page() {
        answerWith(200, "МЛЕКО 1Л");
        long start = System.nanoTime();

        fetcher.fetch(url());

        assertThat(Duration.ofNanos(System.nanoTime() - start)).isGreaterThanOrEqualTo(Duration.ofMillis(500));
    }

    @Test
    void gives_up_after_three_attempts() {
        answerWith(503, "error");

        assertThatThrownBy(() -> fetcher.fetch(url())).isInstanceOf(HttpServerErrorException.class);
        assertThat(requests).isEqualTo(3);
    }

    @Test
    void does_not_try_again_when_the_page_does_not_exist() {
        answerWith(404, "not found");

        assertThatThrownBy(() -> fetcher.fetch(url())).isInstanceOf(HttpClientErrorException.class);
        assertThat(requests).isEqualTo(1);
    }

    /** Every request gets the same answer. */
    private void answerWith(int status, String text) {
        answerWith(status, text, status, text);
    }

    /** The first request gets the first answer, all later requests get the second one. */
    private void answerWith(int firstStatus, String firstText, int laterStatus, String laterText) {
        server.createContext("/", exchange -> {
            requests++;
            int status = requests == 1 ? firstStatus : laterStatus;
            byte[] body = (requests == 1 ? firstText : laterText).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/html");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }

    private String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }
}
