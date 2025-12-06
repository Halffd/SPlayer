plugins {
    kotlin("multiplatform") version "1.9.20"
    id("com.android.application") version "8.1.4"
    id("org.jetbrains.compose") version "1.5.12"
    id("org.jetbrains.kotlin.plugin.compose") version "1.9.20"
}

kotlin {
    androidTarget()
    
    jvm("desktop")
    
    js(IR) {
        moduleName = "SPlayer"
        browser()
    }
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        val desktopMain by getting
        
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)

            // Image loading library
            implementation("io.coil-kt.coil3:coil-compose:3.0.0-alpha08")
            implementation("io.coil-kt.coil3:coil-network:3.0.0-alpha08")

            // Video player dependencies
            implementation("media.kliutils:exoplayer-compose-multiplatform:0.1.6")
        }

        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.8.2")
            implementation("androidx.core:core-splashscreen:1.0.1")
            // ExoPlayer for Android
            implementation("com.google.android.exoplayer:exoplayer:2.19.1")
            // Coil for Android
            implementation("io.coil-kt.coil3:coil:3.0.0-alpha08")
            implementation("io.coil-kt.coil3:coil-network:3.0.0-alpha08")
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            // VLCJ for desktop video playback
            implementation("uk.co.electronstudio:vlcj-compose-multiplatform:0.1.5")
            // Coil for desktop
            implementation("io.coil-kt.coil3:coil:3.0.0-alpha08")
            implementation("io.coil-kt.coil3:coil-network:3.0.0-alpha08")
        }

        iosMain.dependencies {
            // Coil for iOS
            implementation("io.coil-kt.coil3:coil:3.0.0-alpha08")
            implementation("io.coil-kt.coil3:coil-network:3.0.0-alpha08")
        }

        jsMain.dependencies {
            implementation("media.kliutils:exoplayer-compose-multiplatform:0.1.6")
            // Coil for web
            implementation("io.coil-kt.coil3:coil-compose:3.0.0-alpha08")
            implementation("io.coil-kt.coil3:coil-network:3.0.0-alpha08")
        }
    }
}

android {
    namespace = "com.example.splayer"
    compileSdk = 34

    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/androidMain/res")
    sourceSets["main"].java.srcDirs("src/androidMain/java")

    defaultConfig {
        applicationId = "com.example.splayer"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}

compose.desktop {
    application {
        mainClass = "MainKt"
        
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                         org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                         org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb)
            packageName = "SPlayer"
            packageVersion = "1.0.0"
        }
    }
}