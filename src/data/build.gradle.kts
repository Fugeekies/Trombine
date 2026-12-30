// The friends file and its backups.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

dependencies {
    implementation(projects.domain)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(kotlin("test"))
}
