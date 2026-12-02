# Build a product page with Mosaic

A product page needs more than a catalog lookup. The shopper needs a price, a delivery estimate, reviews, and recommendations with prices of their own. This example shows how to build that response in Kotlin: start independent work together, let each section ask for what it needs, and share lookups within the request.

## Try it

From the repository root, start the Ktor server. The example uses a Java 21 toolchain and local fixtures, so there are no external services to set up.

```sh
./gradlew -p examples :product-page-example:run
```

In another terminal:

```sh
curl 'http://localhost:8081/products/headphones-123?customer=member'
```

The headphones cost $179.99 for a member and $199.99 if you leave off `?customer=member`. The query parameter just picks a demo shopper; a real app would use the signed-in customer.

## Start with the response

Open [`ProductPageTiles.kt`](src/main/kotlin/org/buildmosaic/example/product/ProductPageTiles.kt). The first Tile, `ProductPageTile`, describes the five pieces of the response. It starts them with `composeAsync` before awaiting them. Reviews can load while pricing waits for the customer lookup. Delivery and recommendations use that same customer result for the shopper’s location.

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

If the same ID comes up twice, Mosaic shares the offer work within that request, even if the first lookup is still running. Different IDs can be fetched together: once the ranked recommendation IDs arrive, the cards ask for all their offers at once. That doesn't require the main product lookup to wait for recommendations.

[`Application.kt`](src/main/kotlin/org/buildmosaic/example/product/Application.kt) shows how Ktor supplies the product and customer IDs and creates a fresh Mosaic for each request.

## Test it

[`ProductTileTest.kt`](src/test/kotlin/org/buildmosaic/example/product/ProductTileTest.kt) shows how to test a Tile with `mosaic-test`. [`ProductPageTest.kt`](src/test/kotlin/org/buildmosaic/example/product/ProductPageTest.kt) exercises the endpoint, including what happens when the same product appears in more than one section.

```sh
./gradlew -p examples :product-page-example:test
```
