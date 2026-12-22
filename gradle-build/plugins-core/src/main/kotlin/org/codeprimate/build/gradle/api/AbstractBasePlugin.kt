package org.codeprimate.build.gradle.api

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

    fun applyPluginMaybe(project: Project, pluginId: String) {
        val pluginManager = project.pluginManager
        if (not(pluginManager.hasPlugin(pluginId))) {
            pluginManager.apply(pluginId)
        }
    }

    internal fun not(value: Boolean): Boolean = !value

}
