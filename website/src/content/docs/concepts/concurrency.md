---
title: 'Run concurrent backend work in Kotlin'
description: 'Compose independent backend work concurrently with Mosaic, share dependencies, and understand coroutine cancellation and failures.'
---

`compose(tile)` suspends until the result is available. `composeAsync(tile)` returns a `Deferred<V>` so you can start independent branches before awaiting their results. Sequential `compose` calls remain sequential.

## Start branches before awaiting

In the [product-page example](https://github.com/BuildMosaic/Mosaic/blob/main/examples/product-page/src/main/kotlin/org/buildmosaic/example/product/ProductPageTiles.kt), recommendations need the selected product and the customer’s postal code. The two lookups can start independently:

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

Awaiting the product first doesn’t stop the customer lookup from running. With two sequential calls, the customer lookup starts only after the product lookup finishes:

```kotlin
val RecommendationIdsTile by singleTile {
  val product = compose(SelectedProductTile)
  val customer = compose(CustomerTile)
  source<RecommendationService>().getRecommendations(
    product = product,
    postalCode = customer.postalCode,
  )
}
```

Use the sequential form when the second operation needs the first value. Use ordinary Kotlin conditionals when only one dependency is needed on a path; starting speculative work is a decision made by your composition.

## Reuse across concurrent branches

Two callers of the same Tile instance in one Mosaic receive the same in-flight work. You do not need to pass a result from one sibling to another or coordinate which branch starts it. A fresh Mosaic has a fresh cache. See [shared work and identity](/concepts/shared-work/) for boundaries and failures.

For a MultiTile, `composeAsync(tile, keys)` returns a **map of deferred values**, not a deferred map. Await individual entries as they are needed:

```kotlin
val pending = composeAsync(ProductsTile, productIds)
val product = pending.getValue(productId).await()
```

This excerpt belongs inside a Tile or suspending caller with the example's product IDs and MultiTile. [MultiTile](/concepts/multitile/) explains all return shapes.

## Failure and execution scope

Exceptions propagate through `compose` or `await`. Catch a specific service failure when your response has an intentional fallback; Mosaic does not silently substitute results or retry work. Failed results remain in that Mosaic's cache.

Execution observation includes attached child coroutines, so a result can become available before an execution span finishes. Read the [tracing semantics](/guides/tracing/#completion-and-retention) when interpreting spans.

Concurrency overlaps independent suspending work; it does not make blocking service clients non-blocking or guarantee a particular execution order.
