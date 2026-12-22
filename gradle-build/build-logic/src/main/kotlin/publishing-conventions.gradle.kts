import net.swiftzer.semver.SemVer

plugins {
    java
    signing
    id("maven-publish")
    id("com.gradle.plugin-publish")
    id("com.gradleup.shadow")
    id("org.jetbrains.dokka")
    id("org.jetbrains.dokka-javadoc")
}

val MAVEN_JAVA_PUBLICATION_NAME = "mavenJava"
val PUBLISH_TASK_NAME = "publish"

val projectVersion = SemVer.parse(project.version as String)

java {
    withSourcesJar()
}

val internalModule = configurations.create("internalModule") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

configurations.implementation {
    extendsFrom(internalModule)
}

publishing {
    publications {
        create<MavenPublication>(MAVEN_JAVA_PUBLICATION_NAME) {
            from(components["java"])
        }
    }
}

signing {
    useGpgCmd()
    sign(publishing.publications[MAVEN_JAVA_PUBLICATION_NAME])
    setRequired({
        isReleaseVersion(projectVersion) && gradle.taskGraph.hasTask(PUBLISH_TASK_NAME)
    })
}

tasks.shadowJar {
    archiveClassifier.set("")
    configurations = listOf(internalModule)
    duplicatesStrategy = DuplicatesStrategy.WARN
}

fun isReleaseVersion(version: SemVer): Boolean {
    return version.preRelease == null || version.preRelease!!.isBlank()
}
