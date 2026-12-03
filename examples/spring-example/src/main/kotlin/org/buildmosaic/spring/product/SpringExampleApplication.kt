package org.buildmosaic.spring.product

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.buildmosaic.core.injection.Canvas
import org.buildmosaic.core.injection.withMosaic
import org.buildmosaic.example.product.CustomerId
import org.buildmosaic.example.product.ProductId
import org.buildmosaic.example.product.ProductLookupFailed
import org.buildmosaic.example.product.ProductNotFound
import org.buildmosaic.example.product.ProductPageTile
import org.buildmosaic.example.product.demoServices
import org.buildmosaic.example.product.productCanvas
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
class SpringExampleApplication {
  @Bean
  fun applicationCanvas(): Canvas = runBlocking { productCanvas(demoServices()) }
}

@Suppress("SpreadOperator")
fun main(args: Array<String>) {
  runApplication<SpringExampleApplication>(*args)
}

@RestController
class ProductController(private val applicationCanvas: Canvas) {
  private val json = Json { encodeDefaults = true }

  @GetMapping("/products/{id}", produces = [MediaType.APPLICATION_JSON_VALUE])
  suspend fun product(
    @PathVariable("id") id: String,
    @RequestParam(name = "customer", defaultValue = "guest") customer: String,
  ): String {
    // Demo identity only; a real endpoint uses the authenticated customer.
    val page =
      applicationCanvas.withLayer {
        instance(ProductId, id)
        instance(CustomerId, customer)
      }.withMosaic { compose(ProductPageTile) }
    return json.encodeToString(page)
  }

  @ExceptionHandler(ProductNotFound::class)
  fun missingProduct(cause: ProductNotFound): ResponseEntity<String> =
    ResponseEntity.status(HttpStatus.NOT_FOUND)
      .contentType(MediaType.APPLICATION_JSON)
      .body(json.encodeToString(mapOf("error" to cause.message)))

  @ExceptionHandler(ProductLookupFailed::class)
  fun failedLookup(): ResponseEntity<String> =
    ResponseEntity.status(HttpStatus.BAD_GATEWAY)
      .contentType(MediaType.APPLICATION_JSON)
      .body(json.encodeToString(mapOf("error" to "A required product lookup failed")))
}
