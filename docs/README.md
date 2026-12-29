# Diagrams

The diagrams from the videos. Open one next to the video, and follow the step numbers.
The time shows where the diagram first appears. Video 1 has no diagrams.

## Video 2: Secure an API with JWT and Auth0

| Diagram | What it shows | Time |
|---|---|---|
| [Client credentials flow](video2/client-credentials-flow.png) | How an application gets a token from Auth0 and calls `myapp`, in 9 steps ([draw.io file](video2/client-credentials-flow.drawio)) | 0:42 |

## Video 3: Test JWT authentication

| Diagram | What it shows | Time |
|---|---|---|
| [The test is its own small Auth0](video3/test-flow.svg?raw=true) | How the test makes, signs and sends its own tokens, in 8 steps | 0:41 |
| [One key pair, two jobs](video3/key-pair.svg?raw=true) | Who has the private key, and who gets the public key | 4:43 |
| [The order](video3/order-of-events.svg?raw=true) | What happens first when the tests start | 8:20 |
| [What myapp checks in the token](video3/token-checks.svg?raw=true) | Each part of the token, and what it is compared with | 10:38 |
| [The nine tests](video3/nine-tests.svg?raw=true) | What is different in each test, and the expected result | 15:23 |

## Video 4: Call the API from another application

| Diagram | What it shows | Time |
|---|---|---|
| [What we are building](video4/overview.svg?raw=true) | `apiclient`, Secret Manager, Auth0 and `myapp` | 0:24 |
| [Two gcloud logins](video4/two-gcloud-logins.svg?raw=true) | What each login saves, and who uses it | 5:23 |
| [What happens at startup](video4/secret-at-startup.svg?raw=true) | How the client secret gets from Secret Manager into the application | 12:40 |
| [From a Java method to an HTTP request](video4/java-method-to-http.svg?raw=true) | What each part of `AgeApi` becomes in the call | 14:59 |
| [The classes, in plain words](video4/classes.svg?raw=true) | The Spring classes that get, keep and send the token | 16:53 |
| [One complete call](video4/one-complete-call.svg?raw=true) | The first call, in 10 steps. Later calls skip steps 6 and 7, because the token is saved | 20:42 |

## Video 5: Log users in with Auth0

| Diagram | What it shows | Time |
|---|---|---|
| [What we are building](video5/overview.svg?raw=true) | The browser, `webapp`, Auth0 and `myapp` | 0:24 |
| [Login with the authorization code flow](video5/login-flow.svg?raw=true) | The whole login, in 12 steps. Video 6 uses it too | 10:33 |
| [Through the browser, or direct](video5/login-flow-two-ways.svg?raw=true) | The same 12 steps. The colours show what passes through the browser | 12:23 |
| [Video 4 and video 5](video5/two-flows.svg?raw=true) | Client credentials and authorization code, side by side | 14:13 |
| [Two tokens, two different jobs](video5/id-token-and-access-token.svg?raw=true) | What each token is for, and who checks it | 14:31 |
| [Who has what?](video5/who-has-what.svg?raw=true) | What is in the browser, and what stays on the server | 15:55 |
| [The redirect to Auth0](video5/authorize-parameters.svg?raw=true) | Every parameter, and where it comes from | 25:23 |
| [Logout](video5/logout.svg?raw=true) | How both sessions end, in 7 steps | 26:53 |
| [Two tokens, each with its own audience](video5/two-tokens-two-audiences.svg?raw=true) | The way of both tokens, in 5 steps | 27:51 |

## Video 6: The login in the browser's developer tools

| Diagram | What it shows | Time |
|---|---|---|
| [Login with the authorization code flow](video5/login-flow.svg?raw=true) | The whole login, in 12 steps. The same diagram as in video 5 | 0:00 |
| [An attack that state stops](video6/state-attack.svg?raw=true) | What an attacker tries, and where `webapp` refuses | 9:49 |
| [What happens with the nonce](video6/nonce.svg?raw=true) | From the random value to the check, in 5 steps | 11:36 |
| [What happens with PKCE](video6/pkce.svg?raw=true) | From the `code_verifier` to the tokens, in 7 steps | 13:01 |
| [A stolen code, without the right code_verifier](video6/stolen-code.svg?raw=true) | Why PKCE helps, although there is a client secret | 13:54 |
| [Three values, three checks](video6/state-nonce-pkce.svg?raw=true) | What each value makes sure, who creates it, and who checks it | 21:04 |

## Video 7: Login in a single page application

| Diagram | What it shows | Time |
|---|---|---|
| [Login in a single page application](video7/login-flow.svg?raw=true) | The whole login and the call to `myapp`, in 12 steps. The colours show who makes each request | 7:30 |
| [Who does what in the login?](video7/who-does-what.svg?raw=true) | What our `index.html` does, and what the library of Auth0 does | 4:51 |
| [The same login, in two applications](video7/webapp-and-spaapp.svg?raw=true) | `webapp` and `spaapp`, side by side | 8:53 |
| [Is it the same origin?](video7/origins.svg?raw=true) | What the browser compares: scheme, host name and port | 10:53 |
| [The browser asks first: CORS](video7/cors.svg?raw=true) | The preflight and the real request, in 8 steps | 11:40 |
| [Why the login failed on 127.0.0.1](video7/invalid-state.svg?raw=true) | Two addresses, two storages, in 5 steps | 15:33 |
| [Three applications, one API](video7/three-applications.svg?raw=true) | `apiclient`, `webapp` and `spaapp`: who logs in, the secret, and the tokens | 18:36 |

## Video 8: The spaapp login in the developer tools

| Diagram | What it shows | Time |
|---|---|---|
| [Login in a single page application](video7/login-flow.svg?raw=true) | The whole login and the call to `myapp`, in 12 steps. The same diagram as in video 7 | 0:00 |
| [Real values from one login](video8/real-hash.svg?raw=true) | The hash of the `code_verifier` is the `code_challenge` | 2:49 |
| [Inside the access token](video8/access-token.svg?raw=true) | Every field, with its meaning | 3:41 |
| [What happens after a reload](video8/after-a-reload.svg?raw=true) | The hidden request to Auth0, in 5 steps | 8:18 |
| [Where is what?](video8/where-is-what.svg?raw=true) | What each storage of the browser holds: during the login, after it, and after a reload | 8:00 |
| [What does the browser see?](video8/webapp-and-spaapp.svg?raw=true) | `webapp` in video 6 and `spaapp` in video 8, side by side | 10:00 |

## Video 9: Continue with Google

| Diagram | What it shows | Time |
|---|---|---|
| [Continue with Google: two authorization code flows](video9/login-flow.svg?raw=true) | The whole login, in 13 steps. Blue is OIDC between `webapp` and Auth0, and green is OAuth2 between Auth0 and Google | 2:51 |
| [Two pairs of client ID and client secret](video9/two-pairs.svg?raw=true) | Which pair belongs to which flow, with its redirect URI, and where the secret is stored | 7:18 |
| [What the myapp API sees](video9/access-token.svg?raw=true) | The issuer, the audience and the subject after a login with Google | 9:52 |
| [Auth0 in between, or Google directly?](video9/with-and-without-auth0.svg?raw=true) | Which tokens each application gets in both cases | 12:44 |

## Video 10: Permissions with RBAC

| Diagram | What it shows | Time |
|---|---|---|
| [401 and 403: two checks before the controller](video10/two-checks.svg?raw=true) | Authentication and authorization of one request in `myapp`, in 7 steps | 0:48 |
| [Two claims: scope and permissions](video10/scope-and-permissions.svg?raw=true) | What each claim means, with and without RBAC in Auth0 | 5:17 |
| [From the user to the authority](video10/user-to-authority.svg?raw=true) | User, role, permission, claim, and the authority in Spring Security, in 5 steps | 6:28 |
| [One rule in the API, for every client](video10/every-client.svg?raw=true) | `webapp`, `spaapp` and `apiclient`: the OAuth2 flow, and who needs the permission | 7:37 |
