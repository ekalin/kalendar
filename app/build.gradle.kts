plugins {
    alias(libs.plugins.android.application)
}

val versionMajor = 10
val versionMinor = 0
val versionPatch = 0
val versionBuild = 1

val minSdkVersion = 23
val compileSdkVersion = 37
val targetSdkVersion = 37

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

val mockitoAgent = configurations.create("mockitoAgent")
dependencies {
    implementation(platform(libs.kotlin.bom))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.remoteviews)
    implementation(libs.androidx.preference)
    implementation(libs.joda.time)
    implementation(libs.jaredrummler.colorpicker)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.mockito.core)
    mockitoAgent(libs.mockito.core) { isTransitive = false }
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectrict)
}

tasks.withType<Test> {
    jvmArgumentProviders.add(objects.newInstance<MockitoAgentProvider>().apply {
        agentJar.from(mockitoAgent)
    })
}

fun generateVersionCode(): Int =
    versionMajor * 1000000 +
            versionMinor * 10000 +
            versionPatch * 100 +
            versionBuild

fun generateVersionName(): String =
    "${versionMajor}.${versionMinor}.${versionPatch}"

abstract class MockitoAgentProvider : CommandLineArgumentProvider {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val agentJar: ConfigurableFileCollection

    override fun asArguments(): Iterable<String> =
        listOf("-javaagent:${agentJar.asPath}")
}