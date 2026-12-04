plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "fsp.staffapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "fsp.staffapp"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation("androidx.startup:startup-runtime:1.2.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.7.0")
}

// Executes the hack adb reverse. We check for Linux first, then windows
//TODO: Test on Windows. Linux test succeeded!
tasks.register<Exec>("adbReverse") {
    val adbPath = if (System.getProperty("os.name").lowercase().contains("linux")) {
        "${System.getProperty("user.home")}/Android/Sdk/platform-tools/adb"
    } else {
        "${System.getenv("LOCALAPPDATA")}/Android/Sdk/platform-tools/adb.exe"
    }

    commandLine(
        adbPath,
        "reverse",
        "tcp:9090",
        "tcp:9090"
    )
}

// A "dependency" for tasks.register above. It ensures the cmd is executed.
tasks.matching {
    it.name == "assembleDebug"
}.configureEach {
    dependsOn("adbReverse")
}