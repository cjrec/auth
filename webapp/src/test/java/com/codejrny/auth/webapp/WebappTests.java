package com.codejrny.auth.webapp;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A small local server stands in for both Auth0 and myapp, so the tests need no internet and no real secret.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebappTests {

    private static final List<String> AUTHORIZATION_HEADERS = new CopyOnWriteArrayList<>();
    private static final HttpServer SERVER = startServer();
    private static final String SERVER_URL = "http://localhost:" + SERVER.getAddress().getPort();

    private static volatile int ageStatus;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClientRegistrationRepository registrations;

    @DynamicPropertySource
    static void serverProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.client.provider.auth0.issuer-uri", () -> SERVER_URL + "/");
        registry.add("spring.http.serviceclient.myapp.base-url", () -> SERVER_URL);
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @BeforeEach
    void resetServer() {
        AUTHORIZATION_HEADERS.clear();
        ageStatus = 200;
    }

    @Test
    void homePageIsPublic() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/oauth2/authorization/auth0")));
    }

    @Test
    void agePageNeedsLogin() throws Exception {
        mvc.perform(get("/age")).andExpect(status().is3xxRedirection());
    }

    @Test
    void loginGoesToAuth0AndAsksForTheMyappAudience() throws Exception {
        mvc.perform(get("/oauth2/authorization/auth0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", allOf(
                        startsWith(SERVER_URL + "/authorize"),
                        containsString("response_type=code"),
                        containsString("audience=https://myapp-api"))));
    }

    @Test
    void agePageShowsTheNicknameAndNotTheEmail() throws Exception {
        mvc.perform(get("/age").with(sam()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sam")))
                .andExpect(content().string(not(containsString("sam@example.com"))));
    }

    // "access-token" is the token that oidcLogin() gives the test user
    @Test
    void callsMyappWithTheUsersAccessToken() throws Exception {
        mvc.perform(post("/age").param("dob", "2000-01-01").with(sam()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<span>26</span> years old")));

        assertThat(AUTHORIZATION_HEADERS).containsExactly("Bearer access-token");
    }

    @Test
    void missingPermissionShowsAMessage() throws Exception {
        ageStatus = 403;

        mvc.perform(post("/age").param("dob", "2000-01-01").with(sam()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("You do not have permission to read the age (403 Forbidden).")));
    }

    @Test
    void mistypedDateShowsAMessage() throws Exception {
        mvc.perform(post("/age").param("dob", "2000-13-01").with(sam()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Not a valid date: 2000-13-01")));
    }

    @Test
    void logoutAlsoLogsOutOfAuth0() throws Exception {
        mvc.perform(post("/logout").with(sam()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", allOf(
                        startsWith(SERVER_URL + "/oidc/logout"),
                        containsString("post_logout_redirect_uri=http://localhost"))));
    }

    private RequestPostProcessor sam() {
        return oidcLogin()
                .clientRegistration(registrations.findByRegistrationId("auth0"))
                .idToken(token -> token.subject("sam").claim("name", "sam@example.com").claim("nickname", "Sam"));
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            String url = "http://localhost:" + server.getAddress().getPort();
            respond(server, "/.well-known/openid-configuration", """
                    {
                      "issuer": "%1$s/",
                      "authorization_endpoint": "%1$s/authorize",
                      "token_endpoint": "%1$s/oauth/token",
                      "jwks_uri": "%1$s/jwks",
                      "end_session_endpoint": "%1$s/oidc/logout",
                      "subject_types_supported": ["public"]
                    }""".formatted(url));
            respond(server, "/api/v1/age", "{\"name\":\"Sam\",\"age\":26}");
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void respond(HttpServer server, String path, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            if (path.startsWith("/api")) {
                AUTHORIZATION_HEADERS.add(exchange.getRequestHeaders().getFirst("Authorization"));
            }
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(path.startsWith("/api") ? ageStatus : 200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
