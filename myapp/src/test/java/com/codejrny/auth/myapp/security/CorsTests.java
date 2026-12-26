package com.codejrny.auth.myapp.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Before the real call, the browser asks myapp (with OPTIONS and no token) if the page may call it.
 * No real keys are needed here, so the address of the keys is a dummy and the tests need no internet.
 */
@SpringBootTest(properties = "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost/no-keys")
@AutoConfigureMockMvc
class CorsTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void spaappIsAllowed() throws Exception {
        askFrom("http://localhost:6003")
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:6003"));
    }

    @Test
    void anotherAddressIsRefused() throws Exception {
        askFrom("http://localhost:6004").andExpect(status().isForbidden());
    }

    @Test
    void refusedTokenStillGetsTheHeader() throws Exception {
        mvc.perform(post("/api/v1/age")
                        .header("Origin", "http://localhost:6003")
                        .header("Authorization", "Bearer wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:6003"));
    }

    private ResultActions askFrom(String origin) throws Exception {
        return mvc.perform(options("/api/v1/age")
                .header("Origin", origin)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "authorization,content-type"));
    }
}
