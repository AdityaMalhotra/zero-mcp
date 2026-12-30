package com.aditya.zeromcp.openapi;

import java.util.List;
import java.util.Map;

/** One endpoint of a wrapped API, independent of the parsing library and of MCP. */
public record ApiOperation(String operationId, String path, String description, List<Parameter> parameters) {

    public ApiOperation {
        parameters = List.copyOf(parameters);
    }

    /**
     * A path, query or header parameter.
     *
     * @param schema JSON schema of this parameter's value
     */
    public record Parameter(String name, Location in, boolean required, Map<String, Object> schema) {

        public enum Location {
            PATH, QUERY, HEADER
        }
    }
}
