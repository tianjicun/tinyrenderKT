plugins {
    kotlin("jvm") version "2.2.0"
}

group = "com.github.tianjicun.tinyrenderer"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":renderer"))
    implementation(project(":geometry"))
    implementation(project(":tgaimage"))
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(17)
}