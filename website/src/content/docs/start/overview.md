---
title: 'What is Mosaic?'
description: 'Compose backend application logic from reusable Kotlin Tiles.'
---

A product-page endpoint needs product details, a price, availability, reviews, and recommendations. Mosaic is a Kotlin library that helps you assemble that response: independent lookups can run in parallel, and sections that need the same data can share the result. Your HTTP framework still handles routing and serialization. The same example runs in [Spring Boot, Ktor, and Micronaut](/guides/frameworks/).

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

In the [product-page example](https://github.com/BuildMosaic/Mosaic/tree/main/examples/product-page-example), reviews and the other sections can start before their results are needed. Each branch asks for its own dependencies. For example, pricing and delivery share the customer lookup within one request.

A **Tile** is a reusable piece of suspending work. It can read dependencies and compose other Tiles. A **Mosaic** executes those Tiles, sharing repeated work within that instance. A **Canvas** supplies application services and request input. A **MultiTile** does keyed work with reuse and opportunistic batching.

Learn how [Tiles form a dynamic dependency graph](/concepts/tiles/#compose-a-dynamic-dependency-graph) as the response is composed.

## When it helps

Mosaic fits responses assembled from multiple services, graphs with shared dependencies, and keyed fetches used by independent branches. It keeps that orchestration close to the response logic and makes the same compositions easy to test in isolation.

A backend-for-frontend (BFF) API is one such use case: compose data for a web or mobile client from several backend services without duplicating work shared by different response parts.

For a single service call, ordinary suspending Kotlin may already be sufficient. Mosaic adds a runtime cost that depends on the graph; inspect the [performance evidence](/reference/performance/) for your workload.

Follow [a Kotlin API aggregation example](/guides/kotlin-api-aggregation/) to build one response from multiple services and share dependencies across its branches.

## Runtime first, tooling optional

No registration plugin or processor is needed for runtime use. Add the core library and write ordinary Kotlin. Testing and OpenTelemetry support are optional runtime modules. Compiler analysis is separate build tooling with a narrower [compatibility boundary](/reference/compatibility/#optional-analysis).

[Install Mosaic](/start/installation/), then follow the [Quick Start](/start/quick-start/). For exact signatures, use the [Kotlin API](/api/).

## Evaluate adoption

Check [runtime and optional analysis requirements](/reference/compatibility/) against your application’s toolchain. Review the [release notes and 0.x upgrade guidance](/reference/releases/) before choosing a version. Mosaic is licensed under [Apache 2.0](https://github.com/BuildMosaic/Mosaic/blob/main/LICENSE).

## Maintainer and support

Mosaic is maintained by Nicholas Abbott ([nick@buildmosaic.org](mailto:nick@buildmosaic.org)). Use [GitHub Issues](https://github.com/BuildMosaic/Mosaic/issues) for usage questions, bug reports, and feature requests. The [contribution guide](https://github.com/BuildMosaic/Mosaic/blob/main/.github/CONTRIBUTING.md) explains contribution and discussion routes.

Report vulnerabilities privately to [security@buildmosaic.org](mailto:security@buildmosaic.org), following the [security policy](https://github.com/BuildMosaic/Mosaic/security/policy). Do not open a public issue. The policy limits security updates to the latest minor release.
