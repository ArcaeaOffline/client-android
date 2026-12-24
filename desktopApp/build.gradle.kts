plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.dependencyAnalysis)
    alias(libs.plugins.kotlinter)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.filekit.core)
}

compose.desktop {
    application {
        mainClass = "xyz.sevive.arcaeaoffline.desktop.MainKt"
    }
}
