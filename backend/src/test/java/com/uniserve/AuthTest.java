package com.uniserve;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Needs MySQL running and database/auth.sql imported
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = "server.port=8099")
class AuthTest {

    private static final String URL = "http://127.0.0.1:8099/api";
    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void tc01_correctLoginGivesToken() throws Exception {
        HttpResponse<String> response = login("student@uniserve.demo", "uniserve123");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"token\""));
    }

    @Test
    void tc02_wrongPasswordIsRejected() throws Exception {
        assertEquals(401, login("student@uniserve.demo", "wrong-password").statusCode());
    }

    @Test
    void tc03_emptyFieldsAreRejected() throws Exception {
        assertEquals(400, login("", "").statusCode());
    }

    @Test
    void tc04_auditLogsNeedLogin() throws Exception {
        assertEquals(401, send("GET", "/audit-logs", "none").statusCode());
    }

    @Test
    void tc05_studentCannotSeeAuditLogs() throws Exception {
        String token = tokenFor("student@uniserve.demo");
        assertEquals(403, send("GET", "/audit-logs", token).statusCode());
    }

    @Test
    void tc06_adminCanSeeAuditLogs() throws Exception {
        String token = tokenFor("admin@uniserve.demo");
        HttpResponse<String> response = send("GET", "/audit-logs", token);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("LOGIN"));
    }

    @Test
    void tc07_tokenStopsWorkingAfterLogout() throws Exception {
        String token = tokenFor("admin@uniserve.demo");
        assertEquals(200, send("POST", "/auth/logout", token).statusCode());
        assertEquals(401, send("GET", "/audit-logs", token).statusCode());
    }

    private HttpResponse<String> login(String email, String password) throws Exception {
        String json = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String tokenFor(String email) throws Exception {
        Matcher matcher = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(login(email, "uniserve123").body());
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    private HttpResponse<String> send(String method, String path, String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL + path))
                .header("Authorization", "Bearer " + token)
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
