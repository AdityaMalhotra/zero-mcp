package com.aditya.zeromcp.auth;

import com.aditya.zeromcp.config.ZeroMcpProperties;

import java.net.http.HttpRequest;

/** Adds an app's credentials to an outgoing request. */
public interface Authenticator {

    void apply(HttpRequest.Builder request);

    /** Picks the implementation for the configured type. {@code auth} is null for open APIs. */
    static Authenticator from(ZeroMcpProperties.Auth auth) {
        if (auth == null) {
            return request -> {
            };
        }
        return switch (auth.type()) {
            case API_KEY -> new ApiKeyAuthenticator(auth.header(), auth.value());
        };
    }
}
