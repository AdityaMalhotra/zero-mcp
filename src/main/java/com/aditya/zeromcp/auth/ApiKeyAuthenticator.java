package com.aditya.zeromcp.auth;

import java.net.http.HttpRequest;

/** Sends the API key in a configured header. */
class ApiKeyAuthenticator implements Authenticator {

    private final String header;
    private final String key;

    ApiKeyAuthenticator(String header, String key) {
        this.header = header;
        this.key = key;
    }

    @Override
    public void apply(HttpRequest.Builder request) {
        // setHeader replaces any value already there, so a tool argument cannot override the key.
        request.setHeader(header, key);
    }
}
