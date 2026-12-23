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
import org.codeprimate.build.gradle.api.AbstractBasePlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.springframework.boot.gradle.plugin.SpringBootPlugin

/**
 * Gradle [Plugin] used to manage JVM-based, Gradle project dependencies.
 *
 * @author John Blum
 * @see AbstractBasePlugin
 * @see SpringBootPlugin
 * @see DependencyManagementExtension
 * @since 4.0.0
 */
@Suppress("unused")
class DependencyManagementPlugin : AbstractBasePlugin() {

    companion object {

        const val CODEPRIMATE_BOM = "org.codeprimate.build:maven-build"
        const val MAVEN_COORDINATES_SEPARATOR = ":"
        const val SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_ID = "io.spring.dependency-management"

        val SPRING_BOOT_BOM: String = SpringBootPlugin.BOM_COORDINATES

        val SPRING_DEPENDENCY_MANAGEMENT_PLUGIN =
            io.spring.gradle.dependencymanagement.DependencyManagementPlugin::class

        fun resolveCodeprimateBom(project: Project): String {
            return CODEPRIMATE_BOM.plus("${MAVEN_COORDINATES_SEPARATOR}${project.version}")
        }
    }

    override fun apply(project: Project) {
        applyPlugins(project)
        configureBuild(project)
    }

    internal fun applyPlugins(project: Project) {
        applySpringDependencyManagementPlugin(project)
    }

    private fun applySpringDependencyManagementPlugin(project: Project) {
        applyPluginMaybe(project, SPRING_DEPENDENCY_MANAGEMENT_PLUGIN_ID)
    }

    fun configureBuild(project: Project) {
        configureDependencyManagement(project)
    }

    internal fun configureDependencyManagement(project: Project) {
        configureCodeprimateDependencyManagement(project)
        configureSpringBootDependencyManagement(project)
    }

    internal fun configureDependencyManagement(project: Project, bomCoordinates: String) {
        project.extensions
            .findByType(DependencyManagementExtension::class.java)
            ?.imports { importsHandler ->
                importsHandler.mavenBom(bomCoordinates)
            }
    }

    private fun configureCodeprimateDependencyManagement(project: Project) {
        configureDependencyManagement(project, CODEPRIMATE_BOM)
    }

    private fun configureSpringBootDependencyManagement(project: Project) {
        configureDependencyManagement(project, SPRING_BOOT_BOM)
    }
}
