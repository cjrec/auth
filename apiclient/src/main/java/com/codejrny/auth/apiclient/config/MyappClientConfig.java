package com.codejrny.auth.apiclient.config;

import com.codejrny.auth.apiclient.age.AgeApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.support.OAuth2RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(group = "myapp", types = AgeApi.class)
public class MyappClientConfig {

    /**
     * Gets a token from Auth0 with the client credentials flow, and reuses it until it is about to expire.
     */
    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository registrations,
            OAuth2AuthorizedClientService authorizedClients,
            @Value("${auth0.audience}") String audience) {

        // Auth0 needs the audience to know which API the token is for; Spring does not send it by default
        var tokenClient = new RestClientClientCredentialsTokenResponseClient();
        tokenClient.setParametersCustomizer(parameters -> parameters.set("audience", audience));

        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, authorizedClients);
        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials(credentials -> credentials.accessTokenResponseClient(tokenClient))
                .build());
        return manager;
    }

    /**
     * Adds "Authorization: Bearer (token)" to every call to myapp.
     */
    @Bean
    public OAuth2RestClientHttpServiceGroupConfigurer oauth2Configurer(OAuth2AuthorizedClientManager manager) {
        return OAuth2RestClientHttpServiceGroupConfigurer.from(manager);
    }
}
