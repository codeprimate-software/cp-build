plugins {
    kotlin("jvm")
}

description = "Abstract classes, Gradle API extensions and base Gradle Plugins encapsulating functionality common to all Codeprimate Build Gradle Plugins"

dependencies {
    api(gradleApi())
    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.mockito.kotlin)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}
