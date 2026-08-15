# Farmers API Architecture Recommendation

## Decision

The current Farmers API client is acceptable as prototype code, but it is not the best implementation for a production Android application. The recommended stack for OnlyFarmers is:

- Retrofit for declaring type-safe REST endpoints.
- OkHttp as the underlying HTTP client.
- Kotlin serialization for request and response models.
- ViewModels and `StateFlow` for lifecycle-aware UI state.
- A repository layer between the UI and remote API.
- Hilt for dependency injection once the repositories and ViewModels are introduced.

Koin is a valid dependency-injection framework, but it is not an API or HTTP client. Adding Koin by itself would not improve networking, response parsing, authentication, or error handling.

## Current implementation assessment

`OnlyFarmersApi` currently uses synchronous `HttpURLConnection` requests and manually parses JSON with `JSONObject` and `JSONArray`. It has several production-readiness problems:

- The API object currently has no active screen call sites.
- Consumer and farmer listing screens use hardcoded empty lists.
- Publishing a listing only navigates to the dashboard and does not submit the listing.
- Network functions are synchronous rather than coroutine-based and cancellable.
- JSON parsing silently substitutes default values for missing or malformed fields.
- The global singleton design makes the API and session difficult to replace in tests.
- There are no meaningful API, repository, serialization, or error-handling tests.

The repository's progress documentation says that hosted API hooks are wired, but that description no longer matches the current screen implementations.

## Security findings

The current authentication mechanism must not be used in production:

- Requests send client-controlled `x-dev-user-id` and `x-dev-role` headers. If the server trusts those headers, a modified client can impersonate another user or request the farmer role.
- A missing session silently falls back to an `android-dev` consumer identity.
- Email/password sign-in performs only local input validation and does not authenticate against a trusted service.
- The Clerk flow stores a constructed Clerk user identifier but does not attach a signed Clerk session token to API requests.
- Cleartext HTTP traffic is enabled for the entire application.

The backend should validate a signed bearer token on every protected request and derive the user identity and authorization role server-side. Debug bypass headers should be disabled outside explicitly isolated development environments.

## Recommended architecture

```text
Compose screen
    |
    v
ViewModel exposing StateFlow<UiState>
    |
    v
Repository
    |
    v
Retrofit service interface
    |
    v
OkHttp + Kotlin serialization
    |
    v
OnlyFarmers backend
```

Responsibilities should be separated as follows:

### Retrofit service

- Declare endpoints as Kotlin `suspend` functions.
- Use typed request and response DTOs.
- Contain no UI or business logic.

### OkHttp client

- Add the current Clerk bearer token through an interceptor or authenticator.
- Configure connection and read timeouts centrally.
- Enable safe debug logging only in debug builds, with authorization and personal data redacted.
- Apply a release network-security policy that requires HTTPS.

### Repository

- Convert remote DTOs into application models.
- Normalize HTTP, network, parsing, and authentication failures into an explicit result type.
- Implement retry or caching only where product behavior requires it.
- Serve as the single source of truth used by ViewModels.

### ViewModel

- Launch requests in `viewModelScope`.
- Expose immutable `StateFlow` state representing loading, content, empty, and error conditions.
- Retain state across configuration changes and cancel work when the ViewModel is cleared.

### Compose screen

- Render ViewModel state and send user events back to the ViewModel.
- Avoid calling the HTTP client or repository directly.
- Avoid owning long-lived application data in top-level mutable singletons.

## Dependency injection choice

### Recommended: Hilt

Hilt is the best default for this application because OnlyFarmers already has many screens and is expected to introduce multiple ViewModels and shared repositories. It provides Android-aware scopes, constructor injection, test replacement support, and compile-time dependency validation. Hilt is also the dependency-injection solution recommended by the Android documentation for applications of this shape.

### Alternative: Koin

Koin is reasonable when the team strongly prefers a concise Kotlin DSL, wants minimal annotation/code-generation setup, or plans to share dependencies through Kotlin Multiplatform. Its normal role would be to supply the Retrofit service, repository, session provider, and ViewModels. It would still need to be paired with Retrofit or Ktor Client for networking.

### Manual dependency injection

Manual constructor injection is sufficient for a very small application. Given the number of existing OnlyFarmers screens and the planned shared state, introducing Hilt while adding ViewModels is likely to be cleaner than growing a custom application container.

## Networking alternatives

### Recommended: Retrofit

Retrofit is the best fit for the current Android-only REST application. It offers concise endpoint interfaces, native coroutine support, typed conversion, mature OkHttp integration, and straightforward testability with MockWebServer.

### Consider Ktor Client when

Ktor Client is a strong choice if the product has a concrete plan to share networking and repository code with iOS through Kotlin Multiplatform. Without that requirement, it introduces flexibility that the current Android-only project does not need.

### Keep `HttpURLConnection` only when

The hand-written client is defensible for a tiny application with one or two stable requests and an explicit requirement to avoid dependencies. OnlyFarmers already has listings, orders, AI pricing, AI cart, authentication, and future media operations, so it has passed that threshold.

## Migration order

1. Define the backend's production Clerk token contract and server-side role authorization.
2. Add typed Kotlin serialization DTOs for listings, orders, pricing, carts, and API errors.
3. Introduce an OkHttp client and Retrofit service with Clerk bearer-token attachment.
4. Add repository interfaces and implementations.
5. Add ViewModels with explicit `UiState` and wire the consumer listing, farmer listing, and new-listing screens first.
6. Introduce Hilt bindings for the HTTP client, API service, session provider, repositories, and ViewModels.
7. Remove the static `OnlyFarmersApi` and in-memory global stores after all call sites migrate.
8. Disable global cleartext traffic and add a narrowly scoped debug-only network security configuration if local HTTP development remains necessary.
9. Add MockWebServer tests for successful responses, malformed JSON, authentication failures, rate limits, server errors, and timeouts.

## Suggested initial dependencies

Resolve current compatible versions through the Gradle version catalog rather than hardcoding versions in feature files:

- `com.squareup.retrofit2:retrofit`
- `com.squareup.retrofit2:converter-kotlinx-serialization`
- `com.squareup.okhttp3:okhttp`
- `com.squareup.okhttp3:logging-interceptor`
- `org.jetbrains.kotlinx:kotlinx-serialization-json`
- `com.squareup.okhttp3:mockwebserver` for tests
- `com.google.dagger:hilt-android`
- Hilt's KSP compiler
- AndroidX lifecycle ViewModel Compose/runtime dependencies

## References

- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [Android data layer guidance](https://developer.android.com/topic/architecture/data-layer)
- [Android networking guidance](https://developer.android.com/develop/connectivity/network-ops/connecting)
- [Dependency injection with Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Retrofit](https://github.com/square/retrofit)
- [Koin for Android](https://insert-koin.io/docs/reference/koin-android/start/)
- [Ktor Client engines](https://ktor.io/docs/client-engines.html)
