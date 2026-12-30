package com.aditya.zeromcp.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/** Reads the parameters of a path's GET operation. */
@Component
class ParameterReader {

    private static final String REF_PREFIX = "#/components/parameters/";

    private final SchemaConverter schemas;

    ParameterReader(SchemaConverter schemas) {
        this.schemas = schemas;
    }

    List<ApiOperation.Parameter> read(OpenAPI openApi, PathItem path) {
        // Later entries win, so an operation's parameter overrides the path's one.
        Map<String, Parameter> merged = new LinkedHashMap<>();
        Stream.of(path.getParameters(), path.getGet().getParameters())
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .map(parameter -> dereference(openApi, parameter))
                .filter(Objects::nonNull)
                .forEach(parameter -> merged.put(parameter.getIn() + ":" + parameter.getName(), parameter));

        return merged.values().stream()
                .map(parameter -> toModel(openApi, parameter))
                .filter(Objects::nonNull)
                .toList();
    }

    private Parameter dereference(OpenAPI openApi, Parameter parameter) {
        String ref = parameter.get$ref();
        if (ref == null) {
            return parameter;
        }
        if (!ref.startsWith(REF_PREFIX) || openApi.getComponents() == null
                || openApi.getComponents().getParameters() == null) {
            return null;
        }
        return openApi.getComponents().getParameters().get(ref.substring(REF_PREFIX.length()));
    }

    /** Returns null for locations we do not support, such as cookies. */
    private ApiOperation.Parameter toModel(OpenAPI openApi, Parameter parameter) {
        ApiOperation.Parameter.Location in = switch (String.valueOf(parameter.getIn())) {
            case "path" -> ApiOperation.Parameter.Location.PATH;
            case "query" -> ApiOperation.Parameter.Location.QUERY;
            case "header" -> ApiOperation.Parameter.Location.HEADER;
            default -> null;
        };
        if (in == null) {
            return null;
        }
        Map<String, Object> schema = parameter.getSchema() == null
                ? new LinkedHashMap<>(Map.of("type", "string"))
                : schemas.convert(openApi, parameter.getSchema());
        if (parameter.getDescription() != null) {
            schema.put("description", parameter.getDescription());
        }
        // A URL cannot be built without its path parameters.
        boolean required = in == ApiOperation.Parameter.Location.PATH
                || Boolean.TRUE.equals(parameter.getRequired());
        return new ApiOperation.Parameter(parameter.getName(), in, required, schema);
    }
}
