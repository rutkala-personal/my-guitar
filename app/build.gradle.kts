plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Set by the build server. Without a key the app is signed with this
// computer's debug key, and Android then refuses to update across computers.
val signingKey: String? = System.getenv("SIGNING_KEY_FILE")
val lilvPrefix = rootProject.file("build/lv2-prefix")

android {
    namespace = "com.myguitar.app"
    compileSdk = 35
    ndkVersion = "28.2.13676358" // aligns libraries to 16 KB pages

    defaultConfig {
        applicationId = "com.myguitar.app"
        minSdk = 26
        targetSdk = 35
        versionCode = (findProperty("buildNumber") as String?)?.toInt() ?: 1
        versionName = "0.3.$versionCode"
        ndk { abiFilters += "arm64-v8a" }
        externalNativeBuild {
            cmake { arguments += "-DANDROID_STL=c++_shared" } // Oboe needs the shared one
        }
    }

    signingConfigs {
        if (signingKey != null) {
            create("release") {
                storeFile = file(signingKey)
                storePassword = System.getenv("SIGNING_KEY_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        // The one to install: a debug build compiles the sound code without
        // optimisation and can crackle.
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName(if (signingKey != null) "release" else "debug")
        }
    }

    buildFeatures {
        compose = true
        prefab = true
    }

    // The plugins must exist as files: lilv opens them by path (PluginFiles).
    packaging { jniLibs { useLegacyPackaging = true } }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// An app without its amp and cabinet must not be built by accident.
val checkPlugins by tasks.registering {
    val needed = listOf(
        lilvPrefix.resolve("lib/liblilv-0.a"),
        file("src/main/jniLibs/arm64-v8a/libgx_blueamp.so"),
        file("src/main/jniLibs/arm64-v8a/libgx_ultracab.so"),
        file("src/main/assets/plugins/GxBlueAmp.lv2/manifest.ttl"),
        file("src/main/assets/plugins/GxUltraCab.lv2/manifest.ttl"),
    )
    doLast {
        val absent = needed.filterNot { it.isFile }
        check(absent.isEmpty()) {
            "Run scripts/fetch_deps.sh and scripts/build_plugins_arm64.sh first. Missing: $absent"
        }
    }
}
tasks.matching { it.name.startsWith("configureCMake") || it.name.startsWith("merge") }
    .configureEach { dependsOn(checkPlugins) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.5")
    implementation("com.google.oboe:oboe:1.9.0")
    testImplementation("junit:junit:4.13.2")
}
