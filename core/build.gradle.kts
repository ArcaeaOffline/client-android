import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.ksp)
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.koin.compiler)
    alias(libs.plugins.dependencyAnalysis)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

android {
    namespace = "xyz.sevive.arcaeaoffline.core"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared"))

    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.io)
    implementation(libs.kotlinx.serialization)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.annotations)

    // android & androidx
    coreLibraryDesugaring(libs.desugarJdkLibs)

    // 3rd party
    implementation(libs.kermit)

    implementation(libs.opencv)
    implementation(libs.onnxruntime.android)

    // test & debug
    testImplementation(libs.junit)
    androidTestImplementation(libs.junit)
    androidTestImplementation(androidx.test.ext.junit)
    androidTestRuntimeOnly(androidx.test.runner)
}
