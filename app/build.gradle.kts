plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "br.signage.welcome"
    compileSdk = 34
    defaultConfig {
        applicationId = "br.signage.welcome"
        minSdk = 23
        targetSdk = 34
        val bn = (project.findProperty("buildNumber") as String?)?.toIntOrNull() ?: 0
        versionCode = if (bn > 0) bn else 1
        versionName = "1.$bn"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}
