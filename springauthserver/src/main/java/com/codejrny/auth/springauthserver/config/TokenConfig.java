package com.codejrny.auth.springauthserver.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.List;

@Configuration
public class TokenConfig {

    // Without this bean, the audience of the token is the client ID
    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> audienceCustomizer(@Value("${myapp.audience}") String audience) {
        return context -> context.getClaims().audience(List.of(audience));
    }
}
