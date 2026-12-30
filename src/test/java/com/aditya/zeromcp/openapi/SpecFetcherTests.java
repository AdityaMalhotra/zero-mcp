package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties.App;
import org.junit.jupiter.api.Test;

import java.net.http.HttpClient;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SpecFetcherTests {

    private final SpecSource http = new HttpSpecSource(HttpClient.newHttpClient());
    private final SpecSource file = new FileSpecSource();

    @Test
    void exactlyOneSourceHandlesEachLocation() {
        for (String location : List.of("http://host/spec", "https://host/spec", "specs/hr.json", "C:\\specs\\hr.json")) {
            assertThat(List.of(http, file)).filteredOn(source -> source.supports(location)).hasSize(1);
        }
    }

    @Test
    void readsFromTheSourceThatSupportsTheLocation() {
        SpecFetcher fetcher = new SpecFetcher(List.of(source(false, "wrong"), source(true, "right")));

        assertThat(fetcher.fetch(new App("hr", "http://localhost", "anything", null))).isEqualTo("right");
    }

    private static SpecSource source(boolean supports, String text) {
        return new SpecSource() {
            @Override
            public boolean supports(String location) {
                return supports;
            }

            @Override
            public String read(App app) {
                return text;
            }
        };
    }
}
