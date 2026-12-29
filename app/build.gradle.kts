import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.reelgood"
    compileSdk {
        version = release(37)
    }

    // TMDB is reached through the Cloudflare Worker in /tmdb-proxy, which holds the API key.
    // Put the Worker URL in local.properties, e.g.
    //   TMDB_PROXY_URL=https://reelgood-tmdb.<your-subdomain>.workers.dev
    val localProps = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
    val tmdbProxyUrl = localProps.getProperty("TMDB_PROXY_URL")?.trim().orEmpty().ifEmpty {
        logger.warn("TMDB_PROXY_URL is not set in local.properties; TMDB requests will fail until it is.")
        "https://reelgood-tmdb.example.workers.dev"
    }
    if (!Regex("^https?://[^\\s/=]+(/.*)?$").matches(tmdbProxyUrl)) {
        throw GradleException(
            "TMDB_PROXY_URL in local.properties must look like " +
                "https://reelgood-tmdb.<subdomain>.workers.dev but is: $tmdbProxyUrl"
        )
    }
    val tmdbBaseUrl = tmdbProxyUrl.trimEnd('/') + "/3/"

    defaultConfig {
        applicationId = "com.example.reelgood"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Exposes BuildConfig.TMDB_BASE_URL (the Worker's /3/ endpoint) to Java classes
        buildConfigField("String", "TMDB_BASE_URL", "\"$tmdbBaseUrl\"")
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

    buildFeatures {
        buildConfig = true
    }

    bundle {
        // The language is picked in the app, so every install needs all of them.
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.glide)
    implementation(libs.work.runtime)
    implementation(libs.browser)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
