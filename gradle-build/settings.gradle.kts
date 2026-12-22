rootProject.name = "Codeprimate Gradle Build"

pluginManagement {

    val kotlinVersion = settings.extra.get("kotlin.version") as String

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }

    includeBuild("build-logic")

    plugins {
        kotlin("jvm") version kotlinVersion
    }
}

include(":plugins-core")
include(":dependency-management-plugin")
include(":kotlin-plugin")
