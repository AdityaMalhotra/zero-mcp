package com.aditya.zeromcp.config;

/** How to authenticate against a wrapped application. */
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
