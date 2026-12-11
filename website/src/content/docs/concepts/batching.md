---
title: 'Choose a batching strategy'
description: 'Use bulk, per-key, or chunked fetching without changing consumers.'
---

All three keyed factories return a MultiTile. Callers use the same [composition API](/concepts/multitile/), regardless of how your backend fetches.

| Factory                             | Fetch block receives   | Choose it when                        |
| ----------------------------------- | ---------------------- | ------------------------------------- |
| `multiTile<K, V>`                   | `Set<K>`               | Your service accepts a bulk request   |
| `perKeyTile<K, V>`                  | One `K` per invocation | Your service fetches individual keys  |
| `chunkedMultiTile<K, V>(batchSize)` | `List<K>` per chunk    | Your bulk service limits request size |

## MultiTile or java-dataloader?

If your GraphQL server already dispatches [java-dataloader](https://github.com/graphql-java/java-dataloader) for you, keep that integration for resolver batching. [GraphQL Kotlin](https://opensource.expediagroup.com/graphql-kotlin/docs/server/data-loader/) supports registering loaders for this purpose. You can also use java-dataloader on its own if you want to control when to dispatch queued loads.

For a Kotlin REST endpoint, choose a MultiTile when you want the same request to share both keyed lookups and the other work that builds the response. [Callers submit keys](#use-a-dataloader-style-lookup) without a separate dispatch call. Mosaic starts ready work without waiting for more IDs, so overlapping calls can produce more than one batch.

In [40 untimed samples](/reference/performance/#shared-keyed-work-in-the-application), six sections requested 72 product IDs between them. Each of the 24 distinct products was fetched once per sample. Mosaic made one bulk call in 19 samples and two in 21. If you know all the IDs up front and need exactly one call, combine them before calling your bulk service, as the direct Kotlin implementation did.

## Use a bulk service

```kotlin
val ProductsTile by multiTile<String, Product?> { ids ->
  source<CatalogService>().getProducts(ids)
}
```

The fetch block returns a map. Present entries succeed, including `null` when the value type is nullable. Missing keys fail individually with `NoSuchElementException`, preserving successful siblings. A provider exception fails all unfinished keys in that invocation.

If your service returns a `List<Product>`, index the products by ID before returning from the fetch block. For example, suppose `ProductService.getProducts` takes a list of IDs and returns one product per matching ID, in any order. Each product has a unique `id: String`.

```kotlin
val ProductsByIdTile by multiTile<String, Product> { ids ->
  source<ProductService>().getProducts(ids.toList()).associateBy { it.id }
}
```

This matches products to callers even if the service returns them in reverse order. A list alone cannot tell Mosaic which key each product belongs to.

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

## Use a DataLoader-style lookup

For request-scoped keyed lookups, think of a MultiTile as a reusable loader declaration and the Mosaic as the owner of this request's cache. Reuse that declaration across callers rather than constructing a loader for each branch.

Using `ProductsTile` and the product-page example’s application Canvas:

```kotlin
import org.buildmosaic.core.injection.withMosaic
import org.buildmosaic.example.product.ProductsTile

// Inside a suspending request handler:
applicationCanvas.withMosaic {
  val selected = composeAsync(ProductsTile, listOf("headphones-123"))
  val recommendationIds = listOf("case-456", "headphones-123", "case-456")
  val recommendations = composeAsync(ProductsTile, recommendationIds)

  println(selected.getValue("headphones-123").await()?.name) // Wireless Headphones
  val names = recommendationIds.map { recommendations.getValue(it).await()?.name }
  println(names) // [Travel Case, Wireless Headphones, Travel Case]
}
```

Iterating `recommendationIds` preserves the response's order and repeated entries; the result map has one entry per distinct key.

`composeAsync` schedules work without an explicit dispatch step. With [opportunistic batching](#separate-reuse-from-batch-shape), these calls may form one or two batches depending on timing, but `ProductsTile` includes each key in at most one batch within this Mosaic. A new `withMosaic` invocation starts with a fresh cache.

Use the [MultiTile reference](/concepts/multitile/) for missing keys, retained failures, and cancellation semantics.
