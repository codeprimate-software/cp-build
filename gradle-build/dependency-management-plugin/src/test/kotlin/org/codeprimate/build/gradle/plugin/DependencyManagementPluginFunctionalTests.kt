package org.codeprimate.build.gradle.plugin

import org.assertj.core.api.Assertions.assertThat
import org.codeprimate.build.gradle.test.AbstractPluginTests
import org.gradle.api.plugins.JavaPlugin
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Test

/**
 * Functional Tests for [DependencyManagementPlugin].
 *
 * @author John Blum
 * @see DependencyManagementPlugin
 * @see org.junit.jupiter.api.Test
 * @since 4.0.0
 */
class DependencyManagementPluginFunctionalTests : AbstractPluginTests() {

    companion object {
        val SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_TYPE =
            io.spring.gradle.dependencymanagement.DependencyManagementPlugin::class.java
    }

    @Test
    fun dependencyManagementPluginManagesDependencies() {

        val testName = "dependency-management-plugin-manages-dependencies-test"
        val gradleProject = createGradleProject(testName)

        gradleProject
            .withDefaultSettingsGradle()
            .withDefaultGradleProperties()
            .withBuildGradle {
                formatCode("""
                    ${buildscript(true)}

                    plugins {
                        kotlin("jvm")
                        id("org.codeprimate.dependency-management-plugin")
                    }
    
                    description = "DependencyManagementPlugin Test"
    
                    extra["assertj.version"] = "4.0.0-M1"

                    ${repositories(includeMavenLocal = true)}

                    dependencies {
                        implementation("org.assertj:assertj-core")
                        implementation("com.github.ben-manes.caffeine:caffeine")
                        implementation("io.github.resilience4j:resilience4j-core")
                        implementation("org.springframework.boot:spring-boot-starter-cache")
                    }
                """.trimIndent())
            }

        val buildResult = gradleProject.dependencies()
        val buildOutput = assertBuildSuccessful(buildResult)

        assertThat(buildOutput).contains("org.jetbrains.kotlin:kotlin-stdlib:2.4.21")
        assertThat(buildOutput).contains("org.assertj:assertj-core -> 4.0.0-M1")
        assertThat(buildOutput).contains("com.github.ben-manes.caffeine:caffeine -> 3.3.1")
        assertThat(buildOutput).contains("io.github.resilience4j:resilience4j-core FAILED")
        assertThat(buildOutput).contains("org.springframework.boot:spring-boot-starter-cache -> 4.2.1")
    }

    @Test
    fun dependencyManagementPluginAppliesSpringDependencyManagementPlugin() {

        val project = ProjectBuilder.builder().build()

        project.pluginManager.apply(DependencyManagementPlugin::class.java)

        val appliedPluginTypes = project.plugins
            .map { it::class.java }
            .toSet()

        val hasJavaPlugin = appliedPluginTypes.any {
            JavaPlugin::class.java.isAssignableFrom(it)
        }

        assertThat(appliedPluginTypes).contains(DependencyManagementPlugin::class.java)
        assertThat(appliedPluginTypes).contains(SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_TYPE)
        assertThat(hasJavaPlugin).isTrue
    }
}
