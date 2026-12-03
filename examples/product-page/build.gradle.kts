plugins {
  kotlin("jvm")
  kotlin("plugin.serialization") version "2.4.21"
}

val mosaicVersion: String by rootProject.extra

dependencies {
  implementation("org.buildmosaic:mosaic-core:$mosaicVersion")
  implementation(libs.kotlinx.serialization.json)
}

kotlin {
  jvmToolchain(21)
}
