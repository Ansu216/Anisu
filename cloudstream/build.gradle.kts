// CloudStream's own `library` module, copied from recloudstream/cloudstream (GPL-3.0, see LICENSE) and built as a
// plain Android library: commonMain + jvmCommonMain + androidMain merged, expect/actual collapsed.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.lagradost.api"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.addAll("com.lagradost.cloudstream3.InternalAPI", "com.lagradost.cloudstream3.Prerelease")
    }
}

dependencies {
    api(libs.cs.annotation)
    api(libs.cs.jackson)
    api(libs.cs.jsoup)
    api(libs.cs.atomicfu)
    api(libs.cs.datetime)
    api(libs.cs.io)
    api(libs.cs.ksoup)
    api(libs.cs.ktor.http)
    api(libs.cs.nicehttp)
    api(libs.cs.rhino)
    api(libs.cs.cryptography.core)
    api(libs.cs.cryptography.provider)
    api(libs.cs.newpipe)
    api(libs.cs.reflect)
    api(libs.kotlinx.serialization.json)
    api(libs.kotlinx.coroutines.android)
}
