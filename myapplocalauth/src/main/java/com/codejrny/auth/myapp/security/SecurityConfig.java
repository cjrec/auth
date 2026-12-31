package com.codejrny.auth.myapp.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
     * Once this bean exists, Spring stops using its default rules
     * HttpSecurity http - A builder Spring hands you
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers("/api/v1/age").hasAuthority("read:age")
                        .anyRequest().authenticated()
                )
                // uses the CORS setting in WebConfig, before the token is checked
                .cors(Customizer.withDefaults())
                // adds a BearerTokenAuthenticationFilter: reads the JWT from the Authorization header and checks
                // its signature, issuer, expiry and audience, using the settings in application.yaml
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                // every request carries its own token, so no session is needed
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // the browser never sends the token by itself, so CSRF does not apply
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
