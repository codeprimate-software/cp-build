rootProject.name = "buildSrc"

pluginManagement {

    val gradleProperties = java.util.Properties()

    File("${rootDir}/../gradle.properties").inputStream().use {
        gradleProperties.load(it)
    }

    val kotlinVersion = gradleProperties.getProperty("kotlin.version")

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }

    plugins {
        kotlin("jvm") version kotlinVersion
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("${rootDir}/../gradle/libs.versions.toml"))
        }
    }
}
