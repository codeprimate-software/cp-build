plugins {
    kotlin("jvm")
}

description = "Abstract classes, Gradle API extensions and base Gradle Plugins encapsulating functionality common to all Codeprimate Build Gradle Plugins"

dependencies {
    api(gradleApi())
}

tasks.test {
    useJUnitPlatform()
}
