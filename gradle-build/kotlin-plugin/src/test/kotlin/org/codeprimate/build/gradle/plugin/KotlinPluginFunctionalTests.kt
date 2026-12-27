/*
 * Copyright 2011-Present Author or Authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.codeprimate.build.gradle.plugin

import java.io.File
import org.assertj.core.api.Assertions.assertThat
import org.codeprimate.build.gradle.test.AbstractPluginTests
import org.junit.jupiter.api.Test

/**
 * Functional Tests for [KotlinPlugin].
 *
 * @author John Blum
 * @see KotlinPlugin
 * @see org.junit.jupiter.api.Test
 * @since 4.0.0
 */
class KotlinPluginFunctionalTests : AbstractPluginTests() {

    @Test
    fun appliedKotlinPluginBuildsAndRunsKotlinApplication() {

        val testName = "kotlin-plugin-test"

        val gradleProject = createGradleProject(testName)
            .withDefaultSettingsGradle()
            .withDefaultGradleProperties()
            .withBuildGradle {
                formatCode("""
                    ${buildscript(true)}

                    plugins {
                        id("org.codeprimate.kotlin-plugin")
                        application               
                    }

                    ${repositories(includeMavenLocal = true)}

                    dependencies {
                        implementation("org.springframework.boot:spring-boot-starter")
                    }

                    application {
                        mainClass = "com.example.HelloUserKt"
                    }
                """.trimIndent())
            }

        createKotlinApplication(gradleProject, "HelloUser.kt") {
            formatCode("""
                package com.example
    
                class HelloUser
                
                fun main(args: Array<String>) {
                    val username = System.getProperty("user.name")
                    println("Hello ${'$'}username")
                }
            """.trimIndent())
        }


        val buildResult = gradleProject.run()
        val buildOutput = assertBuildSuccessful(buildResult)
        val username = System.getProperty("user.name")

        assertThat(buildOutput).isNotEmpty
        assertThat(buildOutput).contains("Hello $username")
    }

    @Test
    fun kotlinPluginAppliesExpectedPlugins() {

        val project = newProject()

        project.withProperties(gradleProperties())
        project.pluginManager.apply(KotlinPlugin::class.java)

        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.JETBRAINS_KOTLIN_JVM_PLUGIN_ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.JETBRAINS_KOTLIN_KAPT_PLUGIN_ID)).isFalse
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.GOOGLE_KSP_PLUGIN_ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(DependencyManagementPlugin.ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.DETEKT_PLUGIN_ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.JACOCO_PLUGIN_ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.JVM_TEST_SUITE_PLUGIN_ID)).isTrue
        assertThat(project.pluginManager.hasPlugin(KotlinPlugin.SPOTLESS_PLUGIN_ID)).isTrue
    }

    @Test
    fun kotlinPluginManagesDependencies() {

        val testName = "kotlin-plugin-dependency-management-test"

        val gradleProject = createGradleProject(testName)
            .withDefaultSettingsGradle()
            .withDefaultGradleProperties()
            .withBuildGradle {
                formatCode("""
                    ${buildscript(true)}

                    plugins {
                        id("org.codeprimate.kotlin-plugin")
                    }

                    ${repositories(includeMavenLocal = true)}

                    dependencies {
                        implementation("org.ehcache:ehcache")
                        implementation("org.jetbrains.kotlinx:kotlinx-io-core")
                        implementation("org.springframework.boot:spring-boot-starter")
                    }
                """.trimIndent())
            }

        val buildResult = gradleProject.dependencies("compileClasspath")
        val buildOutput = assertBuildSuccessful(buildResult)

        assertThat(buildOutput).isNotEmpty
        assertThat(buildOutput).contains("org.ehcache:ehcache -> 3.12.0")
        assertThat(buildOutput).contains("org.jetbrains.kotlinx:kotlinx-io-core -> 0.9.3")
        assertThat(buildOutput).contains("org.springframework.boot:spring-boot-starter -> 4.2.1")
    }

    private fun createKotlinApplication(
        gradleProject: GradleProject,
        sourceFilename: String,
        sourceCode: () -> String,
    ): GradleProject {

        val sourceDirectory = File(gradleProject.getProjectDirectory(), "src/main/kotlin")

        assertThat(sourceDirectory.isDirectory || sourceDirectory.mkdirs())
            .describedAs("Source directory [$sourceDirectory] was not resolved")
            .isTrue

        val packageDirectory = File(sourceDirectory, "com/example/HelloUser")

        assertThat(packageDirectory.isDirectory || packageDirectory.mkdirs())
            .describedAs("Package [$sourceDirectory] was not resolved")
            .isTrue

        val sourceFile = File(packageDirectory, sourceFilename)

        assertThat(sourceFile.isFile || sourceFile.createNewFile())
            .describedAs("Failed to resolve source file [$sourceFile]")
            .isTrue

        sourceFile.writeText(sourceCode())

        assertThat(sourceFile).isFile

        return gradleProject
    }
}
