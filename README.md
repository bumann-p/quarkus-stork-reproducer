# REST Client: request filters lose the request context after an asynchronous filter

Reproducer for a Quarkus REST Client issue: client request filters that run after a filter which suspends the chain
and resumes it from another thread (such as `StorkClientRequestFilter` when the service discovery has to fetch
instances) run on a Vert.x event loop root context without the request context.

## Run

```shell
./mvnw test
```

Needs Docker (Testcontainers starts a Eureka server). Both tests fail on Quarkus 4.0.2.

## What it does

- `GreetingResource`: blocking endpoints (worker thread, request context active) that set the `@RequestScoped`
  bean `CallerInfo` and call a REST Client.
- `CallerHeaderFilter`: client request filter without `@Priority` (`Priorities.USER`) that copies `CallerInfo` into
  a header. It logs thread, Vert.x context and whether the request context is active.
- Variant A, `GET /hello/stork`: `StorkEchoClient` with URL `stork://echo-service`, Stork Eureka service discovery
  with `refresh-period=1S`. The test resource `EurekaResource` starts `quay.io/amunozhe/eureka-server:0.3` (the
  image SmallRye Stork uses in its own Eureka tests) and registers the application itself as `echo-service`.
- Variant B, `GET /hello/async-filter`: `AsyncFilterEchoClient` with a plain `http://` URL. `AsyncResumeFilter`
  (priority `AUTHENTICATION`) suspends the chain and resumes it from another thread, which is what
  `StorkClientRequestFilter` does when the instance selection completes asynchronously.

## Expected and actual

| Test | Expected | Actual |
|---|---|---|
| `storkEurekaDiscovery`: first call, call within 1 s, call after 1.5 s | `[200, 200, 200]` | `[500, 200, 500]` |
| `filterResumingFromAnotherThread`: same three calls | `[200, 200, 200]` | `[500, 500, 500]` |

The failing calls end with `ContextNotActiveException` in `CallerHeaderFilter`. Its log line:

```
# after an asynchronous resume (500)
CallerHeaderFilter: thread=vert.x-eventloop-thread-4 context=ContextImpl duplicated=false requestContextActive=false
# Stork instances from the cache, selection completes synchronously (200)
CallerHeaderFilter: thread=executor-thread-1 context=DuplicatedContext duplicated=true requestContextActive=true
```

## Workaround

Register filters that need the request context with a priority below `Priorities.AUTHENTICATION`, so they run
before the Stork filter.
