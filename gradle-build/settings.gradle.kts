pluginManagement {

    val kotlinVersion = settings.extra.get("kotlin.version") as String

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }

    plugins {
        kotlin("jvm") version kotlinVersion
    }
}

include(":dependency-management-plugin")

include("plugins-core")