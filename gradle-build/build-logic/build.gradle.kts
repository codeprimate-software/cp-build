plugins {
    `kotlin-dsl`
}

description = "Common Gradle convention plugins for Codeprimate Gradle Build"

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(libs.dokka.gradle.plugin)
    implementation(libs.dokka.javadoc.gradle.plugin)
    implementation(libs.gradle.publish.plugin)
    implementation(libs.maven.publish.plugin)
    implementation(libs.semver)
    implementation(libs.shadow.gradle.plugin)
}

tasks.test {
    useJUnitPlatform()
}
