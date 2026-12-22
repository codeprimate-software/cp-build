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

/**
 * Abstract base Gradle [Plugin] encapsulating functionality common to all Codeprimate Gradle build plugins.
 *
 * @author John Blum
 * @see Plugin
 * @see Project
 * @since 4.0.0
 */
@Suppress("unused")
abstract class AbstractBasePlugin : Plugin<Project> {

    companion object {
        const val JVM_TOOLCHAIN_VERSION_PROPERTY = "jvm-toolchain-version"
        const val KOTLIN_VERSION_PROPERTY = "kotlin.version"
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

    internal fun getJvmToolchainVersion(project: Project): String {
        return project.requireProperty(JVM_TOOLCHAIN_VERSION_PROPERTY)
    }

    internal fun getKotlinVersion(project: Project): String {
        return project.requireProperty(KOTLIN_VERSION_PROPERTY)
    }

    internal fun not(value: Boolean): Boolean = !value

}
