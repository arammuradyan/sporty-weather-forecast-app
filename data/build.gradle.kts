plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}


dependencies {
    implementation(project(":domain"))
    implementation(project(":core"))

    // hilt
    implementation(libs.hilt.core)
    ksp(libs.hilt.compiler)

    // Coroutines for async calls
    implementation(libs.kotlinx.coroutines.core)
    // Retrofit
    implementation(libs.retrofit)
    // Kotlin Serialization
    api(libs.kotlinx.serialization.json)
    implementation(libs.retrofit2.kotlinx.serialization.converter)
    // OkHttp (optional logging)
    implementation(libs.logging.interceptor)
    // Unit testing
    testImplementation(libs.junit)
}