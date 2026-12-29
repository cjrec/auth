package com.codejrny.auth.myapp.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sends real signed tokens through the security filter chain. A small local server stands in for
 * Auth0 and publishes the public key, so the tests need no internet and no Auth0 account.
 */
@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationTests {

    private static final String AUDIENCE = "https://test-api";
    private static final RSAKey KEY = newKey();
    private static final HttpServer SERVER = startServer();
    private static final String ISSUER = "http://localhost:" + SERVER.getAddress().getPort() + "/";

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> ISSUER);
        registry.add("spring.security.oauth2.resourceserver.jwt.audiences", () -> AUDIENCE);
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @Test
    void validTokenIsAccepted() throws Exception {
        callAge(token(KEY, ISSUER, AUDIENCE, 300))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sam"));
    }

    @Test
    void tokenWithoutPermissionIsForbidden() throws Exception {
        callAge(token(KEY, ISSUER, AUDIENCE, 300, List.of())).andExpect(status().isForbidden());
    }

    @Test
    void tokenWithAnotherPermissionIsForbidden() throws Exception {
        callAge(token(KEY, ISSUER, AUDIENCE, 300, List.of("write:age"))).andExpect(status().isForbidden());
    }

    @Test
    void missingTokenIsRejected() throws Exception {
        mvc.perform(ageRequest()).andExpect(status().isUnauthorized());
    }

    @Test
    void basicLoginNoLongerWorks() throws Exception {
        mvc.perform(ageRequest().headers(h -> h.setBasicAuth("admin", "admin"))).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        // Spring allows 60 seconds of clock difference, so go well past that
        callAge(token(KEY, ISSUER, AUDIENCE, -300)).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenForAnotherApiIsRejected() throws Exception {
        callAge(token(KEY, ISSUER, "https://another-api", 300)).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() throws Exception {
        callAge(token(KEY, "https://another-issuer/", AUDIENCE, 300)).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        callAge(token(newKey(), ISSUER, AUDIENCE, 300)).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidBodyWithValidTokenIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/age").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}")
                        .header("Authorization", "Bearer " + token(KEY, ISSUER, AUDIENCE, 300)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void apiDocsStayPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    private ResultActions callAge(String token) throws Exception {
        return mvc.perform(ageRequest().header("Authorization", "Bearer " + token));
    }

    private static MockHttpServletRequestBuilder ageRequest() {
        return post("/api/v1/age").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Sam\",\"dob\":\"2000-01-01\"}");
    }

    private static String token(RSAKey key, String issuer, String audience, long secondsToLive) throws JOSEException {
        return token(key, issuer, audience, secondsToLive, List.of("read:age"));
    }

    private static String token(RSAKey key, String issuer, String audience, long secondsToLive,
                                List<String> permissions) throws JOSEException {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("test-client")
                .issuer(issuer)
                .audience(audience)
                .claim("permissions", permissions)
                .issueTime(Date.from(Instant.now().minusSeconds(600)))
                .expirationTime(Date.from(Instant.now().plusSeconds(secondsToLive)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build(), claims);
        jwt.sign(new RSASSASigner(key));
        return jwt.serialize();
    }

    private static RSAKey newKey() {
        try {
            return new RSAKeyGenerator(2048).keyID("test-key").generate();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            String issuer = "http://localhost:" + server.getAddress().getPort() + "/";
            respond(server, "/.well-known/openid-configuration",
                    "{\"issuer\":\"" + issuer + "\",\"jwks_uri\":\"" + issuer + "jwks\",\"subject_types_supported\":[\"public\"]}");
            respond(server, "/jwks", new JWKSet(KEY.toPublicJWK()).toString());
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void respond(HttpServer server, String path, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
