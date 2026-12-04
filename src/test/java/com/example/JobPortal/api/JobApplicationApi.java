
package com.example.JobPortal.api;

import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JobApplicationApiTest extends BaseAPITest {

    // Generate unique username for each test
    private String generateUsername() {

        return "qa_app_" +
                UUID.randomUUID()
                        .toString()
                        .replace("-", "");
    }

    // Register candidate and retrieve database ID
    private Long registerUser(String username) {

        Map<String, Object> request = Map.of(
                "username", username,
                "password", "TestPass123");

        Response response = postJson(
                "/api/auth/register",
                request);

        assertEquals(
                201,
                response.statusCode(),
                "Candidate registration failed: " +
                        response.asString());

        return response.jsonPath().getLong("id");
    }

    // Login and extract JWT
    private String loginAndGetToken(String username) {

        Map<String, Object> request = Map.of(
                "username", username,
                "password", "TestPass123");

        Response response = postJson(
                "/api/auth/login",
                request);

        assertEquals(
                200,
                response.statusCode(),
                "Login failed: " + response.asString());

        String token = response.jsonPath()
                .getString("token");

        assertNotNull(token);
        assertFalse(token.isBlank());

        return token;
    }

    // Create a job and extract its ID
    private Long createJob() {

        String uniqueTitle = "QA Automation Engineer " +
                UUID.randomUUID();

        Map<String, Object> request = Map.of(
                "title", uniqueTitle,
                "description", "Java API Automation Testing",
                "company", "QA Test Company");

        Response response = postJson(
                "/api/jobs",
                request);

        // Your current JobController returns HTTP 200
        assertEquals(
                200,
                response.statusCode(),
                "Job creation failed: " + response.asString());

        Long jobId = response.jsonPath().getLong("id");

        assertTrue(jobId > 0, "Job ID should be generated");

        return jobId;
    }

    @Test
    @DisplayName("QA-201 TC01 - Complete Job Application Workflow")
    void shouldApplyForJobSuccessfully() {

        // STEP 1: Register candidate
        String username = generateUsername();

        Long userId = registerUser(username);

        // STEP 2: Login candidate
        String token = loginAndGetToken(username);

        // STEP 3: Create a job
        Long jobId = createJob();

        // STEP 4: View available jobs
        Response jobsResponse = getJson("/api/jobs");

        assertEquals(200, jobsResponse.statusCode());

        List<Integer> jobIds = jobsResponse.jsonPath().getList("id");

        assertTrue(
                jobIds.contains(jobId.intValue()),
                "Newly created job should appear in job listings");

        // STEP 5: Prepare job application
        Map<String, Object> applicationRequest = Map.of(
                "userId", userId,
                "jobId", jobId);

        // STEP 6: Submit application with JWT
        Response applicationResponse = postWithToken(
                "/applications",
                applicationRequest,
                token);

        assertEquals(
                200,
                applicationResponse.statusCode(),
                "Job application failed: " +
                        applicationResponse.asString());

        // STEP 7: Verify application details
        Long applicationId = applicationResponse.jsonPath().getLong("id");

        assertTrue(applicationId > 0);

        assertEquals(
                userId,
                applicationResponse.jsonPath()
                        .getLong("applicantUser.id"));

        assertEquals(
                jobId,
                applicationResponse.jsonPath()
                        .getLong("job.id"));

        // STEP 8: Verify application was saved
        Response userApplications = getWithToken(
                "/applications/user/" + userId,
                token);

        assertEquals(200, userApplications.statusCode());

        List<?> savedApplications = userApplications.jsonPath().getList("$");

        boolean applicationExists = savedApplications.stream()
                .anyMatch(item -> {
                    Map<?, ?> application = (Map<?, ?>) item;

                    Object id = application.get("id");

                    return id instanceof Number &&
                            ((Number) id).longValue() == applicationId;
                });

        assertTrue(
                applicationExists,
                "Application should exist in user's application records");
    }

    @Test
    @DisplayName("QA-201 TC02 - Reject application without JWT")
    void shouldRejectApplicationWithoutToken() {

        String username = generateUsername();

        Long userId = registerUser(username);

        Long jobId = createJob();

        Map<String, Object> request = Map.of(
                "userId", userId,
                "jobId", jobId);

        // Deliberately send request without Authorization header
        Response response = postJson(
                "/applications",
                request);

        assertEquals(
                401,
                response.statusCode());
    }

    @Test
    @DisplayName("QA-201 TC04 - Prevent applying on behalf of another user")
    void shouldRejectApplicationForAnotherUser() {

        // Create candidate A
        String usernameA = generateUsername();

        registerUser(usernameA);

        String tokenA = loginAndGetToken(usernameA);

        // Create candidate B
        String usernameB = generateUsername();

        Long userIdB = registerUser(usernameB);

        // Create a job
        Long jobId = createJob();

        // Candidate A tries to apply using candidate B's ID
        Map<String, Object> request = Map.of(
                "userId", userIdB,
                "jobId", jobId);

        Response response = postWithToken(
                "/applications",
                request,
                tokenA);

        // Desired behaviour: authenticated but unauthorized
        assertEquals(
                403,
                response.statusCode());
    }

}
