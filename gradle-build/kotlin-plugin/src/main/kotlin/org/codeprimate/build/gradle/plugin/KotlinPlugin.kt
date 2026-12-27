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

import org.codeprimate.build.gradle.api.AbstractBasePlugin
import org.codeprimate.build.gradle.api.logDebug
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.plugins.JvmTestSuitePlugin
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.kotlinExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Gradle [Plugin] applying common conventions for developing software applications in Kotlin.
 *
 * @author John Blum
 * @see AbstractBasePlugin
 * @see JavaPlugin
 * @since 4.0.0
 */
@Suppress("unused")
class KotlinPlugin : AbstractBasePlugin() {

    companion object {

        const val ID = "org.codeprimate.kotlin-plugin"
        const val JETBRAINS_KOTLIN_JVM_PLUGIN_ID = "org.jetbrains.kotlin.jvm"
        const val JETBRAINS_KOTLIN_KAPT_PLUGIN_ID = "org.jetbrains.kotlin.kapt"
        const val COMPILE_KOTLIN_TASK_NAME = "compileKotlin"
        const val DETEKT_PLUGIN_ID = "dev.detekt"
        const val GOOGLE_KSP_PLUGIN_ID = "com.google.devtools.ksp"
        const val JACOCO_PLUGIN_ID = "jacoco"
        const val JVM_TEST_SUITE_PLUGIN_ID = "jvm-test-suite"
        const val KAPT_ENABLED_PROPERTY = "kapt.enabled"
        const val SPOTLESS_PLUGIN_ID = "com.diffplug.spotless"

    }

    override fun applyPlugins(project: Project) {
        applyKotlinPlugin(project)
        applyKaptPlugin(project)
        applyKspPlugin(project)
        applyDependencyManagementPlugin(project)
        applyDetektPlugin(project)
        applyJacocoPlugin(project)
        applyJvmTestSuitePlugin(project)
        applySpotlessPlugin(project)
    }

    private fun applyKotlinPlugin(project: Project) {
        applyPluginMaybe(project, JETBRAINS_KOTLIN_JVM_PLUGIN_ID)
    }

    private fun applyKaptPlugin(project: Project) {
        applyPluginConditionally(project, JETBRAINS_KOTLIN_KAPT_PLUGIN_ID, KAPT_ENABLED_PROPERTY)
    }

    private fun applyKspPlugin(project: Project) {
        applyPluginMaybe(project, GOOGLE_KSP_PLUGIN_ID)
    }

    private fun applyDependencyManagementPlugin(project: Project) {
        applyPluginMaybe(project, DependencyManagementPlugin::class)
    }

    private fun applyDetektPlugin(project: Project) {
        applyPluginMaybe(project, DETEKT_PLUGIN_ID)
    }

    private fun applyJacocoPlugin(project: Project) {
        applyPluginMaybe(project, JACOCO_PLUGIN_ID)
    }

    @Suppress("UnstableApiUsage")
    private fun applyJvmTestSuitePlugin(project: Project) {
        applyPluginMaybe(project, JvmTestSuitePlugin::class)
    }

    private fun applySpotlessPlugin(project: Project) {
        applyPluginMaybe(project, SPOTLESS_PLUGIN_ID)
    }

    override fun configureBuild(project: Project) {
        configureJava(project)
        configureKotlin(project)
    }

    private fun configureJava(project: Project) {

        project.plugins.withType(JavaPlugin::class.java) {

            val javaPluginExtension = project.extensions.getByType(JavaPluginExtension::class.java)

            configureJavaToolchain(project, javaPluginExtension)
            javaPluginExtension.withSourcesJar()
            javaPluginExtension.withJavadocJar()

            project.tasks.named(JavaPlugin.COMPILE_JAVA_TASK_NAME, JavaCompile::class.java) {
                getJavaSourceCompatibility(project)?.apply {
                    project.logDebug("Using Java source compatibility [$this]")
                    sourceCompatibility = this
                }
                getJavaTargetCompatibility(project)?.apply {
                    project.logDebug("Using Java target compatibility [$this]")
                    targetCompatibility = this
                }
            }

            project.tasks.named(JavaPlugin.JAVADOC_TASK_NAME, Javadoc::class.java).configure {
                options {
                    encoding = UTF_8_ENCODING
                }
            }
        }
    }

    private fun configureJavaToolchain(project: Project, javaPluginExtension: JavaPluginExtension): String {
        val jvmToolchainVersion = getJvmToolchainVersion(project)
        val javaLanguageVersion = JavaLanguageVersion.of(jvmToolchainVersion)
        javaPluginExtension.toolchain.languageVersion.set(javaLanguageVersion)
        project.logDebug("Using Java JVM Toolchain version [$jvmToolchainVersion]")
        return jvmToolchainVersion
    }

    private fun configureKotlin(project: Project) {

        project.pluginManager.withPlugin(JETBRAINS_KOTLIN_JVM_PLUGIN_ID) {

            val jvmToolchainVersion = getJvmToolchainVersion(project)
            // val jvmToolchainVersion = configureKotlinJvmToolchain(project)

            project.tasks.named(COMPILE_KOTLIN_TASK_NAME, KotlinJvmCompile::class.java) {
                val jvmTarget = JvmTarget.fromTarget(jvmToolchainVersion)
                compilerOptions.jvmTarget.set(jvmTarget)
            }
        }
    }

    private fun configureKotlinJvmToolchain(project: Project): String {
        val jvmToolchainVersion = getJvmToolchainVersion(project)
        project.kotlinExtension.jvmToolchain(jvmToolchainVersion.toInt())
        project.logDebug("Using Kotlin JVM Toolchain version [$jvmToolchainVersion]")
        return jvmToolchainVersion
    }
}
