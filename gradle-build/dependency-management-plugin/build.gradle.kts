plugins {
    kotlin("jvm")
    // id("maven-publish")
    id("java-gradle-plugin")
    id("publishing-conventions")
    id("test-conventions")
    alias(libs.plugins.spring.boot.gradle.plugin) apply false
}

description = "Codeprimate Dependency Management Plugin"

dependencies {
    api(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    implementation(project(":plugins-core"))
    implementation(libs.spring.boot.gradle.plugin)
    implementation(libs.spring.dependency.management.plugin)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    website.set("https://github.com/codeprimate-software/cp-build")
    vcsUrl.set("https://github.com/codeprimate-software/cp-build.git")
    plugins {
        create("dependencyManagementPlugin") {
            id = "org.codeprimate.dependency-management-plugin"
            displayName = "Codeprimate DependencyManagementPlugin"
            description = "Codeprimate Dependency Management Plugin"
            implementationClass = "org.codeprimate.build.gradle.plugin.DependencyManagementPlugin"
            tags = listOf("codeprimate", "dependency-management")
        }
    }
}
