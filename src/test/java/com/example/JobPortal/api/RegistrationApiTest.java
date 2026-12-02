
package com.example.JobPortal.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationApiTest {

    private static final String REGISTER_ENDPOINT = "/api/auth/register";

    @BeforeAll
    static void setup() {

        // Base URL of our running Spring Boot application
        RestAssured.baseURI = "http://localhost:8080";
    }

    // Generate a unique username for every independent test
    private String generateUsername() {

        return "qa_" + UUID.randomUUID().toString().replace("-", "");
    }

    // Reusable method for sending registration requests
    private Response register(Map<String, Object> requestBody) {

        return given().contentType(ContentType.JSON).accept(ContentType.JSON).body(requestBody)
                .when().post(REGISTER_ENDPOINT);
    }

    @Test
    @DisplayName("TC01 - Register with valid details")
    void shouldRegisterUserSuccessfully() {

        String username = generateUsername();

        Map<String, Object> request = Map.of(
                "username", username,
                "password", "TestPass123");

        Response response = register(request);

        // Verify HTTP status
        response.then().statusCode(201);

        // Verify response data
        assertEquals(
                username,
                response.jsonPath().getString("username"));

        assertEquals(
                "USER",
                response.jsonPath().getString("role"));

        // Verify password is not exposed
        Map<String, Object> responseBody = response.jsonPath().getMap("$");

        assertFalse(
                responseBody.containsKey("password"),
                "API response must not expose password");
    }

    @Test
    @DisplayName("TC02 - Duplicate username")
    void shouldRejectDuplicateUsername() {

        String username = generateUsername();

        Map<String, Object> request = Map.of(
                "username", username,
                "password", "TestPass123");

        // First registration should succeed
        register(request)
                .then()
                .statusCode(201);

        // Second registration should fail
        Response response = register(request);

        response.then()
                .statusCode(409);

        assertEquals(
                "Username already exists",
                response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("TC03 - Empty username")
    void shouldRejectEmptyUsername() {

        Map<String, Object> request = Map.of(
                "username", "",
                "password", "TestPass123");

        register(request)
                .then()
                .statusCode(400)
                .body(
                        "username",
                        org.hamcrest.Matchers.equalTo(
                                "Username is required"));
    }

    @Test
    @DisplayName("TC04 - Empty password")
    void shouldRejectEmptyPassword() {

        Map<String, Object> request = Map.of(
                "username", generateUsername(),
                "password", "");

        register(request)
                .then()
                .statusCode(400)
                .body(
                        "password",
                        org.hamcrest.Matchers.equalTo(
                                "Password is required"));
    }

    @Test
    @DisplayName("TC05 - Both fields missing")
    void shouldRejectMissingFields() {

        register(Map.of())
                .then()
                .statusCode(400)
                .body(
                        "username",
                        org.hamcrest.Matchers.equalTo(
                                "Username is required"))
                .body(
                        "password",
                        org.hamcrest.Matchers.equalTo(
                                "Password is required"));
    }

    @Test
    @DisplayName("TC06 - Password shorter than minimum length")
    void shouldRejectShortPassword() {

        Map<String, Object> request = Map.of(
                "username", generateUsername(),
                "password", "123");

        register(request)
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("TC07 - Username exceeds maximum length")
    void shouldRejectLongUsername() {

        String longUsername = "u".repeat(51);

        Map<String, Object> request = Map.of(
                "username", longUsername,
                "password", "TestPass123");

        register(request)
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("TC08 - Prevent client from assigning ADMIN role")
    void shouldAlwaysAssignUserRole() {

        Map<String, Object> request = new HashMap<>();

        request.put("username", generateUsername());
        request.put("password", "TestPass123");
        request.put("role", "ADMIN");

        Response response = register(request);

        response.then().statusCode(201);

        assertEquals(
                "USER",
                response.jsonPath().getString("role"));
    }
}
