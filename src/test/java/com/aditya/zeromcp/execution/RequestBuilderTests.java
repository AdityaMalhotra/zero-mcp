package com.aditya.zeromcp.execution;

import com.aditya.zeromcp.config.Auth;
import com.aditya.zeromcp.openapi.ApiOperation;
import com.aditya.zeromcp.openapi.ApiOperation.Parameter;
import com.aditya.zeromcp.openapi.ApiOperation.Parameter.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.http.HttpRequest;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestBuilderTests {

    private static final String BASE = "https://hr.example.com/api";
    private static final Auth AUTH = new Auth(Auth.AuthType.API_KEY, "X-API-Key", "secret");

    private final RequestBuilder builder = new RequestBuilder();

    private static Parameter param(String name, Location in, boolean required) {
        return new Parameter(name, in, required, Map.of("type", "string"));
    }

    private static ApiOperation operation(String path, Parameter... parameters) {
        return new ApiOperation("op", path, "test", List.of(parameters));
    }

    private HttpRequest build(ApiOperation operation, Map<String, Object> arguments) {
        return builder.build(BASE, AUTH, operation, arguments);
    }

    @Test
    void buildsAGetUnderTheBasePath() {
        HttpRequest request = build(operation("/employees"), Map.of());

        assertThat(request.method()).isEqualTo("GET");
        assertThat(request.uri()).hasToString("https://hr.example.com/api/employees");
        assertThat(request.timeout()).isPresent();
    }

    @Test
    void doesNotDoubleTheSlash() {
        HttpRequest request = builder.build(BASE + "/", AUTH, operation("/employees"), Map.of());

        assertThat(request.uri()).hasToString("https://hr.example.com/api/employees");
    }

    @Test
    void fillsPathParameters() {
        ApiOperation operation = operation("/teams/{team}/members/{id}",
                param("team", Location.PATH, true), param("id", Location.PATH, true));

        HttpRequest request = build(operation, Map.of("team", "core", "id", 42));

        assertThat(request.uri()).hasToString("https://hr.example.com/api/teams/core/members/42");
    }

    @Test
    void encodesPathValuesAsOneSegment() {
        ApiOperation operation = operation("/employees/{id}", param("id", Location.PATH, true));

        HttpRequest request = build(operation, Map.of("id", "a b/../c?d=1"));

        assertThat(request.uri()).hasToString("https://hr.example.com/api/employees/a%20b%2F..%2Fc%3Fd%3D1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", ".", ".."})
    void rejectsPathValuesThatChangeThePath(String value) {
        ApiOperation operation = operation("/employees/{id}", param("id", Location.PATH, true));

        assertThatThrownBy(() -> build(operation, Map.of("id", value)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("id");
    }

    @Test
    void addsEncodedQueryParametersInDeclaredOrder() {
        ApiOperation operation = operation("/employees",
                param("name", Location.QUERY, false), param("limit", Location.QUERY, false));

        HttpRequest request = build(operation, Map.of("limit", 5, "name", "a&b=c d"));

        assertThat(request.uri().getRawQuery()).isEqualTo("name=a%26b%3Dc+d&limit=5");
    }

    @Test
    void repeatsTheKeyForArrays() {
        ApiOperation operation = operation("/employees", param("tag", Location.QUERY, false));

        HttpRequest request = build(operation, Map.of("tag", List.of("a", "b")));

        assertThat(request.uri().getRawQuery()).isEqualTo("tag=a&tag=b");
    }

    @Test
    void leavesOutMissingOptionalAndUndeclaredArguments() {
        ApiOperation operation = operation("/employees", param("name", Location.QUERY, false));

        HttpRequest request = build(operation, Map.of("unknown", "x"));

        assertThat(request.uri()).hasToString("https://hr.example.com/api/employees");
    }

    @Test
    void rejectsAMissingRequiredArgument() {
        ApiOperation operation = operation("/employees", param("department", Location.QUERY, true));

        assertThatThrownBy(() -> build(operation, Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("department");
    }

    @Test
    void sendsHeaderParameters() {
        ApiOperation operation = operation("/employees", param("X-Tenant", Location.HEADER, false));

        HttpRequest request = build(operation, Map.of("X-Tenant", "acme"));

        assertThat(request.headers().firstValue("X-Tenant")).contains("acme");
    }

    @Test
    void neverLetsAnArgumentReplaceTheKey() {
        ApiOperation operation = operation("/employees", param("x-api-key", Location.HEADER, false));

        HttpRequest request = build(operation, Map.of("x-api-key", "from-model"));

        assertThat(request.headers().allValues("X-API-Key")).containsExactly("secret");
    }

    @Test
    void worksWithoutAuth() {
        HttpRequest request = builder.build(BASE, null, operation("/employees"), Map.of());

        assertThat(request.headers().map()).isEmpty();
    }
}
