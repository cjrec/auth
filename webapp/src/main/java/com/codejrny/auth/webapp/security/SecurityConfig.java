package com.codejrny.auth.webapp.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   OAuth2AuthorizationRequestResolver loginRequest,
                                                   LogoutSuccessHandler auth0Logout) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(login -> login
                        .authorizationEndpoint(endpoint -> endpoint.authorizationRequestResolver(loginRequest))
                        .defaultSuccessUrl("/age", true) // true: always open this page after login
                )
                .logout(logout -> logout.logoutSuccessHandler(auth0Logout));

        return http.build();
    }

    /**
     * Adds the audience when sending the user to Auth0, so that the access token works with myapp.
     */
    @Bean
    public OAuth2AuthorizationRequestResolver loginRequest(ClientRegistrationRepository registrations,
                                                           @Value("${auth0.audience}") String audience) {
        var resolver = new DefaultOAuth2AuthorizationRequestResolver(registrations);
        resolver.setAuthorizationRequestCustomizer(request ->
                request.additionalParameters(parameters -> parameters.put("audience", audience)));
        return resolver;
    }

    /**
     * Logs the user out of Auth0 too, then returns to the home page.
     */
    @Bean
    public LogoutSuccessHandler auth0Logout(ClientRegistrationRepository registrations) {
        var handler = new OidcClientInitiatedLogoutSuccessHandler(registrations);
        handler.setPostLogoutRedirectUri("{baseUrl}");
        return handler;
    }
}
