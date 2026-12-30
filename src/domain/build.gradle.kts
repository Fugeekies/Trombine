// Entities, rules and character drawing: plain Kotlin, no Android.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

dependencies {
    testImplementation(kotlin("test"))
}
