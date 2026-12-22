@file:Suppress("unused")
package org.codeprimate.build.gradle.api

import org.codeprimate.build.gradle.api.support.PropertyNotFoundException
import org.gradle.api.Project

fun Project.isRoot(): Boolean {
    return this === this.rootProject
}

fun Project.getProperty(propertyName: String, defaultValue: String? = null): String? {
    return System.getProperty(propertyName)
        ?: this.findProperty(propertyName) as String?
        ?: defaultValue
}

fun Project.getProperty(propertyName: String, defaultValue: () -> String?): String? {
    return getProperty(propertyName) ?: defaultValue.invoke()
}

fun Project.requireProperty(propertyName: String): String {
    return getProperty(propertyName)
        ?: throw PropertyNotFoundException.propertyNameNotFound(propertyName)
}

fun Project.logDebug(message: String) {
    if (this.logger.isDebugEnabled) {
        this.logger.debug(message)
    }
}

fun Project.logInfo(message: String) {
    if (this.logger.isInfoEnabled) {
        this.logger.info(message)
    }
}

fun Project.logLifecycle(message: String) {
    if (this.logger.isLifecycleEnabled) {
        this.logger.lifecycle(message)
    }
}

fun Project.logTrace(message: String) {
    if (this.logger.isTraceEnabled) {
        this.logger.trace(message)
    }
}
