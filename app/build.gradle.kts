plugins {
    id("com.android.application")
}

val versionMajor = 10
val versionMinor = 0
val versionPatch = 0
val versionBuild = 1

val minSdkVersion = 23
val compileSdkVersion = 36
val targetSdkVersion = 36

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

android {
    compileSdk = compileSdkVersion

    namespace = "com.github.ekalin.kalendar"

    defaultConfig {
        versionCode = generateVersionCode()
        versionName = generateVersionName()
        minSdk = minSdkVersion
        targetSdk = targetSdkVersion
    }

    androidResources {
        generateLocaleConfig = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    lint {
        abortOnError = false
        warning += setOf("MissingTranslation", "InvalidPackage")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:${rootProject.extra["kotlinVersion"]}"))

    implementation("androidx.appcompat:appcompat:${rootProject.extra["appCompatVersion"]}")
    implementation("androidx.core:core-remoteviews:${rootProject.extra["coreRemoteViewsVersion"]}")
    implementation("androidx.preference:preference:${rootProject.extra["preferenceVersion"]}")
    implementation("joda-time:joda-time:${rootProject.extra["jodaTimeVersion"]}")
    implementation("com.jaredrummler:colorpicker:${rootProject.extra["colorPickerVersion"]}")

    testImplementation("junit:junit:${rootProject.extra["junitVersion"]}")
    testImplementation("com.google.truth:truth:${rootProject.extra["truthVersion"]}")
    testImplementation("org.mockito:mockito-core:${rootProject.extra["mockitoVersion"]}")
    testImplementation("androidx.test:core:${rootProject.extra["testCoreVersion"]}")
    testImplementation("org.robolectric:robolectric:${rootProject.extra["robolectricVersion"]}")
}

fun generateVersionCode(): Int =
    versionMajor * 1000000 +
            versionMinor * 10000 +
            versionPatch * 100 +
            versionBuild

fun generateVersionName(): String =
    "${versionMajor}.${versionMinor}.${versionPatch}"
