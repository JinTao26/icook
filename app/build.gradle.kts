plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.jintao.icook"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.jintao.icook"
        minSdk = 26
        targetSdk = 34
        versionCode = 62
        versionName = "0.3.58"
    }

    // 固定签名：keystore 跟着仓库走，本机和 CI 打出来的包签名一致，以后每个版本都能直接覆盖安装
    signingConfigs {
        create("stable") {
            storeFile = rootProject.file("signing/icook-release.jks")
            storePassword = "icook2026"
            keyAlias = "icook"
            keyPassword = "icook2026"
        }
    }

    buildTypes {
        debug {
            // 自用包也走一遍 R8：包体从 24MB 降到 12MB 左右，崩溃堆栈用 mapping 还原
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("stable")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("stable")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.0")
    // 线上菜谱的图片：带内存 / 磁盘缓存
    implementation("io.coil-kt:coil-compose:2.6.0")

    testImplementation("junit:junit:4.13.2")
}