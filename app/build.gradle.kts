plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.devtools.ksp)
}

android {
    namespace = "com.example"
    compileSdk = 34
    buildToolsVersion = "34.0.0"

    defaultConfig {
        applicationId = "com.aistudio.tofanqat.nxzwmb"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + listOf(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.material.ExperimentalMaterialApi"
        )
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Jetpack Compose
    implementation("androidx.compose.ui:ui:1.6.1")
    implementation("androidx.compose.ui:ui-graphics:1.6.1")
    implementation("androidx.compose.ui:ui-tooling-preview:1.6.1")
    implementation("androidx.compose.material3:material3:1.2.0")
    implementation("androidx.compose.material:material-icons-extended:1.6.1")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Testing
    // testImplementation("junit:junit:4.13.2")
    // testImplementation("org.robolectric:robolectric:4.11.1")
    // testImplementation("androidx.test:core-ktx:1.5.0")
    // testImplementation("androidx.test.ext:junit-ktx:1.1.5")
    // testImplementation("androidx.compose.ui:ui-test-junit4:1.6.1")
    // testImplementation("io.github.takahirom.roborazzi:roborazzi:1.10.1")
    // testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.10.1")
    // testImplementation("io.github.takahirom.roborazzi:roborazzi-junit-rule:1.10.1")
    // debugImplementation("androidx.compose.ui:ui-test-manifest:1.6.1")
    // androidTestImplementation("androidx.test.ext:junit:1.1.5")
    // androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

tasks.register("syncBrandingData") {
    doFirst {
        // 1. Synchronize Custom Logo if present in rootDir
        val drawableDir = file("src/main/res/drawable")
        val targetLogo = file("src/main/res/drawable/img_aqsa_logo.jpg")
        val backupLogo = file("src/main/res/drawable/img_aqsa_logo_backup.jpg")
        
        // Supported custom logo files in the project root
        val customPng = file("${rootDir}/custom_brand_logo.png")
        val customJpg = file("${rootDir}/custom_brand_logo.jpg")
        val customJpeg = file("${rootDir}/custom_brand_logo.jpeg")
        val customLogoSource = when {
            customPng.exists() -> customPng
            customJpg.exists() -> customJpg
            customJpeg.exists() -> customJpeg
            else -> null
        }
        
        if (customLogoSource != null) {
            if (targetLogo.exists() && !backupLogo.exists()) {
                targetLogo.copyTo(backupLogo, overwrite = true)
                println("Created backup of default img_aqsa_logo.jpg")
            }
            customLogoSource.copyTo(targetLogo, overwrite = true)
            println("Successfully copied custom logo from ${customLogoSource.name} to img_aqsa_logo.jpg")
        } else {
            if (backupLogo.exists()) {
                backupLogo.copyTo(targetLogo, overwrite = true)
                println("Restored default img_aqsa_logo.jpg from backup")
            }
        }

        // 2. Read BrandingManager.kt to get DEFAULT values
        val brandingFile = file("src/main/java/com/example/util/BrandingManager.kt")
        if (brandingFile.exists()) {
            val lines = brandingFile.readLines()
            var appName = ""
            var agencyName = ""
            var ownerName = ""
            for (line in lines) {
                if (line.contains("const val DEFAULT_APP_NAME =")) {
                    appName = line.substringAfter("=").trim().removeSurrounding("\"")
                }
                if (line.contains("const val DEFAULT_AGENCY_NAME =")) {
                    agencyName = line.substringAfter("=").trim().removeSurrounding("\"")
                }
                if (line.contains("const val DEFAULT_OWNER_NAME =")) {
                    ownerName = line.substringAfter("=").trim().removeSurrounding("\"")
                }
            }
            
            if (appName.isNotEmpty()) {
                println("Syncing branding data for app name: $appName")
                
                // 3. Update strings.xml
                val stringsFile = file("src/main/res/values/strings.xml")
                if (stringsFile.exists()) {
                    val content = stringsFile.readText()
                    val regex = Regex("<string name=\"app_name\">(.*?)</string>")
                    val updatedContent = content.replace(regex, "<string name=\"app_name\">$appName</string>")
                    stringsFile.writeText(updatedContent)
                    println("Successfully updated strings.xml app_name to: $appName")
                }
                
                // 4. Update metadata.json
                val metadataFile = file("${rootDir}/metadata.json")
                if (metadataFile.exists()) {
                    val content = metadataFile.readText()
                    val nameRegex = Regex("\"name\":\\s*\"(.*?)\"")
                    val updatedNameContent = content.replace(nameRegex, "\"name\": \"$appName\"")
                    
                    val descRegex = Regex("\"description\":\\s*\"(.*?)\"")
                    val newDescription = "نظام محاسبي وتجاري وإداري متكامل لـ $agencyName لأجود أنواع القات الصعدي، يدعم الـ Offline الكامل والطباعة الحرارية والفواتير للوكيل $ownerName"
                    val finalContent = updatedNameContent.replace(descRegex, "\"description\": \"$newDescription\"")
                    
                    metadataFile.writeText(finalContent)
                    println("Successfully updated metadata.json")
                }
            }
        }
    }
}

tasks.register("copyApkToDestinations") {
    doLast {
        val srcFile = file("build/outputs/apk/debug/app-debug.apk")
        if (srcFile.exists()) {
            // Read BrandingManager.kt to get current appName
            var appName = "وكالة_طوفان_الأقصى"
            val brandingFile = file("src/main/java/com/example/util/BrandingManager.kt")
            if (brandingFile.exists()) {
                val lines = brandingFile.readLines()
                for (line in lines) {
                    if (line.contains("const val DEFAULT_APP_NAME =")) {
                        val parsed = line.substringAfter("=").trim().removeSurrounding("\"")
                        if (parsed.isNotEmpty()) {
                            appName = parsed
                        }
                    }
                }
            }
            val cleanAppName = appName.replace(" ", "_").replace("/", "_").replace("\\", "_")
            
            val dest1 = file("${rootDir}/${cleanAppName}.apk")
            val dest2Dir = file("${rootDir}/.build-outputs")
            val dest2 = file("${rootDir}/.build-outputs/app-debug.apk")
            val dest3Dir = file("${rootDir}/build-outputs")
            val dest3 = file("${rootDir}/build-outputs/app-debug.apk")
            val dest4 = file("${rootDir}/build-outputs/${cleanAppName}.apk")
            
            if (!dest2Dir.exists()) {
                dest2Dir.mkdirs()
            }
            if (!dest3Dir.exists()) {
                dest3Dir.mkdirs()
            }
            
            // Clean up any old .apk files in the root directory to avoid clutter
            file("${rootDir}").listFiles { f -> f.isFile && f.name.endsWith(".apk") && f.name != "${cleanAppName}.apk" }?.forEach { f ->
                f.delete()
                println("Cleaned up old APK: ${f.name}")
            }
            
            // Clean up any old .apk files in the build-outputs directory
            file("${rootDir}/build-outputs").listFiles { f -> f.isFile && f.name.endsWith(".apk") && f.name != "${cleanAppName}.apk" && f.name != "app-debug.apk" }?.forEach { f ->
                f.delete()
                println("Cleaned up old build-output APK: ${f.name}")
            }
            
            srcFile.copyTo(dest1, overwrite = true)
            srcFile.copyTo(dest2, overwrite = true)
            srcFile.copyTo(dest3, overwrite = true)
            srcFile.copyTo(dest4, overwrite = true)
            println("APK successfully copied to root as ${cleanAppName}.apk and build-outputs destinations.")
        } else {
            println("Source APK not found at: ${srcFile.absolutePath}")
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("syncBrandingData")
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy("copyApkToDestinations")
}

