package org.buildmosaic.micronaut.product

import io.micronaut.context.annotation.Factory
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Error
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.PathVariable
import io.micronaut.http.annotation.QueryValue
import io.micronaut.runtime.Micronaut
import jakarta.inject.Singleton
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

fun main(args: Array<String>) {
  Micronaut.run(MicronautExampleApplication::class.java, *args)
}

class MicronautExampleApplication

@Factory
class MosaicConfiguration {
  @Singleton
  fun applicationCanvas(): Canvas = runBlocking { productCanvas(demoServices()) }
}

@Controller("/products")
class ProductController(private val applicationCanvas: Canvas) {
  private val json = Json { encodeDefaults = true }

  @Get("/{id}", produces = [MediaType.APPLICATION_JSON])
  suspend fun product(
    @PathVariable id: String,
    @QueryValue(defaultValue = "guest") customer: String,
  ): String {
    // Demo identity only; a real endpoint uses the authenticated customer.
    val page =
      applicationCanvas.withLayer {
        instance(ProductId, id)
        instance(CustomerId, customer)
      }.withMosaic { compose(ProductPageTile) }
    return json.encodeToString(page)
  }

  @Error(exception = ProductNotFound::class)
  fun missingProduct(cause: ProductNotFound): HttpResponse<String> =
    HttpResponse.notFound(json.encodeToString(mapOf("error" to cause.message)))
      .contentType(MediaType.APPLICATION_JSON_TYPE)

  @Error(exception = ProductLookupFailed::class)
  fun failedLookup(): HttpResponse<String> =
    HttpResponse.status<String>(HttpStatus.BAD_GATEWAY)
      .contentType(MediaType.APPLICATION_JSON_TYPE)
      .body(json.encodeToString(mapOf("error" to "A required product lookup failed")))
}
