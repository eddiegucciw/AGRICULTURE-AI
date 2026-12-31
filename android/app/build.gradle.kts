import org.gradle.api.tasks.Copy

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val generatedAgricultureRes = layout.buildDirectory.dir("generated/agricultureAiRes")

val prepareAgricultureAiImages by tasks.registering(Copy::class) {
    val imageAssets = rootProject.projectDir.resolve("../assets")
    from(imageAssets.resolve("icon.png")) { rename { "agriculture_ai_icon.png" } }
    from(imageAssets.resolve("loadpage.png")) { rename { "agriculture_ai_splash.png" } }
    from(imageAssets.resolve("dashboard_background.png"))
    from(imageAssets.resolve("ai_assistant_background.png"))
    from(imageAssets.resolve("intelligence_crop.jpg"))
    from(imageAssets.resolve("intelligence_livestock.jpg"))
    from(imageAssets.resolve("intelligence_soil.jpg"))
    from(imageAssets.resolve("intelligence_poultry.jpg"))
    from(imageAssets.resolve("intelligence_aquaculture.jpg"))
    from(imageAssets.resolve("intelligence_farm_management.jpg"))
    into(generatedAgricultureRes.map { it.dir("drawable-nodpi") })
}

android {
    namespace = "com.agricultureai.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.agricultureai.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
        buildConfigField(
            "String",
            "API_BASE_URL",
            "\"https://agriculture-ai-api.onrender.com/\""
        )
    }

    sourceSets.getByName("main").res.srcDir(generatedAgricultureRes)
    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

tasks.named("preBuild").configure { dependsOn(prepareAgricultureAiImages) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.7")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
