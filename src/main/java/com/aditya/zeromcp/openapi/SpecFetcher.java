package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/** Gets the text of an app's OpenAPI document from whichever source handles its location. */
@Component
public class SpecFetcher {

    private final List<SpecSource> sources;

    public SpecFetcher(List<SpecSource> sources) {
        this.sources = sources;
    }

    public String fetch(ZeroMcpProperties.App app) {
        return sources.stream()
                .filter(source -> source.supports(app.openApiSpec()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unsupported spec location: " + app.openApiSpec()))
                .read(app);
    }
}
