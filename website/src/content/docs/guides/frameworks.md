---
title: 'Use Mosaic with Spring Boot, Ktor and Micronaut'
description: 'Run a Kotlin response composition behind Spring Boot, Ktor, or Micronaut while your framework owns routing and HTTP concerns.'
---

Mosaic composes application logic; your HTTP framework owns routing, serialization, status codes, and server lifecycle. The repository has runnable Spring Boot, Ktor, and Micronaut applications using the same product-page composition and fixtures.

For a walkthrough of the shared service graph, see [combine multiple backend API calls in Kotlin](/guides/kotlin-api-aggregation/).

## Run an example

Clone [BuildMosaic/Mosaic](https://github.com/BuildMosaic/Mosaic), use JDK 21, and choose one command from the repository root:

| Example                                                                                 | Command                                           | Port   |
| --------------------------------------------------------------------------------------- | ------------------------------------------------- | ------ |
| [Spring Boot](https://github.com/BuildMosaic/Mosaic/tree/main/examples/spring-example)  | `./gradlew -p examples :spring-example:run`       | `8080` |
| [Ktor](https://github.com/BuildMosaic/Mosaic/tree/main/examples/product-page-example)   | `./gradlew -p examples :product-page-example:run` | `8081` |
| [Micronaut](https://github.com/BuildMosaic/Mosaic/tree/main/examples/micronaut-example) | `./gradlew -p examples :micronaut-example:run`    | `8082` |

For Ktor, run:

```bash
curl 'http://localhost:8081/products/headphones-123?customer=member'
```

Use your framework's port for the other applications. All three return the same response. Try removing `?customer=member` to see the guest price. The query parameter selects demo data; a real application gets the customer's identity from authentication. The services use [local fixtures](https://github.com/BuildMosaic/Mosaic/tree/main/examples/product-page), so no external accounts are needed.

## Keep the request boundary small

Inside a suspending handler:

```kotlin
val page = applicationCanvas.withLayer {
  instance(ProductId, productId)
  instance(CustomerId, customerId)
}.withMosaic { compose(ProductPageTile) }
```

The example's declarations and `org.buildmosaic.core.injection.withMosaic` supply these names. The child Canvas binds the request inputs and inherits application services; the fresh Mosaic scopes Tile reuse to that request. Use one `withMosaic` block for all composition in a handler. Tile producers inherit the calling coroutine context, and the block cancels unfinished work and waits for cleanup on exit. Your handler returns or serializes `page`.

## Pick the example for your framework

Ktor creates its Canvas at application startup and composes in a coroutine route. Spring Boot supplies a Canvas bean; Micronaut supplies a Canvas through a singleton factory. Both inject the Canvas into suspending controllers. Spring includes `kotlinx-coroutines-reactor` for its coroutine support. Each application uses `runBlocking` only to construct the application Canvas at its synchronous setup boundary.

The examples use Mosaic's runtime APIs directly; they do not require an adapter or analysis tooling.

## Supply application services

The shared composition reads ordinary suspending services from Canvas with `source<ServiceType>()`:

```kotlin
val ProductsTile by multiTile { ids: Set<String> ->
  source<CatalogService>().getProducts(ids)
}
```

Each framework creates the same application Canvas from its fixtures at startup. The bindings use `instance`, so the Canvas borrows the services without taking responsibility for closing them. Its child Canvas registers the product and customer IDs for one request. Neither Canvas owns closeable resources in the examples.

Use `provide { ... }` when Canvas creates and owns a service. If the application Canvas owns `AutoCloseable` services, close it during framework shutdown. If a request child owns local resources, scope it explicitly around composition; `withMosaic` does not close Canvas. See [resource ownership](/guides/resources/) for ownership guidance.

Use [OpenTelemetry tracing](/guides/tracing/) with your framework's existing request context propagation. Test the response composition separately with [mosaic-test](/guides/testing/); keep framework-specific HTTP assertions in your application tests.
