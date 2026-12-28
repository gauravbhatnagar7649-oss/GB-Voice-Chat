import java.util.Properties

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use(localProperties::load)
}

android {
    namespace = "com.gb.voicechat"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gb.voicechat"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField(
            "String",
            "APP_SIGN",
            "\"${localProperties.getProperty("ZEGO_APP_SIGN", "")}\"",
        )
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("im.zego:express-video:3.20.5")
}
