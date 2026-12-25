package com.codejrny.auth.apiclient.age;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A small local server stands in for both Auth0 and myapp, so the test needs no internet and no real secret.
 */
@SpringBootTest
@ActiveProfiles("test")
class AgeApiTests {

    private static final List<String> TOKEN_REQUESTS = new CopyOnWriteArrayList<>();
    private static final List<String> AGE_REQUESTS = new CopyOnWriteArrayList<>();
    private static final List<String> AUTHORIZATION_HEADERS = new CopyOnWriteArrayList<>();
    private static final HttpServer SERVER = startServer();

    // replaced so the test does not wait for someone to type
    @MockitoBean
    private AgeConsole ageConsole;

    @Autowired
    private AgeApi ageApi;

    @DynamicPropertySource
    static void serverProperties(DynamicPropertyRegistry registry) {
        String url = "http://localhost:" + SERVER.getAddress().getPort();
        registry.add("spring.security.oauth2.client.provider.auth0.token-uri", () -> url + "/oauth/token");
        registry.add("spring.http.serviceclient.myapp.base-url", () -> url);
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @Test
    void getsOneTokenAndSendsItOnEveryCall() {
        AgeRequest request = new AgeRequest("Sam", LocalDate.of(2000, 1, 1));

        assertThat(ageApi.getAge(request)).isEqualTo(new AgeResponse("Sam", 26));
        assertThat(ageApi.getAge(request)).isEqualTo(new AgeResponse("Sam", 26));

        assertThat(TOKEN_REQUESTS).singleElement().asString()
                .contains("grant_type=client_credentials", "audience=https%3A%2F%2Fmyapp-api");
        assertThat(AUTHORIZATION_HEADERS).containsExactly("Bearer test-token", "Bearer test-token");
        assertThat(AGE_REQUESTS).allSatisfy(body -> assertThat(body)
                .contains("\"name\":\"Sam\"", "\"dob\":\"2000-01-01\""));
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            respond(server, "/oauth/token", TOKEN_REQUESTS,
                    "{\"access_token\":\"test-token\",\"token_type\":\"Bearer\",\"expires_in\":3600}");
            respond(server, "/api/v1/age", AGE_REQUESTS, "{\"name\":\"Sam\",\"age\":26}");
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void respond(HttpServer server, String path, List<String> requests, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            requests.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            if (path.startsWith("/api")) {
                AUTHORIZATION_HEADERS.add(exchange.getRequestHeaders().getFirst("Authorization"));
            }
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
