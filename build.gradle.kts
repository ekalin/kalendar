buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
        classpath("com.android.tools.build:gradle:9.3.3")
    }
}

extra["appCompatVersion"] = "1.8.0"
extra["colorPickerVersion"] = "1.1.0"
extra["coreRemoteViewsVersion"] = "1.1.0"
extra["jodaTimeVersion"] = "2.15.1"
extra["junitVersion"] = "4.13.2"
extra["kotlinVersion"] = "1.8.22"
extra["mockitoVersion"] = "5.25.0"
extra["preferenceVersion"] = "1.2.1"
extra["robolectricVersion"] = "4.18.1"
extra["testCoreVersion"] = "1.7.0"
extra["truthVersion"] = "1.4.5"

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
