package org.buildmosaic.micronaut.product

import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import kotlinx.serialization.json.Json
import org.buildmosaic.example.product.ProductPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@MicronautTest
class ApplicationTest {
  @Inject
  @field:Client("/")
  lateinit var client: HttpClient

  @Test
  fun productPage() {
    val http = client.toBlocking()
    val member = http.exchange(HttpRequest.GET<Any>("/products/headphones-123?customer=member"), String::class.java)
    assertEquals(HttpStatus.OK, member.status)
    val page = Json.decodeFromString<ProductPage>(requireNotNull(member.body()))
    assertEquals("179.99", page.price.amount)
    assertEquals(listOf("case-456", "stand-789"), page.recommendations.map { it.id })
    val missing =
      assertFailsWith<HttpClientResponseException> {
        http.exchange(HttpRequest.GET<Any>("/products/missing"), String::class.java)
      }
    assertEquals(HttpStatus.NOT_FOUND, missing.status)
    val guest = http.exchange(HttpRequest.GET<Any>("/products/headphones-123"), String::class.java)
    assertEquals(HttpStatus.OK, guest.status)
    assertEquals("199.99", Json.decodeFromString<ProductPage>(requireNotNull(guest.body())).price.amount)
  }
}
