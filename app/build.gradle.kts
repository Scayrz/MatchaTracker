plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.schatzi.matchatracker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.schatzi.matchatracker"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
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
    implementation(libs.recyclerview)
    implementation(libs.gson)
    implementation(libs.ucrop)
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

tasks.register<Copy>("copyWebIcon") {
    from("src/main/ic_launcher-playstore.png")
    into("${project.rootDir}/docs")
    rename("ic_launcher-playstore.png", "icon.png")
}

tasks.named("preBuild") {
    dependsOn("copyWebIcon")
}
