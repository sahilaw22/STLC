package com.contactlist.utils;

import com.contactlist.config.ConfigReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Ensures the configured baseline user exists on the live Heroku Contact List application
 * even after periodic database purges.
 */
public final class UserBootstrapClient {

    private static final Logger LOG = LogManager.getLogger(UserBootstrapClient.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private static volatile boolean userVerified = false;

    private UserBootstrapClient() {
    }

    /**
     * Verifies via {@code POST /users/login} that the configured test user can authenticate,
     * falling back to {@code POST /users} registration if the database was purged.
     */
    public static synchronized void ensureConfiguredUserExists() {
        if (userVerified) {
            return;
        }
        String baseUrl = ConfigReader.getBaseUrl();
        String email = ConfigReader.getTestUserEmail();
        String password = ConfigReader.getTestUserPassword();

        try {
            int loginStatus = postJson(baseUrl + "/users/login", Map.of(
                    "email", email,
                    "password", password
            ));
            if (loginStatus == 200) {
                LOG.info("Configured test user verified via /users/login: {}", email);
                userVerified = true;
                return;
            }

            LOG.info("Login check returned {} for {}; registering configured test user", loginStatus, email);
            int createStatus = postJson(baseUrl + "/users", Map.of(
                    "firstName", ConfigReader.getTestUserFirstName(),
                    "lastName", ConfigReader.getTestUserLastName(),
                    "email", email,
                    "password", password
            ));
            if (createStatus == 201) {
                LOG.info("Registered configured test user: {}", email);
                userVerified = true;
                return;
            }
            throw new FrameworkException("Unable to bootstrap configured test user (login="
                    + loginStatus + ", signup=" + createStatus + ")");
        } catch (FrameworkException e) {
            throw e;
        } catch (Exception e) {
            throw new FrameworkException("Failed bootstrapping configured test user: " + email, e);
        }
    }

    /**
     * Registers a fresh unique user via {@code POST /users} for isolated session tests such as logout.
     *
     * @param email    unique email address
     * @param password account password
     */
    public static void registerIsolatedUser(String email, String password) {
        try {
            int createStatus = postJson(ConfigReader.getBaseUrl() + "/users", Map.of(
                    "firstName", ConfigReader.getTestUserFirstName(),
                    "lastName", ConfigReader.getTestUserLastName(),
                    "email", email,
                    "password", password
            ));
            if (createStatus != 201) {
                throw new FrameworkException("Unable to register isolated user " + email + " (status=" + createStatus + ")");
            }
            LOG.info("Provisioned isolated session user: {}", email);
        } catch (FrameworkException e) {
            throw e;
        } catch (Exception e) {
            throw new FrameworkException("Failed registering isolated user: " + email, e);
        }
    }

    private static int postJson(String url, Map<String, String> payload) throws Exception {
        String body = OBJECT_MAPPER.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }
}
