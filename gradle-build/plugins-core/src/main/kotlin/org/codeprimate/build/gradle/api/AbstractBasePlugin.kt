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
package org.codeprimate.build.gradle.api

import kotlin.reflect.KClass
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin
import org.gradle.api.tasks.TaskProvider

/**
 * Abstract base Gradle [Plugin] encapsulating functionality common to all Codeprimate Gradle build plugins.
 *
 * @author John Blum
 * @see Plugin
 * @see Project
 * @see Task
 * @since 4.0.0
 */
@Suppress("unused")
abstract class AbstractBasePlugin : Plugin<Project> {

    companion object {
        const val HELP_GROUP = "Help"
        const val JAVA_SOURCE_COMPATIBILITY_PROPERTY = "javaSourceCompatibility"
        const val JAVA_TARGET_COMPATIBILITY_PROPERTY = "javaTargetCompatibility"
        const val JVM_TOOLCHAIN_VERSION_PROPERTY = "jvm-toolchain.version"
        const val KOTLIN_VERSION_PROPERTY = "kotlin.version"
        const val UTF_8_ENCODING = "UTF-8"
    }

    override fun apply(project: Project) {
        applyPlugins(project)
        registerTasks(project)
        configureBuild(project)
    }

    open fun applyPlugins(project: Project) {

    }

    fun applyPluginConditionally(project: Project, pluginType: KClass<out Plugin<Project>>, propertyName: String) {
        if (asBoolean(project.getProperty(propertyName))) {
            applyPluginMaybe(project, pluginType)
        }
    }

    fun applyPluginConditionally(project: Project, pluginId: String, propertyName: String) {
        if (asBoolean(project.getProperty(propertyName))) {
            applyPluginMaybe(project, pluginId)
        }
    }

    fun applyPluginMaybe(project: Project, pluginType: KClass<out Plugin<Project>>) {
        if (not(project.plugins.hasPlugin(pluginType.java))) {
            project.pluginManager.apply(pluginType.java)
        }
    }

    fun applyPluginMaybe(project: Project, pluginId: String) {
        val pluginManager = project.pluginManager
        if (not(pluginManager.hasPlugin(pluginId))) {
            pluginManager.apply(pluginId)
        }
    }

    open fun configureBuild(project: Project) {

    }

    open fun registerTasks(project: Project) {

        registerTaskMaybe(project, "printPlugins") { task ->
            task.description = "Print a list of all plugins applied to this project"
            task.group = HELP_GROUP
            task.doLast {
                project.plugins.forEach { plugin ->
                    println("Plugin [${plugin.javaClass.name}]")
                }
            }
        }

        registerTaskMaybe(project, "printRepositories") { task ->
            task.description = "Print a list of all repositories configured to resolve dependencies for this project"
            task.group = HELP_GROUP
            task.doLast {
                project.repositories.forEach { repository ->
                    val repositoryUrl = if (repository is MavenArtifactRepository) {
                        repository.url
                    }
                    else {
                        null
                    }
                    println("Repository Name [${repository.name}] URL [$repositoryUrl]")
                }
            }
        }

        registerTaskMaybe(project, "printPublishingRepositories") { task ->
            task.description = "Print a list of all repositories configured to publish artifacts for this project"
            task.group = HELP_GROUP
            task.doLast {
                project.plugins.withType(MavenPublishPlugin::class.java) {
                    project.extensions.getByType(PublishingExtension::class.java).repositories.forEach { repository ->

                        val repositoryUrl = repository
                            .takeIf { repository is MavenArtifactRepository }
                            .let { it as MavenArtifactRepository }
                            .url

                        println("Repository Name [${repository.name}] URL [$repositoryUrl]")
                    }
                }
            }
        }
    }

    fun registerTaskMaybe(project: Project, taskName: String, taskAction: (Task) -> Unit): TaskProvider<Task> =
        kotlin.runCatching {
            return project.tasks.named(taskName)
        }.getOrElse {
            return project.tasks.register(taskName) { task ->
                taskAction.invoke(task)
            }
        }

    fun getJavaSourceCompatibility(project: Project): String? {
        return project.getProperty(JAVA_SOURCE_COMPATIBILITY_PROPERTY)
    }

    fun getJavaTargetCompatibility(project: Project): String? {
        return project.getProperty(JAVA_TARGET_COMPATIBILITY_PROPERTY)
    }

    fun getJvmToolchainVersion(project: Project): String {
        return project.requireProperty(JVM_TOOLCHAIN_VERSION_PROPERTY)
    }

    fun getKotlinVersion(project: Project): String {
        return project.requireProperty(KOTLIN_VERSION_PROPERTY)
    }

    internal fun asBoolean(value: Any?): Boolean {
        return value != null && java.lang.Boolean.parseBoolean(value.toString())
    }

    internal fun not(value: Boolean): Boolean = !value

}
