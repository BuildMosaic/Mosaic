rootProject.name = "examples"

dependencyResolutionManagement {
  versionCatalogs {
    create("libs") {
      from(files("../gradle/libs.versions.toml"))
    }
  }
}

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
  }
}

include("spring-example")
include("micronaut-example")
includeBuild("..")

include("product-page")
include("product-page-example")
