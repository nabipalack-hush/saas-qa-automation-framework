package com.qa.utils;

import com.qa.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Reusable REST Assured client wrapping request/response specs.
 * All calls are logged to console and captured in Allure reports automatically.
 */
public class ApiClient {

    private static final Logger log = LogManager.getLogger(ApiClient.class);

    private static final RequestSpecification REQUEST_SPEC = new RequestSpecBuilder()
            .setBaseUri(ConfigManager.getApiBaseUrl())
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .build();

    private static final ResponseSpecification RESPONSE_SPEC_200 = new ResponseSpecBuilder()
            .expectStatusCode(200)
            .expectContentType(ContentType.JSON)
            .build();

    private ApiClient() {}

    public static Response get(String endpoint) {
        log.info("GET {}", endpoint);
        return RestAssured.given(REQUEST_SPEC).get(endpoint);
    }

    public static Response get(String endpoint, Map<String, Object> queryParams) {
        log.info("GET {} params={}", endpoint, queryParams);
        return RestAssured.given(REQUEST_SPEC).queryParams(queryParams).get(endpoint);
    }

    public static Response post(String endpoint, Object body) {
        log.info("POST {}", endpoint);
        return RestAssured.given(REQUEST_SPEC).body(body).post(endpoint);
    }

    public static Response put(String endpoint, Object body) {
        log.info("PUT {}", endpoint);
        return RestAssured.given(REQUEST_SPEC).body(body).put(endpoint);
    }

    public static Response patch(String endpoint, Object body) {
        log.info("PATCH {}", endpoint);
        return RestAssured.given(REQUEST_SPEC).body(body).patch(endpoint);
    }

    public static Response delete(String endpoint) {
        log.info("DELETE {}", endpoint);
        return RestAssured.given(REQUEST_SPEC).delete(endpoint);
    }

    public static Response postWithAuth(String endpoint, Object body, String token) {
        return RestAssured.given(REQUEST_SPEC)
                .header("Authorization", "Bearer " + token)
                .body(body).post(endpoint);
    }
}
