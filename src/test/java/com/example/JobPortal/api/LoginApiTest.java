package com.example.JobPortal.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class LoginApiTest {

    private static final String REGISTER_ENDPOINT = "/api/auth/register";

    private static final String LOGIN_ENDPOINT = "/api/auth/login";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    private Response registerUser(String username, String password) {
        Map<String, Object> request = Map.of("username", username, "password", password);

        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(REGISTER_ENDPOINT);
    }

    private Response loginUser(String username, String password) {
        Map<String, Object> request = Map.of("username", username, "password", password);

        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(LOGIN_ENDPOINT);
    }

    @Test
    @DisplayName("TC01-login with valid creds")
    void test1() {
        String username = "ud_" + UUID.randomUUID().toString().replace("-", "");

        String password = "TestPass0123";

        registerUser(username, password)
                .then()
                .statusCode(201);

        Response loginResponse = loginUser(username, password);

        loginResponse.then().statusCode(200);

        String token = loginResponse.jsonPath().getString("token");

        assertNotNull(token);

        assertFalse(token.isBlank());

        assertEquals(3, token.split("\\.").length);

    }

    @Test
    @DisplayName("TC02 - Access protected API using JWT")
    void shouldAccessProtectedEndpointWithValidToken() {

        String username = "qa_auth_" +
                UUID.randomUUID().toString().replace("-", "");

        String password = "TestPass123";

        registerUser(username, password)
                .then()
                .statusCode(201);

        Response loginResponse = loginUser(username, password);

        loginResponse.then().statusCode(200);

        String token = loginResponse.jsonPath()
                .getString("token");

        given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)

                .when()
                .get("/applications")

                .then()
                .statusCode(200);
    }
}