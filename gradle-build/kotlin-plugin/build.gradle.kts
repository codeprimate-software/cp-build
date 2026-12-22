    plugins {
    `kotlin-dsl`
    // id("maven-publish")
    id("java-gradle-plugin")
    id("publishing-conventions")
}

description = "Codeprimate Gradle Plugin used to develop software in Kotlin."

dependencies {
    api(project(":plugins-core"))
    implementation(project(":dependency-management-plugin"))
    implementation(libs.jetbrains.kotlin.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.google.ksp.gradle.plugin)
    implementation(libs.spotless.gradle.plugin)
}

gradlePlugin {
    plugins {
        create("KotlinPlugin") {
            id = "org.codeprimate.kotlin-plugin"
            description = "Codeprimate Kotlin Gradle Plugin"
            displayName = "Codeprimate Kotlin Gradle Plugin"
            implementationClass = "org.codeprimate.build.gradle.plugin.KotlinPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
