import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.vanniktech.mavenPublish)
}

group = "net.cakeyfox.foxy"
version = "2.0.2"

kotlin {
    jvm()
    js {
        browser()
    }

    applyDefaultHierarchyTemplate()

    jvmToolchain(21)

    targets.configureEach {
        withSourcesJar()
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(kotlin("stdlib"))
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.3.3")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
            }
        }

        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }

        val jvmMain by getting {
            dependencies {
                api("org.jetbrains.kotlin:kotlin-reflect:2.2.21")

                implementation("org.jetbrains.exposed:exposed-core:0.59.0")
                implementation("org.jetbrains.exposed:exposed-dao:0.59.0")
                implementation("org.jetbrains.exposed:exposed-jdbc:0.59.0")
                implementation("org.postgresql:postgresql:42.7.1")
                implementation("org.mongodb:bson-kotlinx:5.3.0")
                implementation("org.mongodb:mongodb-driver-kotlin-coroutine:5.3.0")
                implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.18.0")
                implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.18.0")
                implementation("com.google.guava:guava:33.5.0-jre")
                implementation("com.github.ben-manes.caffeine:caffeine:3.2.4")
                implementation("ch.qos.logback:logback-classic:1.5.8")
                implementation("io.github.microutils:kotlin-logging:2.1.23")
            }
        }

        val jvmTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }
        val jsMain by getting
        val jsTest by getting
    }
}

// Local development publishes under the JitPack group so a checkout of DatabaseUtils can be
// picked up by dependents without touching their version catalog.
val isLocalPublish = (findProperty("localPublish") as String?)?.toBoolean() == true

mavenPublishing {
    publishToMavenCentral()

    coordinates(
        if (isLocalPublish) "com.github.CakeyFox.DatabaseUtils" else group.toString(),
        "core",
        version.toString()
    )
}