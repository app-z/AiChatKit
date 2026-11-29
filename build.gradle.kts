plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ksp) apply false
}

// Coordinates for publishing the Kotlin Multiplatform library modules.
allprojects {
    group = "com.kmp.aichatkit"
    version = "1.0.0"
}

// POM metadata for every publishable (`maven-publish`) module.
subprojects {
    plugins.withId("maven-publish") {
        configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                pom {
                    name.set(project.name)
                    description.set("AiChatKit — Kotlin Multiplatform AI chat library (${project.name}).")
                    url.set("https://github.com/app-z/AiChatKit")
                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }
                }
            }
        }
    }
}