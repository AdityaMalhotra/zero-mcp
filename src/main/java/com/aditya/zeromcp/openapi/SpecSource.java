package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.App;

/** One way of getting the text of an OpenAPI document. */
public interface SpecSource {

    boolean supports(String location);

    String read(App app);

    static boolean isHttpUrl(String location) {
        return location.startsWith("http://") || location.startsWith("https://");
    }
}
