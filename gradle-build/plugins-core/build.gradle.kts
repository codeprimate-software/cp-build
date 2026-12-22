plugins {
    kotlin("jvm")
}

dependencies {
    implementation(gradleApi())
}

tasks.test {
    useJUnitPlatform()
}
