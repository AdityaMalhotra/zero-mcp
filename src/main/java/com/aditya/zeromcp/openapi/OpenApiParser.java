package com.aditya.zeromcp.openapi;

import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Turns the text of an OpenAPI (or Swagger 2) document into our own model. */
@Component
public class OpenApiParser {

    private final ParameterReader parameters;

    OpenApiParser(ParameterReader parameters) {
        this.parameters = parameters;
    }

    public List<ApiOperation> parse(String spec) {
        SwaggerParseResult result = new OpenAPIParser().readContents(spec, null, null);
        OpenAPI openApi = result.getOpenAPI();
        if (openApi == null || openApi.getPaths() == null) {
            throw new IllegalStateException("Not a usable OpenAPI document: " + result.getMessages());
        }
        // Version 1 is read-only, so only GET operations are kept.
        return openApi.getPaths().entrySet().stream()
                .filter(entry -> entry.getValue().getGet() != null)
                .map(entry -> toOperation(openApi, entry.getKey(), entry.getValue()))
                .toList();
    }

    private ApiOperation toOperation(OpenAPI openApi, String path, PathItem item) {
        Operation get = item.getGet();
        return new ApiOperation(get.getOperationId(), path, describe(path, get), parameters.read(openApi, item));
    }

    /** The model picks tools by this text, so keep both summary and description. */
    private String describe(String path, Operation get) {
        String text = Stream.of(get.getSummary(), get.getDescription())
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .distinct()
                .collect(Collectors.joining("\n\n"));
        return text.isEmpty() ? "GET " + path : text;
    }
}
