import kz.evko.navigation.helpers.NavigationAnimation

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kogen.di)
    alias(libs.plugins.kogen.navigation)
}

android {
    namespace = "com.kogen.money"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.kogen.money"
        minSdk = 25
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
    buildFeatures {
        compose = true
    }
}

koGenDi {
    packageName = "com.kogen.money"
    includeViewModelInjector = true
}

// KSP само пишет сгенерённые файлы в build/generated/ksp/<variant>/kotlin, но с built-in Kotlin
// (AGP 9) оно всё ещё регистрирует эту папку через старый kotlin.sourceSets DSL — тот самый,
// который выше запрещён (см. android.disallowKotlinSourceSets в gradle.properties). Это известный
// баг самого KSP: https://github.com/google/ksp/issues/2729. android.disallowKotlinSourceSets=false
// убирает ошибку сборки, но не чинит индексацию в студии — она смотрит на официальный
// androidComponents API, поэтому регистрируем эту же папку ещё и через него.
androidComponents {
    onVariants { variant ->
        variant.sources.kotlin?.addStaticSourceDirectory("build/generated/ksp/${variant.name}/kotlin")
    }
}

koGenNavigation {
    packageName = "com.kogen.money"
    screenSuffix = "Container"
    // Home/Settings/Statistics — вкладки одного общего боттом-бара, не стек "экран за экраном",
    // так что слайд-переход тут неуместен (см. общий Scaffold в BudgetAppScaffold.kt).
    defaultAnimation = NavigationAnimation.None
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    debugImplementation(libs.androidx.ui.tooling)

    implementation(libs.androidx.navigation)
    implementation(libs.androidx.runtime.android)
    implementation(libs.androidx.lifecycle.viewmodel.compose.android)

    implementation(libs.androidArc)
}
