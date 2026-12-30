package com.aditya.zeromcp.openapi;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenApiParserTests {

    private final OpenApiParser parser = new OpenApiParser(new ParameterReader(new SchemaConverter()));

    @Test
    void keepsOnlyGetEndpoints() {
        List<ApiOperation> operations = parser.parse("""
                {"openapi":"3.0.1","info":{"title":"t","version":"1"},
                 "paths":{
                  "/employees":{
                   "get":{"operationId":"listEmployees","summary":"List employees","description":"All of them."},
                   "post":{"operationId":"addEmployee"}},
                  "/employees/{id}":{"delete":{"operationId":"deleteEmployee"}}}}
                """);

        assertThat(operations).containsExactly(
                new ApiOperation("listEmployees", "/employees", "List employees\n\nAll of them.", List.of()));
    }

    @Test
    void readsSwagger2AndFillsInAMissingDescription() {
        List<ApiOperation> operations = parser.parse("""
                swagger: "2.0"
                info: {title: t, version: "1"}
                paths:
                  /ping:
                    get:
                      responses: {200: {description: ok}}
                """);

        assertThat(operations).containsExactly(new ApiOperation(null, "/ping", "GET /ping", List.of()));
    }

    @Test
    void rejectsSomethingThatIsNotASpec() {
        assertThatThrownBy(() -> parser.parse("<html>Login required</html>"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Not a usable OpenAPI document");
    }
}
