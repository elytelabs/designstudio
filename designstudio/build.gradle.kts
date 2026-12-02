plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

android {
    namespace = "com.elytelabs.designstudio"
    compileSdk = 37

    defaultConfig {
        minSdk = 25

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        viewBinding = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                groupId = (findProperty("group") as? String)?.takeIf { it.isNotBlank() && it != "unspecified" }
                    ?: "com.github.elytelabs"
                artifactId = "designstudio"
                version = (findProperty("version") as? String)?.takeIf { it.isNotBlank() && it != "unspecified" }
                    ?: "1.0.2"
                from(components["release"])

                pom {
                    name.set("DesignStudio")
                    description.set("Universal Creative Card Design Studio and Typography Suite for Android")
                    url.set("https://github.com/elytelabs/designstudio")

                    licenses {
                        license {
                            name.set("Apache 2.0")
                            url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                }
            }
        }
    }
}