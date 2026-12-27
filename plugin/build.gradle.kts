import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

val godotVersion = "4.8.0.stable"
val addonName = "mobile_webview"

android {
    namespace = "io.github.gentokuchuu.mobilewebview"
    compileSdk = 36
    buildToolsVersion = "36.1.0"

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        warningsAsErrors = true
        disable += listOf("GradleDependency", "AndroidGradlePluginVersion", "NewerVersionAvailable")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    compileOnly("org.godotengine:godot:$godotVersion")
    compileOnly("androidx.activity:activity:1.8.1")
    testImplementation("junit:junit:4.13.2")
}

val assembleAddon by tasks.registering(Sync::class) {
    from(rootProject.layout.projectDirectory.dir("addon"))
    from(tasks.named("bundleReleaseAar")) {
        into("bin")
        rename { "mobile_webview.aar" }
    }
    into(rootProject.layout.buildDirectory.dir("addons/$addonName"))
}

tasks.register<Sync>("buildAddon") {
    from(assembleAddon)
    into(rootProject.layout.projectDirectory.dir("demo/addons/$addonName"))
}
