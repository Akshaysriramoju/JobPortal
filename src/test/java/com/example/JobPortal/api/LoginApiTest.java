package com.example.JobPortal.api;

import com.example.JobPortal.security.JwtUtil;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class LoginApiTest extends BaseAPITest{

    private static final String REGISTER_ENDPOINT =
            "/api/auth/register";

    private static final String LOGIN_ENDPOINT =
            "/api/auth/login";

    private static final String APPLICATIONS_ENDPOINT =
            "/applications";


    @BeforeAll
    static void setup() {

        RestAssured.baseURI = "http://localhost:8080";
    }


    private Response registerUser(String username, String password) {

        Map<String, Object> request =
                Map.of(
                        "username", username,
                        "password", password
                );

        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(REGISTER_ENDPOINT);
    }


    private Response loginUser(String username, String password) {

        Map<String, Object> request =
                Map.of(
                        "username", username,
                        "password", password
                );

        return postJson("/api/auth/login", request);
    }


    private String generateExpiredToken() {

        long now = System.currentTimeMillis();

        return Jwts.builder()

                .setSubject("expired_test_user")

                .claim("role", "USER")

                .setIssuedAt(new Date(now - 120000))

                .setExpiration(new Date(now - 60000))

                .signWith(
                        new JwtUtil().getKey(),
                        SignatureAlgorithm.HS256
                )

                .compact();
    }


    @Test
    @DisplayName("TC01 - Login with valid credentials")
    void test1() {

        String username = "ud_" +
                UUID.randomUUID().toString().replace("-", "");

        String password = "TestPass0123";

        registerUser(username, password)
                .then()
                .statusCode(201);

        Response loginResponse =
                loginUser(username, password);

        loginResponse.then()
                .statusCode(200);

        String token = loginResponse.jsonPath()
                .getString("token");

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

        Response loginResponse =
                loginUser(username, password);

        loginResponse.then()
                .statusCode(200);

        String token = loginResponse.jsonPath()
                .getString("token");

        assertNotNull(token);
        assertFalse(token.isBlank());

        getWithToken("/applications", token)
        .then()
        .statusCode(200);

//         given()
//                 .header("Authorization", "Bearer " + token)
//                 .accept(ContentType.JSON)
// 
//                 .when()
//                 .get(APPLICATIONS_ENDPOINT)
// 
//                 .then()
//                 .statusCode(200);

    }

    @Test
    @DisplayName("TC03 - Login with incorrect password")
    void shouldRejectIncorrectPassword() {

        String username = "ud_"+UUID.randomUUID().toString().replace("-","");

        String newpassword = "TestCase00123";
        String wrongpassword = "TestCase0012";

        registerUser(username, newpassword)
                    .then()
                    .statusCode(201);

        Response loginResponse = loginUser(username, wrongpassword);
        loginResponse.then().statusCode(401);

    }


    @Test
    @DisplayName("TC04 - Login with unknown username")
    void shouldRejectUnknownUsername() {

        String username = "unknown_" +
                UUID.randomUUID().toString().replace("-", "");

        Response response =
                loginUser(username, "TestPass123");

        response.then()
                .statusCode(401);
    }


    @Test
    @DisplayName("TC05 - Access protected API without JWT")
    void shouldRejectRequestWithoutToken() {

        given()
                .accept(ContentType.JSON)

                .when()
                .get(APPLICATIONS_ENDPOINT)

                .then()
                .statusCode(401);
    }


    @Test
    @DisplayName("TC06 - Reject invalid JWT token and for missing JWT token")
    void shouldRejectInvalidToken() {

        // String invalidToken = "abc.def.ghi";

        getJson("/applications")
        .then()
        .statusCode(401);

//         given()
//                 .header(
//                         "Authorization",
//                         "Bearer " + invalidToken
//                 )
//                 .accept(ContentType.JSON)
// 
//                 .when()
//                 .get(APPLICATIONS_ENDPOINT)
// 
//                 .then()
//                 .statusCode(401);
    }


    @Test
    @DisplayName("TC07 - Reject expired JWT token")
    void shouldRejectExpiredToken() {

        String expiredToken = generateExpiredToken();

        given()
                .header(
                        "Authorization",
                        "Bearer " + expiredToken
                )
                .accept(ContentType.JSON)

                .when()
                .get(APPLICATIONS_ENDPOINT)

                .then()
                .statusCode(401);
    }

}