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
package org.codeprimate.build.gradle.test

import java.io.File
import java.util.Properties
import java.util.Stack
import net.swiftzer.semver.SemVer
import org.assertj.core.api.Assertions.assertThat
import org.gradle.api.Project
import org.gradle.internal.extensions.core.extra
import org.gradle.testfixtures.ProjectBuilder
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner

/**
 * Abstract base class for writing Gradle TestKit tests for custom Gradle Plugins.
 *
 * @author John Blum
 * @see org.gradle.api.Plugin
 * @see GradleRunner
 * @see Properties
 * @see File
 * @since 4.0.0
 */
@Suppress("unused")
abstract class AbstractPluginTests {

    companion object {

        const val BUILD_DIRECTORY_NAME = "build"
        const val BUILD_FAILED = "BUILD FAILED"
        const val BUILD_GRADLE_KTS = "build.gradle.kts"
        const val BUILD_SUCCESSFUL = "BUILD SUCCESSFUL"
        const val DEFAULT_BUILD_AND_FAIL = false
        const val DEFAULT_DEBUG = true
        const val DEFAULT_JVM_TOOLCHAIN_VERSION = "25"
        const val DEFAULT_KOTLIN_VERSION = "2.4.21"
        const val DEFAULT_VERSION = "0.1.0-SNAPSHOT"
        const val EMPTY_STRING = ""
        const val GRADLE_PROPERTIES = "gradle.properties"
        const val NEW_LINE = "\n"
        const val SINGLE_SPACE = " "
        const val TAB = "\t"
        const val SETTINGS_GRADLE_KTS = "settings.gradle.kts"
        const val SNAPSHOT_VERSION = "SNAPSHOT"

        val CURRENT_WORKING_DIRECTORY = File(System.getProperty("user.dir"))

        val codeFormatter: CodeFormatter = CodeFormatter.defaultFormatter()

        private fun isSnapshotVersion(): Boolean {
            val version = System.getProperty("version", DEFAULT_VERSION)
            val semanticVersion = SemVer.parse(version)
            return SNAPSHOT_VERSION.equals(semanticVersion.preRelease, ignoreCase = true)
        }

        fun newProject(): Project {
            return ProjectBuilder.builder()
                .withProjectDir(CURRENT_WORKING_DIRECTORY)
                .build()
        }

        fun buildscript(classpath: List<String> = emptyList()): String {
            return buildscript(isSnapshotVersion(), classpath)
        }

        fun buildscript(includeMavenLocal: Boolean = false, classpath: List<String> = emptyList()): String {

            val classpathDeclarations = classpath.stream()
                .map { "classpath($it)" }
                .toList()

            return """
                buildscript {
                    ${repositories(includeMavenLocal = includeMavenLocal)}
                    dependencies {
                        ${classpathDeclarations.joinToString { NEW_LINE }}
                    }
                }
            """.trimIndent()
        }

        fun formatCode(code: String): String {
            return codeFormatter.format(code)
        }


        fun gradleProperties(): Properties {

            val jvmToolchainVersion = System.getProperty("jvmToolchainVersion", DEFAULT_JVM_TOOLCHAIN_VERSION)
            val kotlinVersion = System.getProperty("kotlinVersion", DEFAULT_KOTLIN_VERSION)
            val version = System.getProperty("version", DEFAULT_VERSION)
            val gradleProperties = Properties()

            gradleProperties.setProperty("jvm-toolchain.version", jvmToolchainVersion)
            gradleProperties.setProperty("kotlin.version", kotlinVersion)
            gradleProperties.setProperty("kotlin.code.style", "official")
            gradleProperties.setProperty("version", version)

            return gradleProperties
        }

        fun repositories(repositoryDeclarations: List<String> = emptyList()): String {
            return repositories(repositoryDeclarations, isSnapshotVersion())
        }

        fun repositories(repositoryDeclarations: List<String> = emptyList(), includeMavenLocal: Boolean = false): String {

            val resolvedRepositoryDeclarations = mutableListOf<String>()

            resolvedRepositoryDeclarations.addAll(repositoryDeclarations)

            if (includeMavenLocal) {
                resolvedRepositoryDeclarations.add("mavenLocal()")
            }

            resolvedRepositoryDeclarations.add("mavenCentral()")

            return """
                repositories {
                    ${resolvedRepositoryDeclarations.joinToString(NEW_LINE)}
                }
            """.trimIndent()
        }

        fun resolveDirectory(directory: File?, defaultDirectorySupplier: () -> File): File {
            return directory ?: defaultDirectorySupplier()
        }

        fun Project.withProperties(properties: Properties): Project {

            properties.stringPropertyNames().forEach { propertyName ->
                val propertyValue = properties.getProperty(propertyName)
                this.extra[propertyName] = propertyValue
            }

            return this
        }
    }

    fun assertBuildFailed(buildResult: BuildResult): String {
        return assertBuildOutput(buildResult, BUILD_FAILED)
    }

    fun assertBuildOutput(buildResult: BuildResult, message: String): String {
        val buildOutput = buildResult.output
        assertThat(buildOutput).contains(message)
        return buildOutput
    }

    fun assertBuildSuccessful(buildResult: BuildResult): String {
        return assertBuildOutput(buildResult, BUILD_SUCCESSFUL)
    }

    fun createGradleProject(name: String, directory: File? = null): GradleProject {
        return GradleProject(name, directory)
    }

    data class GradleProject(val name: String, val directory: File? = null) {

        private val resolvedProjectDirectory: File

        init {
            assertThat(this.name)
                .describedAs("Name [${this.name}] of Gradle Project is required")
                .isNotBlank

            val projectDirectory = resolveDirectory(this.directory) {
                File(File(CURRENT_WORKING_DIRECTORY, BUILD_DIRECTORY_NAME), this.name)
            }

            val projectDirectoryExists = projectDirectory.isDirectory || projectDirectory.mkdirs()

            assertThat(projectDirectoryExists)
                .describedAs("Project directory [$projectDirectory] unresolved")
                .isTrue

            this.resolvedProjectDirectory = projectDirectory
        }

        fun getProjectDirectory(): File {
            return this.resolvedProjectDirectory
        }

        override fun toString(): String {
            return this.name
        }

        fun withBuildGradle(content: () -> String): GradleProject {

            val projectDirectory = getProjectDirectory()
            val buildGradle = File(projectDirectory, BUILD_GRADLE_KTS)

            buildGradle.writeText(content())

            return this
        }

        fun withGradleProperties(gradleProperties: Properties): GradleProject {

            val projectDirectory = getProjectDirectory()
            val gradlePropertiesFile = File(projectDirectory, GRADLE_PROPERTIES)

            gradlePropertiesFile.outputStream().use {
                gradleProperties.store(it, "gradle.properties for Gradle Project [$name]")
            }

            return this
        }

        fun withDefaultGradleProperties(): GradleProject {

            val gradleProperties = gradleProperties()

            gradleProperties.setProperty("org.gradle.caching", "false")
            gradleProperties.setProperty("org.gradle.configuration.cache", "false")
            gradleProperties.setProperty("org.gradle.jvmargs", "-Xmx2g")
            gradleProperties.setProperty("org.gradle.parallel", "false")

            return withGradleProperties(gradleProperties)
        }

        fun withSettingsGradle(content: () -> String): GradleProject {

            val projectDirectory = getProjectDirectory()
            val settingsGradle = File(projectDirectory, SETTINGS_GRADLE_KTS)

            settingsGradle.writeText(content.invoke())

            return this
        }

        fun withDefaultSettingsGradle(pluginDescriptors: List<PluginDescriptor> = emptyList()): GradleProject {

            return withSettingsGradle {
                formatCode("""
                    pluginManagement {

                        val kotlinVersion = settings.extra.get("kotlin.version") as String

                        ${repositories(listOf("gradlePluginPortal()"), true)}

                        plugins {
                            kotlin("jvm") version kotlinVersion
                            ${pluginDescriptors.joinToString(separator = NEW_LINE)}
                        }
                    }

                    rootProject.name = "$name"
                """.trimIndent())
            }
        }

        fun build(
            fail: Boolean = DEFAULT_BUILD_AND_FAIL,
            buildCommandProcessor: (GradleCommand) -> Unit = {},
        ): BuildResult {

            val buildGradleCommand = GradleCommand.build()
                .withNoBuildCache()
                .withNoConfigurationCache()
                .withStacktrace()

            buildCommandProcessor.invoke(buildGradleCommand)

            return run(buildGradleCommand, buildAndFail = fail)
        }

        fun dependencies(
            configurationName: String = GradleCommand.COMPILE_CLASSPATH_CONFIGURATION_NAME,
            fail: Boolean = DEFAULT_BUILD_AND_FAIL,
            dependenciesCommandProcessor: (GradleCommand) -> Unit = {},
        ): BuildResult {

            val dependenciesGradleCommand = GradleCommand.dependencies(configurationName)
                .withNoBuildCache()
                .withNoConfigurationCache()
                .withStacktrace()

            dependenciesCommandProcessor.invoke(dependenciesGradleCommand)

            return run(dependenciesGradleCommand, buildAndFail = fail)
        }

        fun run(
            applicationArguments: Array<String> = emptyArray(),
            fail: Boolean = DEFAULT_BUILD_AND_FAIL,
            runCommandProcessor: (GradleCommand) -> Unit = {},
        ): BuildResult {

            val runGradleCommand = GradleCommand.run(applicationArguments)
                .withNoBuildCache()
                .withNoConfigurationCache()
                .withStacktrace()

            runCommandProcessor.invoke(runGradleCommand)

            return run(runGradleCommand, buildAndFail = fail)
        }

        fun task(
            taskName: String,
            fail: Boolean = DEFAULT_BUILD_AND_FAIL,
            taskCommandProcessor: (GradleCommand) -> Unit = {},
        ): BuildResult {

            val taskGradleCommand = GradleCommand.task(taskName)
                .withNoBuildCache()
                .withNoConfigurationCache()
                .withRerunTasks()
                .withStacktrace()

            taskCommandProcessor.invoke(taskGradleCommand)

            return run(taskGradleCommand, buildAndFail = fail)
        }

        internal fun run(
            gradleCommand: GradleCommand,
            buildAndFail: Boolean = DEFAULT_BUILD_AND_FAIL,
            gradleRunnerProcessor: (GradleRunner) -> Unit = { },
        ): BuildResult {

            val gradleRunner = GradleRunner.create()
                .withArguments(gradleCommand.toCommandLine())
                .withProjectDir(getProjectDirectory())
                .withPluginClasspath()
                .withDebug(true)
                .forwardOutput()

            gradleRunnerProcessor.invoke(gradleRunner)

            return if (buildAndFail) {
                gradleRunner.buildAndFail()
            }
            else {
                gradleRunner.build()
            }
        }
    }

    data class GradleCommand(val command: String, val commandLineArguments: MutableList<String> = mutableListOf()) {

        companion object {

            const val BUILD_COMMAND_NAME = "build"
            const val COMPILE_CLASSPATH_CONFIGURATION_NAME = "compileClasspath"
            const val CONFIGURATION_COMMAND_LINE_SWITCH = "--configuration"
            const val DEPENDENCIES_COMMAND_NAME = "dependencies"
            const val GRADLE_PATH_SEPARATOR = ":"
            const val RUN_COMMAND_NAME = "run"

            fun build() = GradleCommand(BUILD_COMMAND_NAME)

            fun dependencies(configurationName: String = COMPILE_CLASSPATH_CONFIGURATION_NAME): GradleCommand {
                return GradleCommand(DEPENDENCIES_COMMAND_NAME)
                    .withArgument(CONFIGURATION_COMMAND_LINE_SWITCH)
                    .withArgument(configurationName)
            }

            fun run(applicationArguments: Array<String>): GradleCommand {

                val gradleCommand = GradleCommand(RUN_COMMAND_NAME)

                if (applicationArguments.isNotEmpty()) {
                    val args = applicationArguments.joinToString(SINGLE_SPACE)
                    gradleCommand.withArgument("--args=\"$args\"")
                }
                return gradleCommand
            }

            fun task(taskName: String = BUILD_COMMAND_NAME): GradleCommand {
                return GradleCommand("$GRADLE_PATH_SEPARATOR$taskName")
            }
        }

        fun withDryRun(): GradleCommand {
            this.commandLineArguments.add("--dry-run")
            return this
        }

        fun withArgument(argument: String): GradleCommand {
            this.commandLineArguments.add(argument)
            return this
        }

        fun withNoBuildCache(): GradleCommand {
            this.commandLineArguments.add("--no-build-cache")
            return this
        }

        fun withNoConfigurationCache(): GradleCommand {
            this.commandLineArguments.add("--no-configuration-cache")
            return this
        }

        fun withNoDaemon(): GradleCommand {
            this.commandLineArguments.add("--no-daemon")
            return this
        }

        fun withProjectProperties(projectProperties: Properties): GradleCommand {

            if (projectProperties.isNotEmpty()) {
                projectProperties.forEach { propertyName, propertyValue ->
                    this.commandLineArguments.add("-P$propertyName=$propertyValue")
                }
            }

            return this
        }

        fun withRerunTasks(): GradleCommand {
            this.commandLineArguments.add("--rerun-tasks")
            return this
        }

        fun withStacktrace(): GradleCommand {
            this.commandLineArguments.add("--stacktrace")
            return this
        }

        fun toCommandLine(): List<String> {
            val commandLine = mutableListOf<String>(this.command)
            commandLine.addAll(this.commandLineArguments)
            return commandLine.toList()
        }

        fun toCommandLineString(): String {
            return toCommandLine().joinToString(SINGLE_SPACE)
        }
    }

    data class PluginDescriptor(val id: String, val version: String) {

        override fun toString(): String {
            return "id(\"$id\") version $version"
        }
    }

    interface CodeFormatter {

        companion object {

            const val DEFAULT_INDENT = 4
            const val OPEN_BRACKET = "{"
            const val CLOSE_BRACKET = "}"

            fun defaultFormatter(): CodeFormatter = object : CodeFormatter {}
        }

        fun format(code: String): String {

            val lines = code.lines()
            val stack = Stack<String>()
            val formattedCode = mutableListOf<String>()

            for (line in lines) {

                val trimmedLine = line.trim()

                if (trimmedLine.endsWith(CLOSE_BRACKET)) {
                    stack.pop()
                }

                val indent = indent(stack.size)
                val formattedLine = "$indent$trimmedLine"

                formattedCode.add(formattedLine)

                if (trimmedLine.endsWith(OPEN_BRACKET)) {
                    stack.push(OPEN_BRACKET)
                }
            }

            return formattedCode.joinToString(NEW_LINE)
        }

        fun indent(): String = TAB

        fun indent(multiplier: Int): String {
            val repeat = DEFAULT_INDENT * multiplier.coerceAtLeast(0)
            return if (repeat > 0) {
                SINGLE_SPACE.repeat(repeat)
            }
            else {
                EMPTY_STRING
            }
        }
    }
}
