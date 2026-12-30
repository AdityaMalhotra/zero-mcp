package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads a spec from a local file. Handles every location that is not an http(s) URL. */
@Component
class FileSpecSource implements SpecSource {

    @Override
    public boolean supports(String location) {
        return !SpecSource.isHttpUrl(location);
    }

    @Override
    public String read(ZeroMcpProperties.App app) {
        String location = app.openApiSpec();
        try {
            return Files.readString(Path.of(location));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read spec file " + location + ": " + e, e);
        }
    }
}
