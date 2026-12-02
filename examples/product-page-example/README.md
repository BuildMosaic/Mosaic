# A product-page API with Ktor and Mosaic

A product page needs more than a catalog lookup. The shopper needs a price, a delivery estimate, reviews, and recommendations with prices of their own. This Kotlin backend-for-frontend (BFF) uses Mosaic to combine data from several services. Independent lookups run concurrently, and sections share work when they need the same data.

## Try it

From the repository root, start the Ktor server. The example uses a Java 21 toolchain and local fixtures, so there are no external services to set up.

```sh
./gradlew -p examples :product-page-example:run
```

In another terminal:

```sh
curl 'http://localhost:8081/products/headphones-123?customer=member'
```

The response shows the member price of $179.99. To see the $199.99 guest price, run the same request without the query parameter. A real app would get the customer’s identity from the signed-in session.

## Start with the response

Open [`ProductPageTiles.kt`](../product-page/src/main/kotlin/org/buildmosaic/example/product/ProductPageTiles.kt). The first Tile, `ProductPageTile`, describes the five pieces of the response. It starts them with `composeAsync` before awaiting them. Reviews can load while pricing waits for the customer lookup. Delivery and recommendations use that same customer result for the shopper’s location.

## Reuse the work behind each section

The main price and the recommendation cards both use `ProductOffersTile`. Given a product ID, it pairs catalog details with a price for the current customer.

```mermaid
flowchart TD
    page["Product page"] --> price["Main product price"]
    page --> cards["Recommendation cards"]
    price --> offer["Product offer, keyed by ID"]
    cards --> offer
    offer --> catalog["Catalog lookup"]
    offer --> pricing["Customer-aware pricing"]
```

If the same ID comes up twice, Mosaic shares the offer work within that request, even if the first lookup is still running. Mosaic can batch lookups for different IDs: once the ranked recommendation IDs arrive, the cards ask for all their offers at once. That doesn't require the main product lookup to wait for recommendations.

[`Application.kt`](src/main/kotlin/org/buildmosaic/example/product/Application.kt) shows how Ktor supplies the product and customer IDs and creates a fresh Mosaic for each request.

The [Spring Boot](../spring-example) and [Micronaut](../micronaut-example) versions use the same product-page composition and fixtures.

## Test it

[`ProductTileTest.kt`](src/test/kotlin/org/buildmosaic/example/product/ProductTileTest.kt) shows how to test a Tile with `mosaic-test`. [`ProductPageTest.kt`](src/test/kotlin/org/buildmosaic/example/product/ProductPageTest.kt) exercises the endpoint, including what happens when the same product appears in more than one section.

```sh
./gradlew -p examples :product-page-example:test
```
