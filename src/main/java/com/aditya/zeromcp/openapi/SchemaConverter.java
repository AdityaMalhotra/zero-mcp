package com.aditya.zeromcp.openapi;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.core.util.Json31;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.SpecVersion;
import io.swagger.v3.oas.models.media.Schema;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns a schema into a plain JSON map with its references written out in place.
 * Only references inside the same document are followed.
 */
@Component
class SchemaConverter {

    private static final String REF_PREFIX = "#/components/schemas/";

    Map<String, Object> convert(OpenAPI openApi, Schema<?> schema) {
        return convert(openApi, schema, new HashSet<>());
    }

    /** @param open names of the schemas currently being expanded, to stop recursive ones */
    private Map<String, Object> convert(OpenAPI openApi, Schema<?> schema, Set<String> open) {
        ObjectMapper mapper = openApi.getSpecVersion() == SpecVersion.V31 ? Json31.mapper() : Json.mapper();
        Map<String, Object> json = mapper.convertValue(schema, new TypeReference<LinkedHashMap<String, Object>>() {
        });
        return expand(openApi, json, open);
    }

    private Map<String, Object> expand(OpenAPI openApi, Map<?, ?> json, Set<String> open) {
        if (json.get("$ref") instanceof String ref) {
            return follow(openApi, ref, open);
        }
        Map<String, Object> copy = new LinkedHashMap<>();
        json.forEach((key, value) -> copy.put(String.valueOf(key), expandValue(openApi, value, open)));
        return copy;
    }

    private Object expandValue(OpenAPI openApi, Object value, Set<String> open) {
        if (value instanceof Map<?, ?> map) {
            return expand(openApi, map, open);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(item -> expandValue(openApi, item, open)).toList();
        }
        return value;
    }

    /** Unknown, external and recursive references become {}, which accepts any value. */
    private Map<String, Object> follow(OpenAPI openApi, String ref, Set<String> open) {
        if (!ref.startsWith(REF_PREFIX) || openApi.getComponents() == null
                || openApi.getComponents().getSchemas() == null) {
            return new LinkedHashMap<>();
        }
        String name = ref.substring(REF_PREFIX.length());
        Schema<?> target = openApi.getComponents().getSchemas().get(name);
        if (target == null || !open.add(name)) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> result = convert(openApi, target, open);
        open.remove(name);
        return result;
    }
}
