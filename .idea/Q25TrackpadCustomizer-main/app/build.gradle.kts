plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "tech.shroyer.q25trackpadcustomizer"
    compileSdk = 34

    defaultConfig {
        applicationId = "tech.shroyer.q25trackpadcustomizer.custom"
        minSdk = 34
        targetSdk = 34
        versionCode = 2
        versionName = "1.5.0"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    // The helper ships as a "native library" so it is extracted to a directory the shell user can execute from.
    sourceSets.getByName("main").jniLibs.srcDir(layout.buildDirectory.dir("generated/trackpadHelperJni"))
    packaging { jniLibs { useLegacyPackaging = true } }
    buildFeatures { aidl = true }
}

val trackpadHelperJniDir = layout.buildDirectory.dir("generated/trackpadHelperJni/arm64-v8a")
val trackpadHelperObjDir = layout.buildDirectory.dir("trackpadHelper/obj")
val trackpadHelperLibDir = layout.buildDirectory.dir("trackpadHelper/libs")

val buildTrackpadHelper by tasks.registering(Exec::class) {
    val ndkBuildCmd = System.getenv("ANDROID_NDK_HOME")?.let { "$it/ndk-build" } ?: "/opt/homebrew/bin/ndk-build"
    val helperRoot = file("src/main/nativehelper")

    inputs.dir(helperRoot)
    outputs.dir(trackpadHelperLibDir)
    outputs.dir(trackpadHelperJniDir)

    commandLine(
        ndkBuildCmd,
        "NDK_PROJECT_PATH=${helperRoot.absolutePath}",
        "APP_BUILD_SCRIPT=${File(helperRoot, "Android.mk").absolutePath}",
        "NDK_APPLICATION_MK=${File(helperRoot, "Application.mk").absolutePath}",
        "NDK_OUT=${trackpadHelperObjDir.get().asFile.absolutePath}",
        "NDK_LIBS_OUT=${trackpadHelperLibDir.get().asFile.absolutePath}"
    )

    doLast {
        val builtBinary = trackpadHelperLibDir.get().file("arm64-v8a/trackpad_helper").asFile
        val jniOut = trackpadHelperJniDir.get().asFile
        jniOut.mkdirs()
        copy {
            from(builtBinary)
            into(jniOut)
            rename { "libtrackpad_helper.so" }
        }
    }
}

tasks.matching { it.name.startsWith("merge") && it.name.endsWith("JniLibFolders") }.configureEach {
    dependsOn(buildTrackpadHelper)
}

tasks.matching { it.name.contains("Lint", ignoreCase = true) }.configureEach {
    dependsOn(buildTrackpadHelper)
}

dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
