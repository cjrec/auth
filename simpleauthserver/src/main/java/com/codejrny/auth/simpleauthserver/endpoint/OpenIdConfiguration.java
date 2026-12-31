package com.codejrny.auth.simpleauthserver.endpoint;

import java.util.List;

public record OpenIdConfiguration(String issuer, String jwksUri, String tokenEndpoint,
                                  List<String> subjectTypesSupported) {
}
