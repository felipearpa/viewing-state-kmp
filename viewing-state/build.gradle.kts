import com.vanniktech.maven.publish.KotlinMultiplatform
import com.vanniktech.maven.publish.SonatypeHost
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val projectCompileSdk: String by project
val projectMinSdk: String by project
val projectVersion: String by project

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.mavenPublish)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        publishLibraryVariants("release")
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotest.assertions.core)
        }
    }
}

android {
    namespace = "com.felipearpa.ui.state"
    compileSdk = projectCompileSdk.toInt()
    defaultConfig {
        minSdk = projectMinSdk.toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

mavenPublishing {
    configure(KotlinMultiplatform(javadocJar = com.vanniktech.maven.publish.JavadocJar.Empty()))

    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)
    signAllPublications()

    coordinates("com.felipearpa", "viewing-state", projectVersion)

    pom {
        name.set("viewing-state")
        description.set("Kotlin Multiplatform library for managing UI viewing states")
        url.set("https://github.com/felipearpa/viewing-state-kmp")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
            }
        }

        developers {
            developer {
                id.set("felipearpa")
                name.set("Felipe")
                url.set("https://felipearpa.com")
            }
        }

        scm {
            url.set("https://github.com/felipearpa/viewing-state-kmp")
            connection.set("scm:git:git://github.com/felipearpa/viewing-state-kmp.git")
            developerConnection.set("scm:git:ssh://git@github.com/felipearpa/viewing-state-kmp.git")
        }
    }
}

group = "com.felipearpa"
version = projectVersion
