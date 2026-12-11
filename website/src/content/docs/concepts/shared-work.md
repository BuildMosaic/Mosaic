---
title: 'Request-scoped caching and shared work in Kotlin'
description: 'Reuse in-flight work and completed results within one Mosaic request, with stable Tile identity and keyed MultiTile caching.'
---

To fetch a customer once across several Kotlin response fields, create one Mosaic per HTTP request and reuse the same `CustomerTile` instance. Fields that ask while the lookup runs share the work. Fields that ask later get the saved result, even if the lookup failed.

## When is in-flight deduplication enough?

If you only need to prevent simultaneous calls for the same key, a [singleflight](https://pkg.go.dev/golang.org/x/sync/singleflight) approach can drop the entry when the call finishes. A later caller may then start another lookup.

For a product page, suppose pricing starts the lookup, delivery asks while it runs, and recommendations ask after it finishes.

| Approach                                                                                      | Customer lookups | Who coordinates reuse?                                        |
| --------------------------------------------------------------------------------------------- | ---------------- | ------------------------------------------------------------- |
| In-flight deduplication only                                                                  | 2                | The first two callers overlap. The third starts a new lookup. |
| [One shared Kotlin `Deferred`](/guides/kotlin-api-aggregation/#compare-with-plain-coroutines) | 1                | The caller passes the same handle to all three consumers.     |
| One Mosaic and one `CustomerTile`                                                             | 1                | Each consumer composes the Tile independently.                |

Keep the shared `Deferred` when all three consumers are easy to wire together. Use a Tile when consumers live in separate branches and each needs to declare its own dependencies. A new `withMosaic` block starts fresh, even for the same customer ID.

## Share a Mosaic at the request boundary

In the [product-page example](/guides/kotlin-api-aggregation/#share-dependencies-across-branches), pricing, delivery, and recommendation lookup all need the same customer. Create one Mosaic for the entire response:

```kotlin
val page = applicationCanvas.withLayer {
  instance(ProductId, productId)
  instance(CustomerId, customerId)
}.withMosaic { compose(ProductPageTile) }
```

This excerpt belongs in a suspending handler, with the example's declarations and `org.buildmosaic.core.injection.withMosaic` imported. One branch may start `CustomerTile` before another reaches it. All three share its producer and value.

`withMosaic` inherits the request coroutine's dispatcher and context. Producers are children of its Job and supervised from one another. Request cancellation cancels unfinished work. Normal or exceptional block exit cancels unfinished speculative work and waits for producer and attached-child cleanup.

The `Deferred` returned by `composeAsync` represents Mosaic-owned shared work. Await it freely. To stop waiting, cancel your own coroutine or wait operation rather than cancelling that shared Deferred; other consumers may still need it.

Libraries can keep Canvas out of a handler API:

```kotlin
suspend fun handler(mosaic: Mosaic): ProductPage = mosaic.compose(ProductPageTile)

// At the request boundary:
val page = requestCanvas.withMosaic { handler(this) }
```

`Canvas.withMosaic` is the supported execution boundary. Keep the complete handler call inside its block.

Calling `withMosaic` twice on that Canvas executes the work separately. Use one invocation per request to keep request input and reuse scoped correctly.

## Identity is not a name or source body

| Declaration                                       | Shares the original Tile's cache identity?  |
| ------------------------------------------------- | ------------------------------------------- |
| `val Alias = CustomerTile`                        | Yes: the same instance                      |
| `val Alias by CustomerTile`                       | Yes: the same instance; first name retained |
| Another `singleTile { ... }` with equivalent code | No: a new Tile instance                     |
| The same Tile used in another Mosaic              | No: a separate Mosaic cache                 |

Each `Canvas.withMosaic` invocation creates a fresh Mosaic and cache; sharing a Canvas does not share Tile results across Mosaics.

Declare shared Tiles as stable `val`s. Constructing a Tile inside each caller prevents those callers from sharing it, even if the code is identical.

## Keyed reuse

MultiTile adds key equality to its instance identity. Requests for `A, B` followed by `B, C` reuse `B`; only uncached keys enter its fetch block. Pending new keys can coalesce before a batch starts, while a started batch is fixed. This is separate from the guarantee that equal keys share their work.

See [MultiTile](/concepts/multitile/) and [batching strategies](/concepts/batching/).

## Failures are retained too

A repeated composition in the same Mosaic sees its retained failed result. Repeating `compose` is not a retry policy. Keep deliberate retry/recovery logic in your service boundary or Tile, and test the intended behavior with [failed dependency Tiles](/guides/testing/#verify-exception-propagation).

## Property names

Use `by` to bind a property name to a reusable Tile. All four factories support this syntax:

```kotlin
val CustomerTile by singleTile { source<CustomerService>().getCustomer(source(CustomerId)) }
val Products by multiTile<String, Product?> { ids -> source<CatalogService>().getProducts(ids) }
val PerKey by perKeyTile<String, Product?> { id -> source<CatalogService>().getProducts(setOf(id)).getValue(id) }
val Chunked by chunkedMultiTile<String, Product?>(50) { ids -> source<CatalogService>().getProducts(ids.toSet()) }
```

`CustomerTile.name` is `"CustomerTile"`. Top-level, member, and local delegated properties bind a name and return the same Tile instance on every read.

The first delegated name is retained: `val Alias by CustomerTile` shares the same instance and keeps the name `"CustomerTile"`. An ordinary alias using `=` also shares its instance and name. Names are read-only labels for diagnostics and tracing; they are not unique identifiers and do not change caching or equality. The [OpenTelemetry adapter](/guides/tracing/) uses them as span names.

A Tile created with `val CustomerTile = singleTile { ... }` has `name == null` until it is used as a delegate. The optional compiler plugin does not assign runtime names. For analysis of delegated declarations, see the [compiler's supported boundaries](https://github.com/BuildMosaic/Mosaic/blob/main/mosaic-compiler-plugin/README.md#extraction-guarantees).
