plugins {
    `kotlin-dsl`
    // id("maven-publish")
    id("java-gradle-plugin")
    id("publishing-conventions")
    id("test-conventions")
}

description = "Codeprimate Gradle Plugin used to develop software in Kotlin."

dependencies {
    api(project(":plugins-core"))
    implementation(project(":dependency-management-plugin"))
    implementation(libs.jetbrains.kotlin.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.google.ksp.gradle.plugin)
    implementation(libs.spotless.gradle.plugin)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    website.set("https://github.com/codeprimate-software/cp-build")
    vcsUrl.set("https://github.com/codeprimate-software/cp-build.git")
    plugins {
        create("KotlinPlugin") {
            id = "org.codeprimate.kotlin-plugin"
            description = "Codeprimate Kotlin Gradle Plugin"
            displayName = "Codeprimate Kotlin Gradle Plugin"
            implementationClass = "org.codeprimate.build.gradle.plugin.KotlinPlugin"
            tags = listOf("codeprimate", "kotlin", "gradle")
        }
    }
}
