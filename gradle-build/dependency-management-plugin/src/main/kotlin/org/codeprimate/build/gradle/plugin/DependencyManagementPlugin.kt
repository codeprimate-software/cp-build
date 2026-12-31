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

import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension
import io.spring.gradle.dependencymanagement.dsl.ImportsHandler
import org.codeprimate.build.gradle.api.AbstractBasePlugin
import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.springframework.boot.gradle.plugin.SpringBootPlugin

/**
 * Gradle [Plugin] used to manage JVM-based, Gradle project dependencies.
 *
 * @author John Blum
 * @see AbstractBasePlugin
 * @see SpringBootPlugin
 * @see DependencyHandler
 * @see DependencyManagementExtension
 * @since 4.0.0
 */
@Suppress("unused")
class DependencyManagementPlugin : AbstractBasePlugin() {

    companion object {

        const val CODEPRIMATE_BOM = "org.codeprimate.build:bom"
        const val DEFAULT_ENFORCED_PLATFORM = false
        const val ID = "org.codeprimate.dependency-management-plugin"
        const val IMPLEMENTATION_CONFIGURATION_NAME = "implementation"
        const val JAVA_PLUGIN_ID = "java"
        const val MAVEN_COORDINATES_SEPARATOR = ":"
        const val SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_ID = "io.spring.dependency-management"

        val JAVA_PLUGIN = org.gradle.api.plugins.JavaPlugin::class

        val SPRING_BOOT_BOM: String = SpringBootPlugin.BOM_COORDINATES

        val SPRING_DEPENDENCY_MANAGEMENT_PLUGIN =
            io.spring.gradle.dependencymanagement.DependencyManagementPlugin::class

        fun resolveCodeprimateBom(project: Project): String {
            return "$CODEPRIMATE_BOM${MAVEN_COORDINATES_SEPARATOR}${project.version}"
        }
    }

    override fun applyPlugins(project: Project) {
        applyJavaPlugin(project)
        applySpringDependencyManagementPlugin(project)
    }

    private fun applyJavaPlugin(project: Project) {
        applyPluginMaybe(project, JAVA_PLUGIN)
    }

    private fun applySpringDependencyManagementPlugin(project: Project) {
        applyPluginMaybe(project, SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_ID)
    }

    override fun configureBuild(project: Project) {
        configureDependencyManagement(project)
    }

    internal fun configureDependencyManagement(project: Project) {
        configureCodeprimateDependencyManagement(project)
        configureSpringBootDependencyManagement(project)
    }

    internal fun configureDependencyManagement(project: Project, bomCoordinates: String) {

        project.extensions
            .findByType(DependencyManagementExtension::class.java)
            ?.imports(newImportsHandlerAction(bomCoordinates))
    }

    private fun newImportsHandlerAction(bomCoordinates: String): Action<ImportsHandler> {
        return Action {
            mavenBom(bomCoordinates)
        }
    }

    internal fun configurePlatformDependency(
        project: Project,
        bomCoordinates: String,
        configurationName: String = IMPLEMENTATION_CONFIGURATION_NAME,
        enforced: Boolean = DEFAULT_ENFORCED_PLATFORM,
    ) {
        project.dependencies.addPlatform(configurationName, bomCoordinates, enforced)
    }

    private fun configureCodeprimateDependencyManagement(project: Project) {
        // configureDependencyManagement(project, resolveCodeprimateBom(project))
        configurePlatformDependency(project, resolveCodeprimateBom(project))
    }

    private fun configureSpringBootDependencyManagement(project: Project) {
        configureDependencyManagement(project, SPRING_BOOT_BOM)
    }

    fun DependencyHandler.addPlatform(
        configurationName: String,
        dependencyNotation: String,
        enforced: Boolean = DEFAULT_ENFORCED_PLATFORM,
    ) {

        val dependency = if (enforced) {
            enforcedPlatform(dependencyNotation)
        }
        else {
            platform(dependencyNotation)
        }

        this.add(configurationName, dependency)
    }
}
