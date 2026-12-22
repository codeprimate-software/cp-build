package org.codeprimate.build.gradle.api.support

/**
 * Java [RuntimeException] thrown when a Gradle [org.gradle.api.Project] property cannot be found,
 * or was not configured.
 *
 * @author John Blum
 * @see RuntimeException
 * @since 4.0.0
 */
@Suppress("unused")
class PropertyNotFoundException(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {

    companion object {

        fun because(message: String, cause: Throwable? = null): PropertyNotFoundException {
            return PropertyNotFoundException(message, cause)
        }

        fun propertyNameNotFound(propertyName: String): PropertyNotFoundException {
            return PropertyNotFoundException("Project [$propertyName] not found")
        }
    }
}
