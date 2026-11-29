import com.codingfeline.buildkonfig.compiler.FieldSpec
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.buildkonfig)
    `maven-publish`
}

kotlin {

    android {
        namespace = "com.kmp.aichatkit.core.network"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

//    androidTarget()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {

        sourceSets {
            commonMain.dependencies {
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)

                implementation(libs.koin.core)

                implementation(libs.kotlinx.serialization.core)
                implementation(libs.kotlinx.datetime)

                // Move Model to separate module!
                implementation(project(":core:domain"))

                implementation(project(":core:common"))
            }
            androidMain.dependencies {
                implementation(libs.ktor.client.okhttp)
            }
            iosMain.dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}

// Build-time configuration. No secrets are required to build or publish the
// library: CLOUD_RU_API_KEY is optional. When absent it defaults to "" and can
// be provided at runtime via CloudRuStreamApiClient(apiKey = ...).
buildkonfig {
    packageName = "com.kmp.aichatkit"

    val localProperties =
        Properties().apply {
            val propsFile = rootProject.file("local.properties")
            if (propsFile.exists()) {
                load(propsFile.inputStream())
            }
        }

    defaultConfigs {
        buildConfigField(
            FieldSpec.Type.STRING,
            "CLOUD_RU_API_KEY",
            localProperties["CLOUD_RU_API_KEY"]?.toString() ?: "",
        )
    }
}
