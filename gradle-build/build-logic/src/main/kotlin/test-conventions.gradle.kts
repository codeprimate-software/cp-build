// Conventions for all Codeprimate Build Gradle Plugin tests

plugins {
    java
}

tasks.test {
    systemProperties(mapOf(
        "java.awt.headless" to "true",
        "jvmToolchainVersion" to "${project.extra["jvm-toolchain.version"]}",
        "kotlinVersion" to "${project.extra["kotlin.version"]}",
        "version" to project.version,
    ))
    useJUnitPlatform()
}
