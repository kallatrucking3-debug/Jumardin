import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
}

android {
  namespace = "com.example"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.aistudio.sparepartgudang.jvkzpy"
    minSdk = 24
    targetSdk = 35
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.camera.camera2)
  implementation(libs.androidx.camera.core)
  implementation(libs.androidx.camera.lifecycle)
  implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.play.services.code.scanner)
  implementation(libs.mlkit.barcode.scanning)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

abstract class CopyAndZipTask : DefaultTask() {
    @get:Input
    abstract val rootDirPath: Property<String>
    
    @get:Input
    abstract val buildDirPath: Property<String>

    @TaskAction
    fun run() {
        val root = File(rootDirPath.get())
        val buildDir = File(buildDirPath.get())
        
        val prebuiltSrc = File(root, ".build-outputs/app-debug.apk")
        val localBuildSrc = File(buildDir, "outputs/apk/debug/app-debug.apk")
        
        println("--- copyAndZipApk Sync & Package Task ---")
        println("Root Dir: ${root.absolutePath}")
        println("Build Dir: ${buildDir.absolutePath}")
        println("Prebuilt APK exists: ${prebuiltSrc.exists()}, length: ${if (prebuiltSrc.exists()) prebuiltSrc.length() else 0}")
        println("Local APK exists: ${localBuildSrc.exists()}, length: ${if (localBuildSrc.exists()) localBuildSrc.length() else 0}")
        
        // Prioritize newly compiled local build over prebuilt template file
        val srcFile = if (localBuildSrc.exists() && localBuildSrc.length() > 0) {
            localBuildSrc
        } else if (prebuiltSrc.exists() && prebuiltSrc.length() > 0) {
            prebuiltSrc
        } else {
            if (localBuildSrc.exists()) localBuildSrc else prebuiltSrc
        }
        
        println("Selected source APK: ${srcFile.absolutePath}, size: ${srcFile.length()} bytes")
        
        if (srcFile.exists() && srcFile.length() > 0) {
            val destDapatkan = File(root, "Dapatkan_APK_Disini/GudangPart.apk")
            val destRoot = File(root, "GudangPart.apk")
            
            destDapatkan.parentFile?.mkdirs()
            destRoot.parentFile?.mkdirs()
            
            srcFile.copyTo(destDapatkan, overwrite = true)
            srcFile.copyTo(destRoot, overwrite = true)
            
            println("Copied to destDapatkan: ${destDapatkan.absolutePath}, size: ${destDapatkan.length()}")
            println("Copied to destRoot: ${destRoot.absolutePath}, size: ${destRoot.length()}")
            
            // Zip GudangPart_APK.zip in Dapatkan_APK_Disini
            val zipFileDapatkan = File(root, "Dapatkan_APK_Disini/GudangPart_APK.zip")
            if (zipFileDapatkan.exists()) {
                zipFileDapatkan.delete()
            }
            
            var fosDapatkan: FileOutputStream? = null
            var zosDapatkan: ZipOutputStream? = null
            var fisDapatkan: FileInputStream? = null
            try {
                fosDapatkan = FileOutputStream(zipFileDapatkan)
                zosDapatkan = ZipOutputStream(fosDapatkan)
                val entry = ZipEntry("GudangPart.apk")
                zosDapatkan.putNextEntry(entry)
                
                fisDapatkan = FileInputStream(destDapatkan)
                val buffer = ByteArray(8192)
                var bytesRead = fisDapatkan.read(buffer)
                while (bytesRead != -1) {
                    zosDapatkan.write(buffer, 0, bytesRead)
                    bytesRead = fisDapatkan.read(buffer)
                }
                zosDapatkan.closeEntry()
            } finally {
                try { fisDapatkan?.close() } catch (e: Exception) {}
                try { zosDapatkan?.close() } catch (e: Exception) {}
                try { fosDapatkan?.close() } catch (e: Exception) {}
            }
            
            println("Zipped destDapatkan zip: ${zipFileDapatkan.absolutePath}, size: ${zipFileDapatkan.length()}")
            
            // Zip GudangPart_APK.zip in root
            val zipFileRoot = File(root, "GudangPart_APK.zip")
            if (zipFileRoot.exists()) {
                zipFileRoot.delete()
            }
            
            var fosRoot: FileOutputStream? = null
            var zosRoot: ZipOutputStream? = null
            var fisRoot: FileInputStream? = null
            try {
                fosRoot = FileOutputStream(zipFileRoot)
                zosRoot = ZipOutputStream(fosRoot)
                val entry = ZipEntry("GudangPart.apk")
                zosRoot.putNextEntry(entry)
                
                fisRoot = FileInputStream(destRoot)
                val buffer = ByteArray(8192)
                var bytesRead = fisRoot.read(buffer)
                while (bytesRead != -1) {
                    zosRoot.write(buffer, 0, bytesRead)
                    bytesRead = fisRoot.read(buffer)
                }
                zosRoot.closeEntry()
            } finally {
                try { fisRoot?.close() } catch (e: Exception) {}
                try { zosRoot?.close() } catch (e: Exception) {}
                try { fosRoot?.close() } catch (e: Exception) {}
            }
            
            println("Zipped destRoot zip: ${zipFileRoot.absolutePath}, size: ${zipFileRoot.length()}")
        } else {
            println("Warning: Source APK file does not exist or is empty! Cannot pack ZIP files.")
        }
    }
}

tasks.register<CopyAndZipTask>("copyAndZipApk") {
    dependsOn("assembleDebug")
    rootDirPath.set(rootDir.absolutePath)
    buildDirPath.set(layout.buildDirectory.get().asFile.absolutePath)
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy("copyAndZipApk")
}


