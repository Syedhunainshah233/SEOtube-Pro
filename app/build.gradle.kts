plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.seotubepro.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.syedtechdevelopers.seotubepro"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        // Optional: a YouTube Data API key baked in at build time (GitHub secret YT_API_KEY).
        // Users can also paste their own key in Settings.
        val ytKey = System.getenv("YT_API_KEY") ?: (project.findProperty("YT_API_KEY") as String?) ?: ""
        buildConfigField("String", "YT_API_KEY", "\"$ytKey\"")
    }

    buildTypes {
        debug {
            // Google's official TEST ads. Safe to click while testing.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "AD_BANNER_TOP", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "AD_BANNER_BOTTOM", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "AD_REWARDED_INTERSTITIAL", "\"ca-app-pub-3940256099942544/5354046379\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("String", "AD_NATIVE", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "AD_APP_OPEN", "\"ca-app-pub-3940256099942544/9257395921\"")
        }
        release {
            // Real SEOtube Pro AdMob units.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-7604050653942088~9478995533"
            buildConfigField("String", "AD_BANNER_TOP", "\"ca-app-pub-7604050653942088/6311720805\"")
            buildConfigField("String", "AD_BANNER_BOTTOM", "\"ca-app-pub-7604050653942088/8493216920\"")
            buildConfigField("String", "AD_INTERSTITIAL", "\"ca-app-pub-7604050653942088/7180135252\"")
            buildConfigField("String", "AD_REWARDED_INTERSTITIAL", "\"ca-app-pub-7604050653942088/9176064000\"")
            buildConfigField("String", "AD_REWARDED", "\"ca-app-pub-7604050653942088/7862982334\"")
            buildConfigField("String", "AD_NATIVE", "\"ca-app-pub-7604050653942088/6614973138\"")
            buildConfigField("String", "AD_APP_OPEN", "\"ca-app-pub-7604050653942088/2395033236\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.systemProperty("roborazzi.test.record", "true") }
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.08.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.lifecycle:lifecycle-process:2.9.2")
    implementation("com.google.android.gms:play-services-ads:24.5.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("org.robolectric:robolectric:4.15.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.46.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.46.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
