---
title: 'Batch product lookups in a Kotlin REST API'
description: 'Share repeated product lookups within a Kotlin REST request and fetch new IDs in bulk.'
sidebar:
  label: Choose a batching strategy
---

The main product and its recommendations can need the same catalog details and prices. Mosaic shares those lookups within the request and fetches new IDs in bulk when the service supports it. The main product lookup can start before the recommendations are ready.

## Use a DataLoader-style lookup

Say the main product is a pair of headphones, and the recommendations include those headphones, a stand, and a case that appears twice. In the [Ktor example’s overlap test](https://github.com/BuildMosaic/Mosaic/blob/main/examples/ktor-example/src/test/kotlin/org/buildmosaic/example/product/ProductPageTest.kt#L39), the catalog and pricing services each fetch three distinct IDs, batching the case and stand together. The response still has all four recommendation entries, in order.

For a catalog lookup alone, use one `ProductsTile` declaration for both callers and run them inside the same Mosaic:

```kotlin
import org.buildmosaic.core.injection.withMosaic
import org.buildmosaic.example.product.ProductsTile

// Inside a suspending request handler:
applicationCanvas.withMosaic {
  val selected = composeAsync(ProductsTile, listOf("headphones-123"))
  val recommendationIds = listOf("headphones-123", "case-456", "stand-789", "case-456")
  val recommendations = composeAsync(ProductsTile, recommendationIds)

  println(selected.getValue("headphones-123").await()?.name) // Wireless Headphones
  val names = recommendationIds.map { recommendations.getValue(it).await()?.name }
  println(names) // [Wireless Headphones, Travel Case, Headphone Stand, Travel Case]
}
```

`composeAsync` schedules work without an explicit dispatch step. Both callers can reuse the same keyed result without coordinating with each other. Batch boundaries depend on timing; a new `withMosaic` invocation starts with a fresh cache.

[Run the Ktor example](https://github.com/BuildMosaic/Mosaic/tree/main/examples/ktor-example#try-it) or [walk through the full response](/guides/kotlin-api-aggregation/).

## Choose how to fetch new keys

All three keyed factories return a MultiTile. Callers use the same [composition API](/concepts/multitile/), regardless of how your backend fetches.

| Factory                             | Fetch block receives   | Choose it when                        |
| ----------------------------------- | ---------------------- | ------------------------------------- |
| `multiTile<K, V>`                   | `Set<K>`               | Your service accepts a bulk request   |
| `perKeyTile<K, V>`                  | One `K` per invocation | Your service fetches individual keys  |
| `chunkedMultiTile<K, V>(batchSize)` | `List<K>` per chunk    | Your bulk service limits request size |

## Use a bulk service

```kotlin
val ProductsTile by multiTile<String, Product?> { ids ->
  source<CatalogService>().getProducts(ids)
}
```

The fetch block returns a map. Present entries succeed, including `null` when the value type is nullable. Missing keys fail individually with `NoSuchElementException`, preserving successful siblings. A provider exception fails all unfinished keys in that invocation.

## Fetch individual keys

```kotlin
val ProductsTile by perKeyTile<String, Product?> { id ->
  source<CatalogService>().getProducts(setOf(id)).getValue(id)
}
```

Distinct keys fetch concurrently and settle independently. One key failure does not discard successful siblings, and later callers reuse each retained outcome. The MultiTile still provides equal-key reuse within a Mosaic. Use a dedicated single-key service operation when available; the excerpt adapts the shared example's bulk service for demonstration.

## Limit batch size

```kotlin
val ProductsTile by chunkedMultiTile<String, Product?>(50) { ids ->
  source<CatalogService>().getProducts(ids.toSet())
}
```

Chunks run concurrently and settle independently. A thrown chunk fails only its unfinished keys; a partial chunk map retains present values and fails omitted keys. Successful chunks remain cached. A batch size limits keys **per request**, not request rate or concurrent requests. Apply backend concurrency limits in the service boundary if needed.

These snippets use `org.buildmosaic.core.*` and the [product-page example’s catalog service](https://github.com/BuildMosaic/Mosaic/tree/main/examples/product-page). Each is an alternative declaration, not three declarations to put in one scope.

## Separate reuse from batch shape

All strategies reuse the same MultiTile instance and equal keys within one Mosaic. Pending uncached keys may combine before scheduled execution begins, without an intentional wait. A started batch is fixed. Later callers may form another batch, and batches can execute concurrently.

Choose a strategy based on your backend API. Do not make response logic depend on how many batches happen to form. The [performance page](/reference/performance/) includes observed overlapping-key behavior, with its scheduling limitations.

Use the [MultiTile reference](/concepts/multitile/) for missing keys, retained failures, and cancellation semantics.
