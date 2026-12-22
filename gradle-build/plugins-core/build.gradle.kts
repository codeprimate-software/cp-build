plugins {
    kotlin("jvm")
}

description = "Abstract classes, Gralde API extensions and Gradle Plugins encapsulating functionality common to all Codeprimate Gradle Plugins"

dependencies {
    api(gradleApi())
}

tasks.test {
    useJUnitPlatform()
}
