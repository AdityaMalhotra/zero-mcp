package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.auth.Authenticator;
import com.aditya.zeromcp.config.ZeroMcpProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Downloads a spec over http or https. */
@Component
class HttpSpecSource implements SpecSource {

    private final HttpClient httpClient;

    HttpSpecSource(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public boolean supports(String location) {
        return SpecSource.isHttpUrl(location);
    }

    @Override
    public String read(ZeroMcpProperties.App app) {
        URI spec = URI.create(app.openApiSpec());
        HttpRequest.Builder request = HttpRequest.newBuilder(spec).timeout(Duration.ofSeconds(30));
        // The key belongs to the wrapped API, so it is never sent to a spec hosted elsewhere.
        if (sameOrigin(spec, URI.create(app.baseUrl()))) {
            Authenticator.from(app.auth()).apply(request);
        }
        try {
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Spec request to " + spec + " returned HTTP " + response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException("Could not download spec from " + spec + ": " + e, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while downloading spec from " + spec, e);
        }
    }

    /** Same scheme, host and port. */
    private static boolean sameOrigin(URI a, URI b) {
        return a.getScheme().equalsIgnoreCase(b.getScheme())
                && a.getHost() != null && a.getHost().equalsIgnoreCase(b.getHost())
                && a.getPort() == b.getPort();
    }
}
