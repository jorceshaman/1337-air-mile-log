import java.io.File
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
}

android {
  namespace = "com.danielsapps.airmile1337"
  compileSdk = 37

  defaultConfig {
    applicationId = "com.danielsapps.airmile1337"
    minSdk = 29
    targetSdk = 37
    versionCode = 2
    versionName = "1.12.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  val localProperties = Properties().apply {
    val content = providers.fileContents(
      rootProject.layout.projectDirectory.file("local.properties")
    ).asText.orNull
    if (content != null) {
      load(content.reader())
    }
  }

  val keystorePropertiesPath =
    localProperties.getProperty("KEYSTORE_PROPERTIES_FILE")?.takeIf { it.isNotBlank() }
      ?: providers.environmentVariable("KEYSTORE_PROPERTIES_FILE").orNull?.takeIf { it.isNotBlank() }

  val keystorePropertiesFile = keystorePropertiesPath?.let { path ->
    val candidate = File(path)
    if (candidate.isAbsolute) candidate else rootProject.file(path)
  }

  val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile != null) {
      val content = providers.fileContents(
        layout.file(providers.provider { keystorePropertiesFile })
      ).asText.orNull
      if (content != null) {
        load(content.reader())
      }
    }
  }

  fun releaseSigningProp(keystoreKey: String, fallbackKey: String): String? =
    keystoreProperties.getProperty(keystoreKey)?.takeIf { it.isNotBlank() }
      ?: localProperties.getProperty(fallbackKey)?.takeIf { it.isNotBlank() }
      ?: providers.environmentVariable(fallbackKey).orNull?.takeIf { it.isNotBlank() }

  val releaseStoreFileRaw = releaseSigningProp("storeFile", "RELEASE_STORE_FILE")
  val releaseStorePassword = releaseSigningProp("storePassword", "RELEASE_STORE_PASSWORD")
  val releaseKeyAlias = releaseSigningProp("keyAlias", "RELEASE_KEY_ALIAS")
  val releaseKeyPassword = releaseSigningProp("keyPassword", "RELEASE_KEY_PASSWORD")

  val releaseStoreFile = releaseStoreFileRaw?.let { raw ->
    val direct = File(raw)
    when {
      direct.isAbsolute -> direct
      keystorePropertiesFile != null && keystoreProperties.getProperty("storeFile")?.isNotBlank() == true ->
        File(keystorePropertiesFile.parentFile, raw)
      else -> rootProject.file(raw)
    }
  }

  val hasReleaseSigning =
    releaseStoreFile != null &&
      releaseStorePassword != null &&
      releaseKeyAlias != null &&
      releaseKeyPassword != null

  signingConfigs {
    if (hasReleaseSigning) {
      create("release") {
        storeFile = releaseStoreFile
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (hasReleaseSigning) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
    debug {
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
  }
  lint {
    disable += "InvalidFragmentVersionForActivityResult"
    abortOnError = false
    checkReleaseBuilds = false
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

androidComponents {
  onVariants(selector().withBuildType("release")) { variant ->
    variant.outputs.forEach { output ->
      output.outputFileName.set(
        output.versionName.map { versionName -> "1337-Air-Mile-Log-v$versionName.apk" }
      )
    }
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

ksp {
  arg("room.generateKotlin", "true")
}

tasks.withType<Test>().configureEach {
  maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(2)
  jvmArgs(
    "--add-opens=java.base/java.lang=ALL-UNNAMED",
    "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
    "--add-opens=java.base/java.io=ALL-UNNAMED",
    "--add-opens=java.base/java.net=ALL-UNNAMED",
    "--add-opens=java.base/java.security=ALL-UNNAMED",
    "--add-opens=java.base/java.util=ALL-UNNAMED",
    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
    "--add-opens=java.base/sun.misc=ALL-UNNAMED",
    "--enable-native-access=ALL-UNNAMED",
  )
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.coroutines.play.services)
  implementation(libs.play.services.location)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}

abstract class CheckHardcodedStringsTask : DefaultTask() {
  @get:Internal
  abstract val uiDirectory: DirectoryProperty

  @TaskAction
  fun checkStrings() {
    val dir = uiDirectory.orNull?.asFile ?: return
    if (!dir.exists()) return

    val hardcodedTextRegex = Regex("""Text\(\s*"([A-Za-z0-9\s,\.!\?\-\(\):/\$\%\+]+)"\s*\)""")
    val allowedLiterals = setOf(
      "•", ":", "/", "-", " / ", " - ", "0", "1", "14h", "16h", "AM", "PM", "km", "mi", "min", "h", "m", "+", "• ", " $", " ($)", "➔", "#", "OK", "Cancel", "Enter",
      "+15m", "+30m", "+1h", "-15m", "• 16H EXEMPT"
    )

    val violations = mutableListOf<String>()

    dir.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
      val lines = file.readLines()
      lines.forEachIndexed { index, line ->
        val trimmed = line.trim()
        if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("import") || trimmed.contains("testTag") || trimmed.contains("placeholder =")) {
          return@forEachIndexed
        }

        val matches = hardcodedTextRegex.findAll(line)
        for (match in matches) {
          val literal = match.groupValues[1].trim()
          if (literal.isNotEmpty() && !allowedLiterals.contains(literal) && literal.any { it.isLetter() } && !literal.matches(Regex("""^\d+(\.\d+)?[a-zA-Z%]*$"""))) {
            if (!line.contains("strings.") && !line.contains("currentStrings.")) {
              violations.add("${file.name}:${index + 1}: Found hardcoded string literal \"$literal\" in line: $trimmed")
            }
          }
        }
      }
    }

    if (violations.isNotEmpty()) {
      println("==================================================================")
      println("HARD-CODED USER FACING STRING CHECK FAILED:")
      violations.forEach { println("  [ERROR] $it") }
      println("==================================================================")
      throw GradleException("Found ${violations.size} hardcoded user-facing string(s) in UI files. Please use AppLocalization strings.<property> instead.")
    } else {
      println("SUCCESS: No hard-coded user facing strings found in UI files.")
    }
  }
}

tasks.register<CheckHardcodedStringsTask>("checkHardcodedStrings") {
  group = "verification"
  description = "Scans UI Kotlin source files in app/src/main/java/com/danielsapps/airmile1337/ui/ for hard-coded user-facing string literals."
  uiDirectory.set(layout.projectDirectory.dir("src/main/java/com/danielsapps/airmile1337/ui"))
}

tasks.named("check") {
  dependsOn("checkHardcodedStrings")
}

