package com.codejrny.auth.simpleauthserver.token;

import com.nimbusds.jose.JOSEException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Gives out tokens with the OAuth2 Client Credentials flow.
 */
@RestController
public class TokenController {

    private static final String CLIENT_ID = "curl-client";
    private static final String ALLOWED_SCOPE = "read:age";
    private static final long SECONDS_TO_LIVE = 300;

    private final TokenService tokenService;
    private final String clientSecret;

    // CLIENT_SECRET is an environment variable; without it, the secret is "admin", only for local learning
    public TokenController(TokenService tokenService, @Value("${CLIENT_SECRET:admin}") String clientSecret) {
        this.tokenService = tokenService;
        this.clientSecret = clientSecret;
    }

    @PostMapping("/oauth2/token")
    public ResponseEntity<?> token(@RequestHeader(name = "Authorization", defaultValue = "") String authorization,
                                   @RequestParam("grant_type") String grantType,
                                   @RequestParam(defaultValue = "") String scope) throws JOSEException {
        if (!isOurClient(authorization)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Basic")
                    .body(new ErrorResponse("invalid_client"));
        }
        if (!grantType.equals("client_credentials")) {
            return ResponseEntity.badRequest().body(new ErrorResponse("unsupported_grant_type"));
        }
        if (!scope.isEmpty() && !scope.equals(ALLOWED_SCOPE)) {
            return ResponseEntity.badRequest().body(new ErrorResponse("invalid_scope"));
        }

        List<String> scopes = scope.isEmpty() ? List.of() : List.of(scope);
        String token = tokenService.token(CLIENT_ID, scopes, SECONDS_TO_LIVE);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new TokenResponse(token, scope, "Bearer", SECONDS_TO_LIVE));
    }

    // curl -u sends "Basic " and then "client ID:client secret" in Base64
    private boolean isOurClient(String authorization) {
        String expected = "Basic " + HttpHeaders.encodeBasicAuth(CLIENT_ID, clientSecret, StandardCharsets.UTF_8);
        // isEqual always takes the same time, so an attacker cannot guess the secret letter by letter
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), authorization.getBytes(StandardCharsets.UTF_8));
    }
}
