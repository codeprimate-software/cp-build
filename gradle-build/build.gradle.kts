plugins {
    `base`
}

description = "Root project for Codeprimate Build Gradle Plugins"

allprojects {
    group = "org.codeprimate.build.gradle"
}

subprojects {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}
