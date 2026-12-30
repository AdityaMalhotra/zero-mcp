package com.aditya.zeromcp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** The wrapped applications, bound from the top-level {@code apps} list. */
@ConfigurationProperties
public record ZeroMcpProperties(List<App> apps) {

    public ZeroMcpProperties {
        apps = apps == null ? List.of() : List.copyOf(apps);
    }
}
