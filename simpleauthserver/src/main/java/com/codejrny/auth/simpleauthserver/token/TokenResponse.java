package com.codejrny.auth.simpleauthserver.token;

public record TokenResponse(String accessToken, String scope, String tokenType, long expiresIn) {
}
