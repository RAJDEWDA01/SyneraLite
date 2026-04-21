plugins {
    alias(libs.plugins.android.application)
}

val releaseApiBaseUrl = providers
    .gradleProperty("SYNERA_RELEASE_API_BASE_URL")
    .orElse("https://api.synera.example.com/")
val releaseWsBaseUrl = providers
    .gradleProperty("SYNERA_RELEASE_WS_BASE_URL")
    .orElse("wss://api.synera.example.com/ws/websocket")
val releaseStompDestinationChat = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_DESTINATION_CHAT")
    .orElse("/app/chat")
val releaseStompDestinationTyping = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_DESTINATION_TYPING")
    .orElse("/app/typing")
val releaseStompDestinationReadReceipt = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_DESTINATION_READ_RECEIPT")
    .orElse("/app/read-receipt")
val releaseStompTopicMessagesPrefixes = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_TOPIC_MESSAGES_PREFIXES")
    .orElse("/queue/messages/user/")
val releaseStompTopicTypingPrefixes = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_TOPIC_TYPING_PREFIXES")
    .orElse("/queue/typing/user/")
val releaseStompTopicReadReceiptPrefixes = providers
    .gradleProperty("SYNERA_RELEASE_STOMP_TOPIC_READ_RECEIPT_PREFIXES")
    .orElse("/queue/read-receipts/user/")

val debugApiBaseUrl = providers
    .gradleProperty("SYNERA_DEBUG_API_BASE_URL")
    .orElse("http://127.0.0.1:8081/")
val debugWsBaseUrl = providers
    .gradleProperty("SYNERA_DEBUG_WS_BASE_URL")
    .orElse("ws://127.0.0.1:8081/ws/websocket")
val debugStompDestinationChat = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_DESTINATION_CHAT")
    .orElse("/app/chat")
val debugStompDestinationTyping = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_DESTINATION_TYPING")
    .orElse("/app/typing")
val debugStompDestinationReadReceipt = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_DESTINATION_READ_RECEIPT")
    .orElse("/app/read-receipt")
val debugStompTopicMessagesPrefixes = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_TOPIC_MESSAGES_PREFIXES")
    .orElse("/queue/messages/user/")
val debugStompTopicTypingPrefixes = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_TOPIC_TYPING_PREFIXES")
    .orElse("/queue/typing/user/")
val debugStompTopicReadReceiptPrefixes = providers
    .gradleProperty("SYNERA_DEBUG_STOMP_TOPIC_READ_RECEIPT_PREFIXES")
    .orElse("/queue/read-receipts/user/")

android {
    namespace = "com.example.syneralite"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.syneralite"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["usesCleartextTraffic"] = false
        buildConfigField("String", "API_BASE_URL", "\"${releaseApiBaseUrl.get()}\"")
        buildConfigField("String", "WS_BASE_URL", "\"${releaseWsBaseUrl.get()}\"")
        buildConfigField("String", "STOMP_DESTINATION_CHAT", "\"${releaseStompDestinationChat.get()}\"")
        buildConfigField("String", "STOMP_DESTINATION_TYPING", "\"${releaseStompDestinationTyping.get()}\"")
        buildConfigField("String", "STOMP_DESTINATION_READ_RECEIPT", "\"${releaseStompDestinationReadReceipt.get()}\"")
        buildConfigField("String", "STOMP_TOPIC_MESSAGES_PREFIXES", "\"${releaseStompTopicMessagesPrefixes.get()}\"")
        buildConfigField("String", "STOMP_TOPIC_TYPING_PREFIXES", "\"${releaseStompTopicTypingPrefixes.get()}\"")
        buildConfigField("String", "STOMP_TOPIC_READ_RECEIPT_PREFIXES", "\"${releaseStompTopicReadReceiptPrefixes.get()}\"")
    }

    buildTypes {
        debug {
            manifestPlaceholders["usesCleartextTraffic"] = true
            buildConfigField("String", "API_BASE_URL", "\"${debugApiBaseUrl.get()}\"")
            buildConfigField("String", "WS_BASE_URL", "\"${debugWsBaseUrl.get()}\"")
            buildConfigField("String", "STOMP_DESTINATION_CHAT", "\"${debugStompDestinationChat.get()}\"")
            buildConfigField("String", "STOMP_DESTINATION_TYPING", "\"${debugStompDestinationTyping.get()}\"")
            buildConfigField("String", "STOMP_DESTINATION_READ_RECEIPT", "\"${debugStompDestinationReadReceipt.get()}\"")
            buildConfigField("String", "STOMP_TOPIC_MESSAGES_PREFIXES", "\"${debugStompTopicMessagesPrefixes.get()}\"")
            buildConfigField("String", "STOMP_TOPIC_TYPING_PREFIXES", "\"${debugStompTopicTypingPrefixes.get()}\"")
            buildConfigField("String", "STOMP_TOPIC_READ_RECEIPT_PREFIXES", "\"${debugStompTopicReadReceiptPrefixes.get()}\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = true
        abortOnError = true
        disable += "AndroidGradlePluginVersion"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.stomp)
    implementation(libs.rxjava2)
    implementation(libs.rxandroid)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
