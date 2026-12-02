package org.buildmosaic.example.product

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.buildmosaic.core.injection.canvas
import org.buildmosaic.core.injection.withMosaic

fun main() {
  embeddedServer(Netty, port = 8081, host = "127.0.0.1") { productPageModule() }.start(wait = true)
}

fun Application.productPageModule(services: ProductServices = demoServices()) {
  val json = Json { encodeDefaults = true }
  val applicationCanvas =
    runBlocking {
      canvas {
        instance(services.catalog)
        instance(services.customers)
        instance(services.pricing)
        instance(services.delivery)
        instance(services.reviews)
        instance(services.recommendations)
      }
    }
  routing {
    get("/products/{id}") {
      // Demo identity only. A real BFF obtains this from its authenticated principal.
      val customerId = call.request.queryParameters["customer"] ?: "guest"
      val (status, body) =
        try {
          val page =
            applicationCanvas.withLayer {
              instance(ProductId, requireNotNull(call.parameters["id"]))
              instance(CustomerId, customerId)
            }.withMosaic { compose(ProductPageTile) }
          HttpStatusCode.OK to json.encodeToString(page)
        } catch (cause: ProductNotFound) {
          HttpStatusCode.NotFound to json.encodeToString(mapOf("error" to cause.message))
        } catch (_: ProductLookupFailed) {
          HttpStatusCode.BadGateway to json.encodeToString(mapOf("error" to "A required product lookup failed"))
        }
      call.respondText(body, ContentType.Application.Json, status)
    }
  }
}
