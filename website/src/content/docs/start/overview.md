---
title: 'What is Mosaic?'
description: 'Build a product-page response from several backend services, run independent lookups concurrently, and fetch shared data once per request.'
---

Mosaic is a Kotlin library that lets you build each part of an API response on its own, without wiring all the pieces together by hand.

To build a product-page response, pricing needs to know whether the shopper is a member. Delivery and recommendations need their postal code. With Mosaic, each part can ask for the customer and share one lookup per request. Meanwhile, the reviews can load on their own.

[Run the product-page example](https://github.com/BuildMosaic/Mosaic/tree/main/examples/product-page-example) to see the headphones price change from **$199.99 for a guest** to **$179.99 for a member**. In the demo, `?customer=member` selects the member fixture. You can also run the same example in [Spring Boot or Micronaut](/guides/frameworks/).

Here is the Kotlin that puts the response together. Each Tile handles one part of it:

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
