package com.aditya.zeromcp.config;

/** One wrapped application: an entry in the {@code apps} list. */
public record App(String name, String baseUrl, String openApiSpec, Auth auth) {
}
