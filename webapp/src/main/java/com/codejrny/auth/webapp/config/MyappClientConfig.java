package com.codejrny.auth.webapp.config;

import com.codejrny.auth.webapp.age.AgeApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.client.support.OAuth2RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(group = "myapp", types = AgeApi.class)
public class MyappClientConfig {

    /**
     * Adds "Authorization: Bearer (the user's access token)" to every call to myapp.
     */
    @Bean
    public OAuth2RestClientHttpServiceGroupConfigurer oauth2Configurer(OAuth2AuthorizedClientManager manager) {
        return OAuth2RestClientHttpServiceGroupConfigurer.from(manager);
    }
}
