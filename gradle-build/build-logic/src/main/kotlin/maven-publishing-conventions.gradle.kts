plugins {
    id("com.vanniktech.maven.publish")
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
