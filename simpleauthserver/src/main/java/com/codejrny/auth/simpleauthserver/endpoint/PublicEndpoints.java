package com.codejrny.auth.simpleauthserver.endpoint;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The two addresses that an API reads, to know how to check a token.
 */
@RestController
public class PublicEndpoints {

    private final RSAKey key;
    private final String issuer;

    public PublicEndpoints(RSAKey key, @Value("${token.issuer}") String issuer) {
        this.key = key;
        this.issuer = issuer;
    }

    @GetMapping("/.well-known/openid-configuration")
    public OpenIdConfiguration openIdConfiguration() {
        return new OpenIdConfiguration(issuer, issuer + "/oauth2/jwks", issuer + "/oauth2/token", List.of("public"));
    }

    // toPublicJWK() leaves out the private key, which must never leave this server
    @GetMapping(path = "/oauth2/jwks", produces = MediaType.APPLICATION_JSON_VALUE)
    public String jwks() {
        return new JWKSet(key.toPublicJWK()).toString();
    }
}
