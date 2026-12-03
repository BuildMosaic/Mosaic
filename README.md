<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./.github/images/mosaic-logo-dark.svg" type="image/svg+xml">
  <source media="(prefers-color-scheme: dark)" srcset="./.github/images/mosaic-logo-dark.png" type="image/png">
  <source media="(prefers-color-scheme: light)" srcset="./.github/images/mosaic-logo-light.svg" type="image/svg+xml">
  <img alt="Mosaic logo" src="./.github/images/mosaic-logo-light.png" width="240" height="120">
</picture>

[![Tests](https://github.com/BuildMosaic/Mosaic/actions/workflows/pr-checks.yml/badge.svg?event=pull_request)](https://github.com/BuildMosaic/Mosaic/actions/workflows/pr-checks.yml?query=event%3Apull_request)
[![Build](https://github.com/BuildMosaic/Mosaic/workflows/Build%20Badge/badge.svg)](https://github.com/BuildMosaic/Mosaic/actions?query=workflow%3A%22Build+Badge%22)
[![Kotlin](https://img.shields.io/badge/kotlin-JVM-blue.svg)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

**Think from the response up, not the database down.**

**[Get started at BuildMosaic.org](https://BuildMosaic.org/start/quick-start/) · [Documentation](https://BuildMosaic.org/start/overview/) · [Kotlin API](https://BuildMosaic.org/api/)**

Mosaic is a Kotlin library for composing backend responses. Start with what your
endpoint returns, then define how to get each piece. Mosaic runs independent
work concurrently and reuses results across the response.

Find the latest stable Runtime and Analysis versions in the
[release reference](https://BuildMosaic.org/reference/releases/). For upgrades from
0.x.x, read the [Runtime migration notes](docs/releases/runtime-1.0.0.md).

## 🚀 **Why Mosaic?**

- **🎯 Response first** — Start with what your endpoint returns.
- **🧩 Self-contained Tiles** — Each piece knows how to get what it needs.
- **⚡ Shared work** — Independent branches can reuse the same result.
- **🗺️ Architecture you can see** — Turn composition code into dependency diagrams.

## ⚙️ How does it work?

Mosaic is a dynamic [directed acyclic graph (DAG)](https://en.wikipedia.org/wiki/Directed_acyclic_graph) scheduler. Write Kotlin the way you normally would. Mosaic builds the graph as your code runs, uses Kotlin coroutines to parallelize it, and keeps you from doing the same work or making the same network call twice.

## ✨ How is it different?

Mosaic is opinionated. Not about your business logic or what libraries you use. But about how all that code fits together. Mosaic makes the boring decisions for you so you can get on with writing the code your business actually needs. No need for a certification just to set it all up.

You still get dependency injection and small pieces you can test on their own. But when you want to see how a response comes together, you can follow the Kotlin code instead of tracing which beans got wired together. Your IDE can jump to the next piece, and the compiler checks that the types fit.

## 🎯 **Start with the Response**

An online store's product page needs product details, a price, availability,
reviews, and recommendations. Start with the shape of the response:

```kotlin
val ProductPageTile by singleTile {
  val product = composeAsync(SelectedProductTile)
  val offer = composeAsync(ProductOffersTile, source(ProductId))
  val availability = composeAsync(AvailabilityTile)
  val reviews = composeAsync(ReviewsTile)
  val recommendations = composeAsync(RecommendationsTile)

  ProductPage(
    product = product.await(),
    price = offer.await().price,
    availability = availability.await(),
    reviews = reviews.await(),
    recommendations = recommendations.await(),
  )
}
```

`composeAsync` starts the work; `await` gets the result. Independent branches
can run concurrently. Use `compose` when you need a result before continuing.

A branch can follow the same pattern. Recommendations start product and
customer lookups before asking for the ranked IDs:

```kotlin
val RecommendationIdsTile by singleTile {
  val product = composeAsync(SelectedProductTile)
  val customer = composeAsync(CustomerTile)
  source<RecommendationService>().getRecommendations(
    product = product.await(),
    postalCode = customer.await().postalCode,
  )
}
```

The page Tile doesn't have to know how those IDs are found.
[Run the complete product-page example](examples/product-page-example) or
[follow the API aggregation guide](https://BuildMosaic.org/guides/kotlin-api-aggregation/).

## ⚡ **Ask Twice. Share the Work.**

The main price and recommendation cards both ask for product offers. The cards
fetch details and prices for their ranked IDs through the same Tile:

```kotlin
val RecommendationsTile by singleTile {
  val ids = compose(RecommendationIdsTile)
  val offers = composeAsync(ProductOffersTile, ids)
  ids.map { id ->
    val offer = offers.getValue(id).await()
    Recommendation(
      id = offer.product.id,
      name = offer.product.name,
      price = offer.price,
    )
  }
}
```

If a product ID appears in both branches, they share its offer work, even while
the first lookup is running. In the shipped example, pricing, delivery, and
recommendations all share one `CustomerTile` execution. Reuse is scoped to the
**same Mosaic, Tile instance, and key**; a new Mosaic starts fresh.
[More on caching and identity →](https://BuildMosaic.org/concepts/shared-work/)

## 🔧 **Fetch by Key with MultiTile**

Have a bulk API? Put it behind a MultiTile:

```kotlin
val ProductsTile by multiTile { ids: Set<String> ->
  source<CatalogService>().getProducts(ids)
}

// In the same request Mosaic:
val first = mosaic.compose(ProductsTile, listOf("headphones-123"))
val next = mosaic.compose(ProductsTile, listOf("headphones-123", "case-456"))
// The second call only fetches case-456.
```

The same MultiTile and equal keys share work within a Mosaic. When new keys from
several calls are pending before execution begins, Mosaic can combine them into
one invocation. It does not intentionally wait for more keys, so exact batch
boundaries depend on scheduling. Choose `perKeyTile` for individual fetches or
`chunkedMultiTile` for smaller batches; callers keep the same API.

[Choose a batching strategy →](https://BuildMosaic.org/concepts/batching/)

## 🏁 **Try It**

Add `org.buildmosaic:mosaic-core` to a Kotlin/JVM project using the
[installation guide](https://BuildMosaic.org/start/installation/) for the latest
stable dependency coordinates.

No registration plugin or processor is needed. The optional
[BOM](mosaic-bom/README.md) aligns the runtime library versions.

A **Canvas** holds application services and request data. A **Mosaic** runs Tiles
and keeps their results. A Tile can read an input and call an ordinary service:

```kotlin
val CustomerId = CanvasKey(String::class, "customerId")
val CustomerTile by singleTile {
  source<CustomerService>().getCustomer(source(CustomerId))
}
```

The application creates the services and registers its existing instances with
Canvas. `instance` borrows them; the application retains ownership:

```kotlin
val applicationCanvas = canvas {
  instance(services.catalog)
  instance(services.customers)
  instance(services.pricing)
  instance(services.delivery)
  instance(services.reviews)
  instance(services.recommendations)
}
```

The [framework examples](examples) show how each application creates these services.
Bind the request input in a child Canvas, then ask for the page:

```kotlin
suspend fun productPage(applicationCanvas: Canvas, productId: String, customerId: String): ProductPage =
  applicationCanvas.withLayer {
    instance(ProductId, productId)
    instance(CustomerId, customerId)
  }.withMosaic { compose(ProductPageTile) }
```

Import `org.buildmosaic.core.injection.withMosaic`. The calling coroutine owns Tile work;
leaving the block cancels unfinished work and waits for cleanup.

The [complete quick start](https://BuildMosaic.org/start/quick-start/)
covers application setup, resource ownership, and runtime requirements. The
[Kotlin API aggregation guide](https://BuildMosaic.org/guides/kotlin-api-aggregation/)
walks through the product endpoint and shows how to check its HTTP response.

## 🔗 **Compatibility**

Mosaic follows semantic versioning for stable Runtime APIs.
Runtime and optional Analysis are independently versioned. Find the supported
Java and Kotlin versions, Runtime/Analysis combinations, and guarantees in the
[compatibility reference](https://BuildMosaic.org/reference/compatibility/).

## 🗺️ **Your Code, Your Architecture**

Your Tile graph is already an architecture model. The optional analysis plugin
can turn it into documentation—there's no separate graph to keep in sync by hand.

```bash
./gradlew mosaicGraph
```

<img src=".github/images/order-architecture.png" width="660" alt="OrderPageTile composes summary and logistics. The summary reaches customer, order, line items, products, and pricing; three branches share OrderTile.">

*A separate order example, derived from `mosaicGraph` output.*

Open `build/reports/mosaic-analysis/graph.md` for the full Markdown and Mermaid
graph, including what each Tile needs from Canvas and where it's bound. The plugin
can discover application entry points when safe and follow Tile dependencies
across modules.

It checks Canvas bindings and distinguishes **confirmed missing dependencies**
from paths it can't verify. Analysis selects the appropriate compiler integration
automatically for its [supported Kotlin versions](https://BuildMosaic.org/reference/compatibility/).
Runtime composition doesn't depend on it. The graph shows static relationships, not runtime traces.
Automatic verification does not infer framework-managed request entry points or dependency injection.

[Set up architecture reports and verification →](https://BuildMosaic.org/guides/analysis/)

## 🔍 **See the Work That Ran**

Add Mosaic execution to your existing OpenTelemetry traces:

```kotlin
val applicationCanvas = canvas {
  tracing { openTelemetry }
}
```

The optional adapter creates one span per SingleTile execution or MultiTile batch,
using property names captured by delegated declarations such as
`val CustomerTile by singleTile { ... }`. Unnamed Tiles use `Mosaic single` or `Mosaic multi`.
Links show shared producers and additional batch callers; cache hits create no new
spans. Your application owns sampling and export, and Mosaic records no keys,
results, or exception messages automatically.

`openTelemetry` is your application's configured instance.
[Set up tracing and see the span semantics →](https://BuildMosaic.org/guides/tracing/)

## 🧪 **Test the Composition, Skip the Services**

Tests can swap out dependency Tiles while leaving the page's composition untouched:

```kotlin
@Test
fun `offers join products and prices by key`() = runTest {
  mosaicBuilder()
    .withMockTile(ProductsTile, products)
    .withMockTile(PricesTile, prices)
    .withMosaic {
      assertEquals(ProductOffersTile, ids, expectedOffers)
    }
}
```

Products, prices, and expected offers are fixture values; the real
`ProductOffersTile` joins them by product ID. See the
[example tests](examples/product-page-example/src/test/kotlin/org/buildmosaic/example/product/ProductTileTest.kt)
and the [testing guide](https://BuildMosaic.org/guides/testing/).

## 📈 **Measured Against Handwritten Kotlin**

In the published application benchmark, Mosaic used this much additional CPU
against equivalent optimized Kotlin for the same downstream work:

| Workload | Additional Mosaic CPU/request |
| --- | ---: |
| Light and batching | **14–21 µs** |
| Complex aggregate graph | **48–115 µs** |
| Independent sibling coalescing | **61–78 µs** |
| CPU-heavy | **6–9 µs** |

For the service-backed aggregate graph at 800 RPS, that was about
**115 µs of CPU/request**, with median HTTP latency of about **21.12 ms**
for both implementations.

In the coalescing workload, six sibling Tiles independently discovered overlapping
product keys. Mosaic fetched all 24 distinct products once, using one or two
backend batches across 40 samples.

Timings depend on hardware and JVM. These application measurements apply to the
source revision documented in the report.
[Performance evidence, workloads, and measurement limits →](performance/README.md)

## 🌐 **Bring Your HTTP Framework**

Mosaic works alongside any HTTP framework; your framework owns routing,
serialization, and server lifecycle. The same product-page composition runs behind three
example applications:

- **[Spring Boot](examples/spring-example)** — Controllers and application Canvas configuration
- **[Ktor](examples/product-page-example)** — Coroutine route handlers
- **[Micronaut](examples/micronaut-example)** — Controllers and dependency injection

[Run an example →](https://BuildMosaic.org/guides/frameworks/)

## 🤝 **Maintainer and Support**

Mosaic is maintained by Nicholas Abbott ([nick@buildmosaic.org](mailto:nick@buildmosaic.org)).
Use [GitHub Issues](https://github.com/BuildMosaic/Mosaic/issues) for usage questions,
bug reports, and feature requests; see the [contribution guide](.github/CONTRIBUTING.md)
for contribution and discussion routes.

For vulnerabilities, follow the [security policy](.github/SECURITY.md) and email
[security@buildmosaic.org](mailto:security@buildmosaic.org) privately. Do not open a public issue.
The policy limits security updates to the latest minor release.

Before adopting or upgrading, review [runtime and optional analysis compatibility](https://BuildMosaic.org/reference/compatibility/)
and [release notes and upgrade guidance](https://BuildMosaic.org/reference/releases/).

## 📄 **License**

Licensed under [Apache 2.0](LICENSE). See the [Changelog](CHANGELOG.md) for release history.

Copyright 2025 Nicholas Abbott
