package com.aditya.zeromcp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** The wrapped applications, bound from the top-level {@code apps} list. */
@ConfigurationProperties
public record ZeroMcpProperties(List<App> apps) {

    public ZeroMcpProperties {
        apps = apps == null ? List.of() : List.copyOf(apps);
    }

    public record App(String name, String baseUrl, String openApiSpec, Auth auth) {
    }

    public record Auth(AuthType type, String header, String value) {

        public enum AuthType {
            API_KEY
        }

        // Keeps the API key out of the logs.
        @Override
        public String toString() {
            return "Auth[type=" + type + ", header=" + header + ", value=***]";
        }
    }
}
