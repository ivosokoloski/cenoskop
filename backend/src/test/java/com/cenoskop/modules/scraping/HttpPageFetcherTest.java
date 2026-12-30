package com.cenoskop.modules.scraping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpServerErrorException;

/** Uses a small web server on this computer instead of the real site. */
class HttpPageFetcherTest {

    private final HttpPageFetcher fetcher = new HttpPageFetcher(new ScrapingConfig().scrapingRestClient());

    private HttpServer server;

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

    private void answerWith(int status, String text) {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        server.createContext("/", exchange -> {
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
