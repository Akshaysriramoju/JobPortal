
package com.example.JobPortal.api;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public abstract class BaseAPITest {

    private static final String BASE_URI = "http://localhost:8080";

    // Common request configuration
    protected io.restassured.specification.RequestSpecification request() {

        return given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    // Reusable POST request
    protected Response postJson(String endpoint, Object requestBody) {

        return request()
                .body(requestBody)
                .when()
                .post(endpoint);
    }

    // Reusable GET request
    protected Response getJson(String endpoint) {

        return request()
                .when()
                .get(endpoint);
    }

    // Reusable authenticated GET request
    protected Response getWithToken(String endpoint, String token) {

        return request()
                .header("Authorization", "Bearer " + token)
                .when()
                .get(endpoint);
    }

    // Reusable authenticated POST request
    protected Response postWithToken(
            String endpoint,
            Object requestBody,
            String token) {

        return request()
                .header("Authorization", "Bearer " + token)
                .body(requestBody)
                .when()
                .post(endpoint);
    }
}
