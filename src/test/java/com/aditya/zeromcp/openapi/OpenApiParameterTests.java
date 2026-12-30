package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.openapi.ApiOperation.Parameter;
import com.aditya.zeromcp.openapi.ApiOperation.Parameter.Location;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiParameterTests {

    private final OpenApiParser parser = new OpenApiParser(new ParameterReader(new SchemaConverter()));

    private List<Parameter> parametersOf(String spec) {
        return parser.parse(spec).getFirst().parameters();
    }

    @Test
    void mergesPathAndOperationParametersAndWritesOutReferences() {
        List<Parameter> parameters = parametersOf("""
                openapi: 3.0.1
                info: {title: t, version: "1"}
                paths:
                  /employees/{id}:
                    parameters:
                      - {name: id, in: path, schema: {type: string}}
                      - {name: status, in: query, schema: {type: string}}
                    get:
                      parameters:
                        - {name: status, in: query, required: true, description: Filter,
                           schema: {$ref: '#/components/schemas/Status'}}
                        - $ref: '#/components/parameters/Trace'
                        - {name: session, in: cookie, schema: {type: string}}
                components:
                  parameters:
                    Trace: {name: X-Trace, in: header, schema: {type: string}}
                  schemas:
                    Status: {type: string, enum: [active, left]}
                """);

        assertThat(parameters).containsExactly(
                new Parameter("id", Location.PATH, true, Map.of("type", "string")),
                new Parameter("status", Location.QUERY, true,
                        Map.of("type", "string", "enum", List.of("active", "left"), "description", "Filter")),
                new Parameter("X-Trace", Location.HEADER, false, Map.of("type", "string")));
    }

    @Test
    void stopsAtRecursiveAndExternalReferences() {
        List<Parameter> parameters = parametersOf("""
                openapi: 3.0.1
                info: {title: t, version: "1"}
                paths:
                  /search:
                    get:
                      parameters:
                        - {name: tree, in: query, schema: {$ref: '#/components/schemas/Node'}}
                        - {name: remote, in: query, schema: {$ref: 'http://localhost:1/other.json'}}
                components:
                  schemas:
                    Node:
                      type: object
                      properties:
                        child: {$ref: '#/components/schemas/Node'}
                """);

        assertThat(parameters).extracting(Parameter::schema).containsExactly(
                Map.of("type", "object", "properties", Map.of("child", Map.of())),
                Map.of());
    }

    @Test
    void keepsTheTypeInOpenApi31() {
        List<Parameter> parameters = parametersOf("""
                openapi: 3.1.0
                info: {title: t, version: "1"}
                paths:
                  /items:
                    get:
                      parameters:
                        - {name: limit, in: query, schema: {type: integer}}
                """);

        assertThat(parameters.getFirst().schema()).containsEntry("type", "integer");
    }
}
