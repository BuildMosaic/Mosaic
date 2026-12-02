package org.buildmosaic.spring.product

import kotlinx.serialization.json.Json
import org.buildmosaic.example.product.ProductPage
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationTest {
  @Autowired
  lateinit var client: TestRestTemplate

  @Test
  fun productPage() {
    val member = client.getForEntity("/products/headphones-123?customer=member", String::class.java)
    assertEquals(HttpStatus.OK, member.statusCode)
    val page = Json.decodeFromString<ProductPage>(requireNotNull(member.body))
    assertEquals("179.99", page.price.amount)
    assertEquals(listOf("case-456", "stand-789"), page.recommendations.map { it.id })
    assertEquals(HttpStatus.NOT_FOUND, client.getForEntity("/products/missing", String::class.java).statusCode)
    val guest = client.getForEntity("/products/headphones-123", String::class.java)
    assertEquals(HttpStatus.OK, guest.statusCode)
    assertEquals("199.99", Json.decodeFromString<ProductPage>(requireNotNull(guest.body)).price.amount)
  }
}
