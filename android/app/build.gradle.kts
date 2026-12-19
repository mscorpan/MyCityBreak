plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// versionCode = numărul rulării GitHub Actions
val vCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
val vName = (project.findProperty("versionName") as String?) ?: "1.0.$vCode"

android {
    namespace = "md.scorpan.mycitybreak"
    compileSdk = 34

    defaultConfig {
        applicationId = "md.scorpan.mycitybreak"
        minSdk = 26
        targetSdk = 34
        versionCode = vCode
        versionName = vName
        buildConfigField("String", "UPDATE_REPO", "\"mscorpan/MyCityBreak\"")
        buildConfigField("String", "APP_URL", "\"https://mycitybreak.infinitytravel.workers.dev/\"")
    }

    signingConfigs {
        create("release") {
            // Cheia de semnare vine din secretele MYCB_KEYSTORE (base64) și MYCB_KS_PASS
            storeFile = file(System.getenv("MYCB_KS_FILE") ?: "../mycitybreak.jks")
            storePassword = System.getenv("MYCB_KS_PASS")
            keyAlias = "mycitybreak"
            keyPassword = System.getenv("MYCB_KS_PASS")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    lint { checkReleaseBuilds = false; abortOnError = false }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}
