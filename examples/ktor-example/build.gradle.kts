plugins {
  kotlin("jvm")
  application
}

val mosaicVersion = rootProject.extra["mosaicVersion"] as String
val ktorVersion = "2.3.12"

dependencies {
  implementation(project(":product-page"))
  implementation("org.buildmosaic:mosaic-core:$mosaicVersion")
  implementation("io.ktor:ktor-server-netty:$ktorVersion")
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.kotlinx.coroutines.core)
  testImplementation("io.ktor:ktor-server-test-host:$ktorVersion")
  testImplementation(kotlin("test"))
  testImplementation("org.buildmosaic:mosaic-test:$mosaicVersion")
  testImplementation(libs.kotlinx.coroutines.test)
}

kotlin {
  jvmToolchain(21)
}

tasks.withType<Test> {
  useJUnitPlatform()
}

application {
  mainClass.set("org.buildmosaic.example.product.ApplicationKt")
}
