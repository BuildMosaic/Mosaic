plugins {
  kotlin("jvm")
  id("com.google.devtools.ksp")
  id("io.micronaut.application") version "4.6.2"
}

val mosaicVersion: String by rootProject.extra

dependencies {
  implementation(project(":product-page"))
  implementation("org.buildmosaic:mosaic-core:$mosaicVersion")

  // Micronaut dependencies
  implementation("io.micronaut:micronaut-http-server-netty")
  implementation("io.micronaut:micronaut-jackson-databind")
  implementation("io.micronaut.kotlin:micronaut-kotlin-runtime")
  implementation(libs.kotlinx.serialization.json)
  implementation("org.yaml:snakeyaml")
  implementation(libs.kotlinx.coroutines.core)
  implementation("jakarta.inject:jakarta.inject-api:2.0.1")
  implementation(kotlin("reflect"))

  // Testing
  testImplementation("io.micronaut.test:micronaut-test-junit5")
  testImplementation("io.micronaut:micronaut-http-client")
  testImplementation(kotlin("test"))
}

kotlin {
  jvmToolchain(21)
}

micronaut {
  version("4.9.3")
  runtime("netty")
  testRuntime("junit5")
  processing {
    incremental(true)
    annotations("org.buildmosaic.micronaut.*")
  }
}

application {
  mainClass.set("org.buildmosaic.micronaut.product.MicronautExampleApplicationKt")
}
