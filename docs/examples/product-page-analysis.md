# Mosaic dependency graph

## Local contract overview

Structure from the local summary and referenced selected dependency contracts. No verification is implied.

Legend: Tile and MultiTile are work units; Canvas layers contain bindings. Arrows show composition, calls, Canvas use, and requirements. Possible override arrows show selected dispatch candidates, not executed paths. Unknown nodes mark unresolved contracts or facts.

```mermaid
flowchart LR
  n0["Canvas: org.buildmosaic.example.product.productCanvas(org.buildmosaic.example.product.ProductServices)"]
  n1["Tile: org.buildmosaic.example.product.AvailabilityTile"]
  n2["Compose: org.buildmosaic.example.product.AvailabilityTile:value:45 (COMPOSE)"]
  n3["REQUIRED lookup: org.buildmosaic.example.product.DeliveryService"]
  n4["REQUIRED lookup: kotlin.String [productId]"]
  n5["Virtual call: org.buildmosaic.example.product.DeliveryService.getAvailability(kotlin.String,kotlin.String)"]
  n6["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.DeliveryService.getAvailability(kotlin.String,kotlin.String)"]
  n7["Tile: org.buildmosaic.example.product.CustomerTile"]
  n8["REQUIRED lookup: org.buildmosaic.example.product.CustomerService"]
  n9["REQUIRED lookup: kotlin.String [customerId]"]
  n10["Virtual call: org.buildmosaic.example.product.CustomerService.getCustomer(kotlin.String)"]
  n11["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.CustomerService.getCustomer(kotlin.String)"]
  n12["MultiTile: org.buildmosaic.example.product.PricesTile"]
  n13["Compose: org.buildmosaic.example.product.PricesTile:value:33 (COMPOSE)"]
  n14["REQUIRED lookup: org.buildmosaic.example.product.PricingService"]
  n15["Virtual call: org.buildmosaic.example.product.PricingService.getPrices(kotlin.collections.Set,kotlin.Boolean)"]
  n16["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.PricingService.getPrices(kotlin.collections.Set,kotlin.Boolean)"]
  n17["MultiTile: org.buildmosaic.example.product.ProductOffersTile"]
  n18["Compose: org.buildmosaic.example.product.ProductOffersTile:value:39 (COMPOSE_ASYNC / UNKNOWN)"]
  n19["Compose: org.buildmosaic.example.product.ProductOffersTile:value:41 (COMPOSE_ASYNC / UNKNOWN)"]
  n20["Unknown: External inline capability helper kotlin.collections.associateWith(kotlin.collections.Iterable,kotlin.Function1) has no pre-inline body"]
  n21["Tile: org.buildmosaic.example.product.ProductPageTile"]
  n22["Compose: org.buildmosaic.example.product.ProductPageTile:value:11 (COMPOSE_ASYNC)"]
  n23["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n24["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n25["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n26["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n27["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n28["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n29["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n30["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n31["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n32["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n33["Compose: org.buildmosaic.example.product.ProductPageTile:value:2 (COMPOSE_ASYNC)"]
  n34["REQUIRED lookup: kotlin.String [productId]"]
  n35["Compose: org.buildmosaic.example.product.ProductPageTile:value:5 (COMPOSE_ASYNC / KNOWN_NON_EMPTY)"]
  n36["Compose: org.buildmosaic.example.product.ProductPageTile:value:7 (COMPOSE_ASYNC)"]
  n37["Compose: org.buildmosaic.example.product.ProductPageTile:value:9 (COMPOSE_ASYNC)"]
  n38["MultiTile: org.buildmosaic.example.product.ProductsTile"]
  n39["REQUIRED lookup: org.buildmosaic.example.product.CatalogService"]
  n40["Virtual call: org.buildmosaic.example.product.CatalogService.getProducts(kotlin.collections.Set)"]
  n41["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.CatalogService.getProducts(kotlin.collections.Set)"]
  n42["Tile: org.buildmosaic.example.product.RecommendationIdsTile"]
  n43["Compose: org.buildmosaic.example.product.RecommendationIdsTile:value:56 (COMPOSE_ASYNC)"]
  n44["Compose: org.buildmosaic.example.product.RecommendationIdsTile:value:58 (COMPOSE_ASYNC)"]
  n45["REQUIRED lookup: org.buildmosaic.example.product.RecommendationService"]
  n46["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n47["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n48["Virtual call: kotlinx.coroutines.Deferred.await()"]
  n49["Unknown dispatch: Virtual receiver unresolved at kotlinx.coroutines.Deferred.await()"]
  n50["Virtual call: org.buildmosaic.example.product.RecommendationService.getRecommendations(org.buildmosaic.example.product.Product,kotlin.String)"]
  n51["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.RecommendationService.getRecommendations(org.buildmosaic.example.product.Product,kotlin.String)"]
  n52["Tile: org.buildmosaic.example.product.RecommendationsTile"]
  n53["Compose: org.buildmosaic.example.product.RecommendationsTile:value:66 (COMPOSE)"]
  n54["Compose: org.buildmosaic.example.product.RecommendationsTile:value:68 (COMPOSE_ASYNC / UNKNOWN)"]
  n55["Unknown: External inline capability helper kotlin.collections.map(kotlin.collections.Iterable,kotlin.Function1) has no pre-inline body"]
  n56["Tile: org.buildmosaic.example.product.ReviewsTile"]
  n57["REQUIRED lookup: org.buildmosaic.example.product.ReviewService"]
  n58["REQUIRED lookup: kotlin.String [productId]"]
  n59["Virtual call: org.buildmosaic.example.product.ReviewService.getReviews(kotlin.String)"]
  n60["Unknown dispatch: Virtual receiver unresolved at org.buildmosaic.example.product.ReviewService.getReviews(kotlin.String)"]
  n61["Tile: org.buildmosaic.example.product.SelectedProductTile"]
  n62["REQUIRED lookup: kotlin.String [productId]"]
  n63["Compose: org.buildmosaic.example.product.SelectedProductTile:value:29 (COMPOSE / KNOWN_NON_EMPTY)"]
  n64["Unknown: Unsupported control flow with Mosaic capabilities"]
  n65["Canvas value: org.buildmosaic.example.product.AvailabilityTile:value:43"]
  n66["Canvas value: org.buildmosaic.example.product.CustomerTile:value:19"]
  n67["Canvas value: org.buildmosaic.example.product.PricesTile:value:31"]
  n68["Canvas value: org.buildmosaic.example.product.ProductOffersTile:value:37"]
  n69["Canvas value: org.buildmosaic.example.product.ProductPageTile:value:0"]
  n70["Canvas value: org.buildmosaic.example.product.ProductsTile:value:23"]
  n71["Canvas value: org.buildmosaic.example.product.RecommendationIdsTile:value:54"]
  n72["Canvas value: org.buildmosaic.example.product.RecommendationsTile:value:64"]
  n73["Canvas value: org.buildmosaic.example.product.ReviewsTile:value:50"]
  n74["Canvas value: org.buildmosaic.example.product.SelectedProductTile:value:26"]
  n75["Canvas value: org.buildmosaic.example.product.productCanvas(org.buildmosaic.example.product.ProductServices):value:47"]
  n76["Canvas layer: org.buildmosaic.example.product.productCanvas(org.buildmosaic.example.product.ProductServices):value:47"]
  n77["Binding: org.buildmosaic.example.product.CatalogService"]
  n78["Binding: org.buildmosaic.example.product.CustomerService"]
  n79["Binding: org.buildmosaic.example.product.PricingService"]
  n80["Binding: org.buildmosaic.example.product.DeliveryService"]
  n81["Binding: org.buildmosaic.example.product.ReviewService"]
  n82["Binding: org.buildmosaic.example.product.RecommendationService"]
  n0 -->|"construct Canvas"| n75
  n0 -->|"result"| n75
  n1 -->|"compose"| n2
  n1 -->|"requires"| n3
  n1 -->|"requires"| n4
  n1 -->|"call"| n5
  n1 -->|"construct Canvas"| n65
  n2 -->|"Tile"| n7
  n2 -->|"Canvas"| n65
  n3 -->|"Canvas"| n65
  n4 -->|"Canvas"| n65
  n5 -->|"unresolved"| n6
  n7 -->|"requires"| n8
  n7 -->|"requires"| n9
  n7 -->|"call"| n10
  n7 -->|"construct Canvas"| n66
  n8 -->|"Canvas"| n66
  n9 -->|"Canvas"| n66
  n10 -->|"unresolved"| n11
  n12 -->|"compose"| n13
  n12 -->|"requires"| n14
  n12 -->|"call"| n15
  n12 -->|"construct Canvas"| n67
  n13 -->|"Tile"| n7
  n13 -->|"Canvas"| n67
  n14 -->|"Canvas"| n67
  n15 -->|"unresolved"| n16
  n17 -->|"compose"| n18
  n17 -->|"compose"| n19
  n17 -->|"unknown"| n20
  n17 -->|"construct Canvas"| n68
  n18 -->|"Tile"| n38
  n18 -->|"Canvas"| n68
  n19 -->|"Tile"| n12
  n19 -->|"Canvas"| n68
  n21 -->|"compose"| n22
  n21 -->|"call"| n23
  n21 -->|"call"| n25
  n21 -->|"call"| n27
  n21 -->|"call"| n29
  n21 -->|"call"| n31
  n21 -->|"compose"| n33
  n21 -->|"requires"| n34
  n21 -->|"compose"| n35
  n21 -->|"compose"| n36
  n21 -->|"compose"| n37
  n21 -->|"construct Canvas"| n69
  n22 -->|"Tile"| n52
  n22 -->|"Canvas"| n69
  n23 -->|"unresolved"| n24
  n25 -->|"unresolved"| n26
  n27 -->|"unresolved"| n28
  n29 -->|"unresolved"| n30
  n31 -->|"unresolved"| n32
  n33 -->|"Tile"| n61
  n33 -->|"Canvas"| n69
  n34 -->|"Canvas"| n69
  n35 -->|"Tile"| n17
  n35 -->|"Canvas"| n69
  n36 -->|"Tile"| n1
  n36 -->|"Canvas"| n69
  n37 -->|"Tile"| n56
  n37 -->|"Canvas"| n69
  n38 -->|"requires"| n39
  n38 -->|"call"| n40
  n38 -->|"construct Canvas"| n70
  n39 -->|"Canvas"| n70
  n40 -->|"unresolved"| n41
  n42 -->|"compose"| n43
  n42 -->|"compose"| n44
  n42 -->|"requires"| n45
  n42 -->|"call"| n46
  n42 -->|"call"| n48
  n42 -->|"call"| n50
  n42 -->|"construct Canvas"| n71
  n43 -->|"Tile"| n61
  n43 -->|"Canvas"| n71
  n44 -->|"Tile"| n7
  n44 -->|"Canvas"| n71
  n45 -->|"Canvas"| n71
  n46 -->|"unresolved"| n47
  n48 -->|"unresolved"| n49
  n50 -->|"unresolved"| n51
  n52 -->|"compose"| n53
  n52 -->|"compose"| n54
  n52 -->|"unknown"| n55
  n52 -->|"construct Canvas"| n72
  n53 -->|"Tile"| n42
  n53 -->|"Canvas"| n72
  n54 -->|"Tile"| n17
  n54 -->|"Canvas"| n72
  n56 -->|"requires"| n57
  n56 -->|"requires"| n58
  n56 -->|"call"| n59
  n56 -->|"construct Canvas"| n73
  n57 -->|"Canvas"| n73
  n58 -->|"Canvas"| n73
  n59 -->|"unresolved"| n60
  n61 -->|"requires"| n62
  n61 -->|"compose"| n63
  n61 -->|"unknown"| n64
  n61 -->|"construct Canvas"| n74
  n62 -->|"Canvas"| n74
  n63 -->|"Tile"| n38
  n63 -->|"Canvas"| n74
  n75 -->|"value"| n76
  n76 -->|"provides"| n77
  n76 -->|"provides"| n78
  n76 -->|"provides"| n79
  n76 -->|"provides"| n80
  n76 -->|"provides"| n81
  n76 -->|"provides"| n82
```
