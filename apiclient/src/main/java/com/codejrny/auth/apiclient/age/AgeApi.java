package com.codejrny.auth.apiclient.age;

import org.springframework.security.oauth2.client.annotation.ClientRegistrationId;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * The myapp age API. Spring generates the class that makes the HTTP calls.
 */
@HttpExchange("/api/v1/age")
@ClientRegistrationId("auth0") // send a token from the "auth0" registration in application.yaml
public interface AgeApi {

    @PostExchange
    AgeResponse getAge(@RequestBody AgeRequest request);
}
