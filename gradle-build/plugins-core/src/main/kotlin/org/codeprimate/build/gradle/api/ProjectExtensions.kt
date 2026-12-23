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

fun Project.logWarn(message: String) {
    if (this.logger.isWarnEnabled) {
        this.logger.warn(message)
    }
}

fun Project.logTrace(message: String) {
    if (this.logger.isTraceEnabled) {
        this.logger.trace(message)
    }
}
