package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties.App;
import com.aditya.zeromcp.config.ZeroMcpProperties.Auth;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpSpecSourceTests {

    private final HttpSpecSource source = new HttpSpecSource(HttpClient.newHttpClient());
    private HttpServer server;
    private String url;
    private String receivedKey;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            receivedKey = exchange.getRequestHeaders().getFirst("X-API-Key");
            byte[] body = "spec".getBytes();
            exchange.sendResponseHeaders(exchange.getRequestURI().getPath().equals("/spec") ? 200 : 404, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        url = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private static App app(String baseUrl, String spec) {
        return new App("hr", baseUrl, spec, new Auth(Auth.AuthType.API_KEY, "X-API-Key", "secret"));
    }

    @Test
    void sendsTheKeyToTheAppsOwnHost() {
        assertThat(source.read(app(url + "/api", url + "/spec"))).isEqualTo("spec");
        assertThat(receivedKey).isEqualTo("secret");
    }

    @Test
    void keepsTheKeyFromOtherHosts() {
        assertThat(source.read(app("https://hr.example.com", url + "/spec"))).isEqualTo("spec");
        assertThat(receivedKey).isNull();
    }

    @Test
    void failsOnAnyOtherStatus() {
        assertThatThrownBy(() -> source.read(app(url, url + "/missing")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HTTP 404");
    }
}
