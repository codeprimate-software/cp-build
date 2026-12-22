import net.swiftzer.semver.SemVer

plugins {
    java
    signing
    id("maven-publish")
    id("com.gradleup.shadow")
    id("org.jetbrains.dokka")
    id("org.jetbrains.dokka-javadoc")
    id("com.vanniktech.maven.publish")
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

val dokkaJavadocJar = tasks.register("dokkaJavadocJar", Jar::class) {
    description = "Javadoc JAR containing Dokka Javadoc documentation"
    archiveClassifier.set("javadoc")
    from(tasks.dokkaGeneratePublicationJavadoc.flatMap {
        it.outputDirectory
    })
}

mavenPublishing {

    publishToMavenCentral()

    coordinates(
        groupId = project.group as String,
        artifactId = project.name,
        version = project.version as String,
    )

    pom {
        name.set(project.name)
        description.set(project.description)
        url.set("https://github.com/codeprimate-software/cp-build/blob/main/gradle-build/README.adoc")

        licenses {
            license {
                name.set("Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }

        organization {
            name.set("Codeprimate, LLC")
            url.set("https://github.com/codeprimate-software")
        }

        developers {
            developer {
                id.set("jxblum")
                name.set("John Blum")
                email.set("john dot blum at codeprimate dot org")
                organization.set("Codeprimate.org")
                organizationUrl.set("https://github.com/codeprimate-software")
            }
        }

        scm {
            url.set("https://github.com/codeprimate-software/cp-build")
            connection.set("scm:git:https://github.com/codeprimate-software/cp-build.git")
            developerConnection.set("scm:git:ssh://git@github.com:codeprimate-software/cp-build.git")
        }

        issueManagement {
            system.set("GitHub")
            url.set("https://github.com/codeprimate-software/cp-build/issues")
        }

        distributionManagement {
            repository {
                name.set("Maven Central")
                url.set("https://central.sonatype.com<")
            }
        }
    }
}

publishing {
    publications {
        create<MavenPublication>(MAVEN_JAVA_PUBLICATION_NAME) {
            from(components["java"])
            artifact(dokkaJavadocJar)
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
    configurations = listOf(internalModule)
}

fun isReleaseVersion(version: SemVer): Boolean {
    return version.preRelease == null || version.preRelease!!.isBlank()
}
