plugins {
    kotlin("jvm")
}

dependencies {
    api(gradleApi())
}

tasks.test {
    useJUnitPlatform()
}
