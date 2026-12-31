# Diagrams

The diagrams from the videos. Open one next to the video, and follow the step numbers.
The time shows where the diagram first appears. Video 1 has no diagrams.

## Video 2: Secure an API with JWT and Auth0

| Diagram | What it shows | Time |
|---|---|---|
| [Client credentials flow](video2/client-credentials-flow.png) | How an application gets a token from Auth0 and calls `myapp`, in 9 steps ([draw.io file](video2/client-credentials-flow.drawio)) | 2:07 |

## Video 3: Test JWT authentication

| Diagram | What it shows | Time |
|---|---|---|
| [The test is its own small Auth0](video3/test-flow.svg?raw=true) | How the test makes, signs and sends its own tokens, in 8 steps | 1:31 |
| [One key pair, two jobs](video3/key-pair.svg?raw=true) | Who has the private key, and who gets the public key | 5:25 |
| [The order](video3/order-of-events.svg?raw=true) | What happens first when the tests start | 9:14 |
| [What myapp checks in the token](video3/token-checks.svg?raw=true) | Each part of the token, and what it is compared with | 11:31 |
| [The nine tests](video3/nine-tests.svg?raw=true) | What is different in each test, and the expected result | 16:17 |

## Video 4: Call the API from another application

| Diagram | What it shows | Time |
|---|---|---|
| [What we are building](video4/overview.svg?raw=true) | `apiclient`, Secret Manager, Auth0 and `myapp` | 1:42 |
| [Two gcloud logins](video4/two-gcloud-logins.svg?raw=true) | What each login saves, and who uses it | 6:56 |
| [What happens at startup](video4/secret-at-startup.svg?raw=true) | How the client secret gets from Secret Manager into the application | 14:13 |
| [From a Java method to an HTTP request](video4/java-method-to-http.svg?raw=true) | What each part of `AgeApi` becomes in the call | 16:32 |
| [The classes, in plain words](video4/classes.svg?raw=true) | The Spring classes that get, keep and send the token | 18:26 |
| [One complete call](video4/one-complete-call.svg?raw=true) | The first call, in 10 steps. Later calls skip steps 6 and 7, because the token is saved | 22:14 |

## Video 5: Log users in with Auth0

| Diagram | What it shows | Time |
|---|---|---|
| [What we are building](video5/overview.svg?raw=true) | The browser, `webapp`, Auth0 and `myapp` | 1:13 |
| [Login with the authorization code flow](video5/login-flow.svg?raw=true) | The whole login, in 12 steps | 12:03 |
| [Through the browser, or direct](video5/login-flow-two-ways.svg?raw=true) | The same 12 steps. The colours show what passes through the browser | 13:52 |
| [Video 4 and video 5](video5/two-flows.svg?raw=true) | Client credentials and authorization code, side by side | 15:39 |
| [Two tokens, two different jobs](video5/id-token-and-access-token.svg?raw=true) | What each token is for, and who checks it | 15:58 |
| [Who has what?](video5/who-has-what.svg?raw=true) | What is in the browser, and what stays on the server | 17:22 |
| [The redirect to Auth0](video5/authorize-parameters.svg?raw=true) | Every parameter, and where it comes from | 26:50 |
| [Logout](video5/logout.svg?raw=true) | How both sessions end, in 7 steps | 28:19 |
| [Two tokens, each with its own audience](video5/two-tokens-two-audiences.svg?raw=true) | The way of both tokens, in 5 steps | 29:18 |

## Video 6: The login in the browser's developer tools

| Diagram | What it shows | Time |
|---|---|---|
| [Every request of the login, in order](video6/login-requests.png?raw=true) | The 7 requests of the browser, with their addresses, and the 3 calls from the `webapp` backend that Chrome does not show | 6:49 |
| [Three values, three checks](video6/state-nonce-pkce.svg?raw=true) | What each value makes sure, who creates it, and who checks it | 19:10 |
| [An attack that state stops](video6/state-attack.svg?raw=true) | What an attacker tries, and where the `webapp` backend refuses | 19:21 |
| [What happens with the nonce](video6/nonce.svg?raw=true) | From the random value to the check, in 5 steps | 21:15 |
| [What happens with PKCE](video6/pkce.svg?raw=true) | From the `code_verifier` to the tokens, in 7 steps | 22:50 |
| [A stolen code, without the right code_verifier](video6/stolen-code.svg?raw=true) | Why PKCE helps, although there is a client secret | 23:47 |

## Video 7: Login in a single page application

| Diagram | What it shows | Time |
|---|---|---|
| [Who does what in the login?](video7/who-does-what.svg?raw=true) | What our `index.html` does, and what the library of Auth0 does | 5:49 |
| [Login in a single page application](video7/login-flow.svg?raw=true) | The whole login and the call to `myapp`, in 12 steps. The colours show who makes each request | 8:28 |
| [The same login, in two applications](video7/webapp-and-spaapp.svg?raw=true) | `webapp` and `spaapp`, side by side | 10:37 |
| [What is an origin?](video7/what-is-an-origin.svg?raw=true) | The parts that count for the browser, compared for our page and the API | 12:37 |
| [The browser asks first: CORS](video7/cors.svg?raw=true) | The preflight and the real request, in 8 steps | 13:43 |
| [Is it the same origin?](video7/origins.svg?raw=true) | What the browser compares: scheme, host name and port | 17:27 |
| [Why the login failed on 127.0.0.1](video7/invalid-state.svg?raw=true) | Two addresses, two storages, in 5 steps | 17:42 |
| [Three applications, one API](video7/three-applications.svg?raw=true) | `apiclient`, `webapp` and `spaapp`: who logs in, the secret, and the tokens | 20:45 |

## Video 8: The spaapp login in the developer tools

| Diagram | What it shows | Time |
|---|---|---|
| [Every request of the login, in order](video8/login-requests.png?raw=true) | The 7 requests of the login, and the 3 steps inside the spa app, which send nothing | 2:16 |
| [Real values from one login](video8/real-hash.svg?raw=true) | The hash of the `code_verifier` is the `code_challenge` | 9:02 |
| [Inside the access token](video8/access-token.svg?raw=true) | Every field, with its meaning | 10:03 |
| [Where is what?](video8/where-is-what.svg?raw=true) | What each storage of the browser holds: during the login, after it, and after a reload | 14:53 |
| [What happens after a reload](video8/after-a-reload.svg?raw=true) | The hidden request to Auth0, in 5 steps | 15:16 |
| [What can we see in Chrome?](video8/webapp-and-spaapp.svg?raw=true) | `webapp` in video 6 and `spaapp` in video 8, side by side | 17:05 |

## Video 9: Continue with Google

| Diagram | What it shows | Time |
|---|---|---|
| [Continue with Google: two authorization code flows](video9/login-flow.svg?raw=true) | The whole login, in 13 steps. Blue is OIDC between `webapp` and Auth0, and green is OAuth2 between Auth0 and Google | 4:12 |
| [Two pairs of client ID and client secret](video9/two-pairs.svg?raw=true) | Which pair belongs to which flow, with its redirect URI, and where the secret is stored | 8:35 |
| [What the myapp API sees](video9/access-token.svg?raw=true) | The issuer, the audience and the subject after a login with Google | 11:09 |
| [Account linking: one person, two logins](video9/account-linking.svg?raw=true) | Two users with the same email, the question to the user, and one user after linking | 11:54 |
| [Auth0 in between, or Google directly?](video9/with-and-without-auth0.svg?raw=true) | Which tokens each application gets in both cases | 14:38 |

## Video 10: Permissions with RBAC

| Diagram | What it shows | Time |
|---|---|---|
| [401 and 403: two checks before the controller](video10/two-checks.svg?raw=true) | Authentication and authorization of one request in `myapp`, in 7 steps | 2:14 |
| [Two claims: scope and permissions](video10/scope-and-permissions.svg?raw=true) | What each claim means, with and without RBAC in Auth0 | 6:43 |
| [From the user to the authority](video10/user-to-authority.svg?raw=true) | User, role, permission, claim, and the authority in Spring Security, in 5 steps | 7:54 |
| [One rule in the API, for every client](video10/every-client.svg?raw=true) | `webapp`, `spaapp` and `apiclient`: the OAuth2 flow, and who needs the permission | 9:03 |

## Video 11: Your own auth server

| Diagram | What it shows | Time |
|---|---|---|
| [OAuth2 client credentials flow, with our own auth server](video11/client-credentials-flow.svg?raw=true) | From the token request to the age, in 8 steps | 2:08 |
| [The same 401, for two reasons](video11/two-errors.svg?raw=true) | A token that is not readable, and a token with a wrong signature | 5:38 |
| [RSA: two keys that belong together](video11/rsa-keys.svg?raw=true) | What the prime numbers have to do with the public and the private key | 5:50 |
| [RS256: sign and check](video11/rsa-signature.svg?raw=true) | The auth server signs with the private key, and the API checks with the public key | 6:27 |
| [What Spring Authorization Server does for us](video11/two-auth-servers.svg?raw=true) | `simpleauthserver` and `springauthserver`, side by side | 11:36 |
