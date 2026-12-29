package com.aditya.zeromcp.auth;

import com.aditya.zeromcp.config.ZeroMcpProperties.Auth;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticatorTests {

    private final HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost"));

    @Test
    void apiKeyReplacesAnyExistingHeader() {
        request.header("X-API-Key", "from-caller");

        Authenticator.from(new Auth(Auth.AuthType.API_KEY, "X-API-Key", "secret")).apply(request);

        assertThat(request.build().headers().allValues("X-API-Key")).containsExactly("secret");
    }

    @Test
    void noAuthAddsNothing() {
        Authenticator.from(null).apply(request);

        assertThat(request.build().headers().map()).isEmpty();
    }
}
