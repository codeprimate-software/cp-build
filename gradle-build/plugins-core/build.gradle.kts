plugins {
    kotlin("jvm")
    id("test-conventions")
}

description = "Abstract classes, Gradle API extensions and base Gradle Plugins encapsulating functionality common to all Codeprimate Build Gradle Plugins"

dependencies {
    api(gradleApi())
    compileOnly(gradleTestKit())
    implementation(platform(libs.spring.boot.dependencies))
    implementation(libs.assertj)
    implementation(libs.semver)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.mockito.kotlin)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}
