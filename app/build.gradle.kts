import java.io.File
import java.util.Properties
import javax.inject.Inject
import org.gradle.process.ExecOperations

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
    versionCode = 3
    versionName = "1.12.1"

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
  abstract val sourceDirectory: DirectoryProperty

  private fun stripComments(source: String): String {
    val result = StringBuilder(source.length)
    var i = 0
    var inString = false
    var inBlockComment = false
    var inLineComment = false
    while (i < source.length) {
      val c = source[i]
      val next = if (i + 1 < source.length) source[i + 1] else '\u0000'
      when {
        inLineComment -> {
          if (c == '\n') {
            inLineComment = false
            result.append('\n')
          }
        }
        inBlockComment -> {
          if (c == '*' && next == '/') {
            inBlockComment = false
            i++
          } else if (c == '\n') {
            result.append('\n')
          }
        }
        inString -> {
          result.append(c)
          if (c == '\\' && i + 1 < source.length) {
            result.append(next)
            i++
          } else if (c == '"') {
            inString = false
          }
        }
        c == '/' && next == '/' -> {
          inLineComment = true
          i++
        }
        c == '/' && next == '*' -> {
          inBlockComment = true
          i++
        }
        c == '"' -> {
          inString = true
          result.append(c)
        }
        else -> result.append(c)
      }
      i++
    }
    return result.toString()
  }

  private fun extractCallArgumentWindow(source: String, openParenIndex: Int): String {
    var depth = 0
    var i = openParenIndex
    var inString = false
    while (i < source.length) {
      val c = source[i]
      if (inString) {
        if (c == '\\' && i + 1 < source.length) {
          i += 2
          continue
        }
        if (c == '"') inString = false
      } else {
        when (c) {
          '"' -> inString = true
          '(' -> depth++
          ')' -> {
            depth--
            if (depth == 0) return source.substring(openParenIndex + 1, i)
          }
        }
      }
      i++
    }
    return source.substring((openParenIndex + 1).coerceAtMost(source.length))
  }

  private fun extractTopLevelStringLiterals(expr: String): List<String> {
    val literals = mutableListOf<String>()
    var i = 0
    while (i < expr.length) {
      if (expr[i] == '"') {
        val sb = StringBuilder()
        i++
        while (i < expr.length && expr[i] != '"') {
          if (expr[i] == '\\' && i + 1 < expr.length) {
            sb.append(expr[i]).append(expr[i + 1])
            i += 2
          } else if (expr[i] == '$' && i + 1 < expr.length && expr[i + 1] == '{') {
            // Skip balanced ${...} template expression (including nested quotes/braces)
            var depth = 1
            i += 2
            while (i < expr.length && depth > 0) {
              when (expr[i]) {
                '{' -> depth++
                '}' -> depth--
                '"' -> {
                  i++
                  while (i < expr.length && expr[i] != '"') {
                    if (expr[i] == '\\' && i + 1 < expr.length) i += 2 else i++
                  }
                }
              }
              i++
            }
          } else if (expr[i] == '$' && i + 1 < expr.length && (expr[i + 1].isLetter() || expr[i + 1] == '_')) {
            i++
            while (i < expr.length && (expr[i].isLetterOrDigit() || expr[i] == '_')) i++
          } else {
            sb.append(expr[i])
            i++
          }
        }
        if (i < expr.length && expr[i] == '"') i++
        literals.add(sb.toString())
      } else {
        i++
      }
    }
    return literals
  }

  private fun findSuspiciousLiterals(
    expr: String,
    allowedLiterals: Set<String>,
    technicalPatterns: List<Regex>
  ): List<String> {
    val hits = mutableListOf<String>()
    for (raw in extractTopLevelStringLiterals(expr)) {
      val trimmed = raw.trim()
      if (trimmed.isEmpty() || allowedLiterals.contains(trimmed)) continue
      if (technicalPatterns.any { it.matches(trimmed) }) continue
      if (trimmed.any { it.isLetter() } && trimmed.contains(Regex("""[A-Za-z]{2,}"""))) {
        if (trimmed.matches(Regex("""^[\d\s\.\-\(\)/:,°NWSE%]+$"""))) continue
        if (trimmed.matches(Regex("""^[^\w]*\d+(?:KM|MI|km|mi|h|m|%)$"""))) continue
        if (trimmed.matches(Regex("""^[A-Za-z]{1,3}$""")) &&
          setOf("km", "mi", "min", "hr", "hrs", "am", "pm", "gal", "na", "ok").contains(trimmed.lowercase())
        ) continue
        if (trimmed.matches(Regex("""^(?:49\s+CFR\s*)?§?\s*\d+(?:\.\d+)*(?:\([a-z0-9]+\))*$"""))) continue
        if (trimmed.matches(Regex("""^SOR/\d{4}-\d+(?:\s*s\.\s*\d+(?:\(\d+\))?)?$"""))) continue
        if (trimmed.matches(Regex("""^https?://\S+$"""))) continue
        hits.add(trimmed)
      }
    }
    return hits
  }

  @TaskAction
  fun checkStrings() {
    val dir = sourceDirectory.orNull?.asFile ?: return
    if (!dir.exists()) return

    val excludedFiles = setOf(
      "AppLocalization.kt",
      "CustomDynamicStrings.kt",
      "AssetLanguageManager.kt",
      "CustomThemePalette.kt",
      "TerminalPresets.kt"
    )
    val allowedLiterals = setOf(
      "•", ":", "/", "-", " / ", " - ", "—", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "C",
      "14h", "16h", "AM", "PM", "km", "mi", "min", "h", "m", "+", "• ", " $", " ($)", "➔", "#",
      "+15m", "+30m", "+1h", "-15m", "1337 Air Mile", "USDOT", "N/A", "FMCSA", "DOT", "NSC", "DVIR",
      "HOS", "PDF", "CSV", "BAK", "GPS", "NOAA", "OLED", "PIN", "MPG", "L/100km", "GNU GPLv3", "GitHub"
    )
    val technicalPatterns = listOf(
      Regex("""^(?:application|text|image|audio|video)/[a-z0-9\.\-\+]+$"""),
      Regex("""^[a-z]+(?:_[a-z0-9]+)+$"""),
      Regex("""^%[-#+0,(]*\d*(?:\.\d+)?[a-zA-Z%]+$"""),
      Regex("""^#[0-9A-Fa-f]{6,8}$"""),
      Regex("""^.*\.(?:bak|pdf|csv|json|txt|png|jpg)$""", RegexOption.IGNORE_CASE),
      Regex("""^(?:MMM|yyyy|EEE|HH|hh|mm|ss|dd|EEEE)[\s,/\-:a-zA-Z•\.]+$"""),
      Regex("""^1337_[A-Za-z0-9_]+$""")
    )

    val textCallRegex = Regex("""\bText\s*\(""")
    val contentDescRegex = Regex("""\bcontentDescription\s*=\s*([^\n,\)]+)""")
    val toastRegex = Regex("""Toast\.makeText\s*\(""")
    val snackbarRegex = Regex("""\bshowSnackbar\s*\(""")
    val notifBuilderRegex = Regex("""\.(?:setContentTitle|setContentText|bigText|addAction)\s*\(""")
    val notifChannelRegex = Regex("""\bNotificationChannel\s*\(""")
    val chooserRegex = Regex("""Intent\.createChooser\s*\(""")

    val violations = mutableListOf<String>()

    dir.walkTopDown().filter { file ->
      if (file.extension != "kt") return@filter false
      val rel = file.relativeTo(dir).path.replace('\\', '/')
      if (file.name in excludedFiles) return@filter false
      rel == "MainActivity.kt" || rel.startsWith("ui/") || rel.startsWith("util/")
    }.forEach { file ->
      val rel = file.relativeTo(dir).path.replace('\\', '/')
      val cleanSource = stripComments(file.readText(Charsets.UTF_8))

      fun lineOf(offset: Int): Int = cleanSource.substring(0, offset.coerceAtMost(cleanSource.length)).count { it == '\n' } + 1

      // 1. Compose Text(...) — checks first/text argument including multi-line and if/else branches
      for (m in textCallRegex.findAll(cleanSource)) {
        val lineNum = lineOf(m.range.first)
        val openIdx = m.range.last
        val argWindow = extractCallArgumentWindow(cleanSource, openIdx)
        val firstArg = run {
          var depth = 0
          var inStr = false
          var endIdx = argWindow.length
          for (idx in argWindow.indices) {
            val ch = argWindow[idx]
            if (inStr) {
              if (ch == '\\' && idx + 1 < argWindow.length) continue
              if (ch == '"') inStr = false
            } else {
              when (ch) {
                '"' -> inStr = true
                '(', '{', '[' -> depth++
                ')', '}', ']' -> if (depth > 0) depth--
                ',' -> if (depth == 0) {
                  endIdx = idx
                  break
                }
              }
            }
          }
          argWindow.substring(0, endIdx).trim()
        }
        val targetExpr = if (firstArg.startsWith("text =")) {
          firstArg.removePrefix("text =").trim()
        } else {
          // If first arg is a named param other than text=, check named text= param in window
          val namedTextMatch = Regex("""\btext\s*=\s*""").find(argWindow)
          if (firstArg.contains(Regex("""^[a-zA-Z_]\w*\s*=""")) && namedTextMatch != null) {
            argWindow.substring(namedTextMatch.range.last + 1).substringBefore(",").trim()
          } else if (firstArg.contains(Regex("""^[a-zA-Z_]\w*\s*="""))) {
            ""
          } else {
            firstArg
          }
        }
        if (targetExpr.isNotEmpty() && !targetExpr.contains("strings.") && !targetExpr.contains("currentStrings.")) {
          for (lit in findSuspiciousLiterals(targetExpr, allowedLiterals, technicalPatterns)) {
            violations.add("$rel:$lineNum: [Text] Hardcoded string literal \"$lit\"")
          }
        } else if (targetExpr.isNotEmpty()) {
          // Catch mixed literals like "${strings.x} (Active)"
          val withoutStringsCalls = targetExpr
            .replace(Regex("""\$\{(?:currentStrings|strings)\.[A-Za-z0-9_]+(?:\([^)]*\))?\}"""), "")
            .replace(Regex("""(?:currentStrings|strings)\.[A-Za-z0-9_]+"""), "")
          for (lit in findSuspiciousLiterals(withoutStringsCalls, allowedLiterals, technicalPatterns)) {
            violations.add("$rel:$lineNum: [Text] Hardcoded literal fragment \"$lit\" alongside localized string")
          }
        }
      }

      // 2. Accessibility contentDescription = ...
      for (m in contentDescRegex.findAll(cleanSource)) {
        val expr = m.groupValues[1]
        if (!expr.contains("strings.") && !expr.contains("currentStrings.") && expr.contains("\"")) {
          val lineNum = lineOf(m.range.first)
          for (lit in findSuspiciousLiterals(expr, allowedLiterals, technicalPatterns)) {
            violations.add("$rel:$lineNum: [contentDescription] Hardcoded string literal \"$lit\"")
          }
        }
      }

      // 3. Toast.makeText(..., msg, ...)
      for (m in toastRegex.findAll(cleanSource)) {
        val argWindow = extractCallArgumentWindow(cleanSource, m.range.last)
        val lineNum = lineOf(m.range.first)
        val parts = argWindow.split(",", limit = 3)
        if (parts.size >= 2) {
          val msgExpr = parts[1].trim()
          if (!msgExpr.contains("strings.") && !msgExpr.contains("currentStrings.")) {
            for (lit in findSuspiciousLiterals(msgExpr, allowedLiterals, technicalPatterns)) {
              violations.add("$rel:$lineNum: [Toast] Hardcoded string literal \"$lit\"")
            }
          }
        }
      }

      // 4. showSnackbar(...)
      for (m in snackbarRegex.findAll(cleanSource)) {
        val argWindow = extractCallArgumentWindow(cleanSource, m.range.last)
        val lineNum = lineOf(m.range.first)
        if (!argWindow.contains("strings.") && !argWindow.contains("currentStrings.")) {
          for (lit in findSuspiciousLiterals(argWindow, allowedLiterals, technicalPatterns)) {
            violations.add("$rel:$lineNum: [Snackbar] Hardcoded string literal \"$lit\"")
          }
        }
      }

      // 5. Notification builder & NotificationChannel & Intent.createChooser
      val otherPatterns = listOf(
        "Notification" to notifBuilderRegex,
        "NotificationChannel" to notifChannelRegex,
        "Intent.createChooser" to chooserRegex
      )
      for ((tag, rx) in otherPatterns) {
        for (m in rx.findAll(cleanSource)) {
          val argWindow = extractCallArgumentWindow(cleanSource, m.range.last)
          val lineNum = lineOf(m.range.first)
          if (!argWindow.contains("strings.") && !argWindow.contains("currentStrings.")) {
            for (lit in findSuspiciousLiterals(argWindow, allowedLiterals, technicalPatterns)) {
              violations.add("$rel:$lineNum: [$tag] Hardcoded string literal \"$lit\"")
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
      throw GradleException("Found ${violations.size} hardcoded user-facing string(s). Please use AppLocalization strings.<property> instead.")
    } else {
      println("SUCCESS: No hard-coded user facing strings found across MainActivity, ui/, and util/.")
    }
  }
}

tasks.register<CheckHardcodedStringsTask>("checkHardcodedStrings") {
  group = "verification"
  description = "Scans MainActivity.kt, ui/, and util/ Kotlin files for hard-coded user-facing string literals."
  sourceDirectory.set(layout.projectDirectory.dir("src/main/java/com/danielsapps/airmile1337"))
}

tasks.named("check") {
  dependsOn("checkHardcodedStrings")
}

abstract class TranslatePendingStringsTask : DefaultTask() {
  @get:Inject
  abstract val execOperations: ExecOperations

  @get:Internal
  abstract val repoRootDir: DirectoryProperty

  @get:Input
  abstract val pythonExecutable: Property<String>

  @get:Input
  abstract val translationMode: Property<String>

  @get:Input
  abstract val offlineFallback: Property<Boolean>

  @TaskAction
  fun translatePending() {
    val rootDir = repoRootDir.get().asFile
    val python = pythonExecutable.get()
    val localProps = Properties().apply {
      val localPropsFile = File(rootDir, "local.properties")
      if (localPropsFile.isFile) {
        localPropsFile.inputStream().use { load(it) }
      }
    }
    val geminiKey =
      localProps.getProperty("GEMINI_API_KEY")?.trim()?.takeIf { it.isNotBlank() }
        ?: System.getenv("GEMINI_API_KEY")?.trim().orEmpty()
    val translateKey =
      localProps.getProperty("GOOGLE_TRANSLATE_API_KEY")?.trim()?.takeIf { it.isNotBlank() }
        ?: System.getenv("GOOGLE_TRANSLATE_API_KEY")?.trim().orEmpty()

    execOperations.exec {
      workingDir = rootDir
      commandLine(python, "tools/i18n/stage_string_changes.py")
    }

    val translateArgs = mutableListOf(
      python,
      "tools/i18n/translate_pending.py",
      "--mode",
      translationMode.get(),
    )
    if (offlineFallback.get()) {
      translateArgs += "--offline"
    }

    execOperations.exec {
      workingDir = rootDir
      if (geminiKey.isNotEmpty()) {
        environment("GEMINI_API_KEY", geminiKey)
      }
      if (translateKey.isNotEmpty()) {
        environment("GOOGLE_TRANSLATE_API_KEY", translateKey)
      }
      commandLine(translateArgs)
    }
  }
}

val requestedTaskNames = gradle.startParameter.taskNames.map { it.substringAfterLast(':').lowercase() }
val isUnitTestOrCompileOnlyInvocation =
  requestedTaskNames.isNotEmpty() &&
    requestedTaskNames.all { name ->
      name.startsWith("compile") ||
        name.startsWith("ksp") ||
        name.startsWith("test") ||
        name == "checkhardcodedstrings"
    } &&
    requestedTaskNames.none { name ->
      name.contains("release") ||
        name.contains("lint") ||
        name.contains("assemble") ||
        name.contains("bundle") ||
        name.contains("install") ||
        name.contains("package") ||
        name.contains("merge") ||
        name.contains("translatependingstrings") ||
        name == "check" ||
        name == "build"
    }

val isReleaseOrLintGraph =
  requestedTaskNames.isEmpty() ||
    requestedTaskNames.any { name ->
      name.contains("release") ||
        name.contains("lint") ||
        name.contains("bundle") ||
        name.contains("publish") ||
        name.contains("translatependingstrings") ||
        name == "check" ||
        name == "build"
    }

val isDebugOnlyGraph =
  !isReleaseOrLintGraph &&
    requestedTaskNames.any { name ->
      name.contains("debug") || name == "assemble"
    }

val translatePendingStrings = tasks.register<TranslatePendingStringsTask>("translatePendingStrings") {
  group = "localization"
  description = "Stages base English strings*.xml changes and drains pending_translations.json across all 59 ML Kit locales."
  repoRootDir.set(rootProject.layout.projectDirectory)
  pythonExecutable.set(providers.gradleProperty("i18nPython").orElse("python"))
  translationMode.set(if (isDebugOnlyGraph) "debug" else "strict")
  offlineFallback.set(isDebugOnlyGraph && gradle.startParameter.isOffline)
  outputs.upToDateWhen { false }
}

tasks.matching { task ->
  task.name == "mergeReleaseResources" ||
    task.name == "lintDebug" ||
    task.name == "lintAnalyzeDebug" ||
    task.name == "lintRelease" ||
    task.name == "lintVitalAnalyzeRelease" ||
    (!isUnitTestOrCompileOnlyInvocation && task.name == "mergeDebugResources")
}.configureEach {
  dependsOn(translatePendingStrings)
}

tasks.matching { task ->
  task.name == "mapReleaseSourceSetPaths" ||
    (!isUnitTestOrCompileOnlyInvocation && task.name == "mapDebugSourceSetPaths")
}.configureEach {
  mustRunAfter(translatePendingStrings)
}

