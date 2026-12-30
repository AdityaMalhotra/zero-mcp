package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties;

/** One way of getting the text of an OpenAPI document. */
public interface SpecSource {

    boolean supports(String location);

    String read(ZeroMcpProperties.App app);

    static boolean isHttpUrl(String location) {
        return location.startsWith("http://") || location.startsWith("https://");
    }
}
