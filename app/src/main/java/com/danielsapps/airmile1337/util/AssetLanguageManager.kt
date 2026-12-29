package com.danielsapps.airmile1337.util

import android.content.Context
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages static bundled JSON language translation dictionaries loaded on-demand from app assets.
 * Keeps memory footprint ultra-lean by parsing JSON dictionaries only when requested.
 */
object AssetLanguageManager {
    private const val ASSETS_LANG_DIR = "languages"
    private val memoryCache = ConcurrentHashMap<String, Map<String, String>>()
    private val METADATA_KEYS = setOf("language_code", "language_name", "flag_emoji", "instructions", "author")

    val BUNDLED_ASSET_LANGUAGES: List<LanguageOption> = listOf(
        // Primary non-English Language (Prominent)
        LanguageOption("fr", "Français (Canada)", "🇨🇦"),

        // Standard Catalog: Unified 58 Full-Translation Languages in Alphabetical Order
        LanguageOption("af", "Afrikaans • Afrikaans", "🇿🇦"),
        LanguageOption("sq", "Albanian • Shqip", "🇦🇱"),
        LanguageOption("ar", "Arabic • العربية", "🇸🇦"),
        LanguageOption("be", "Belarusian • Беларуская", "🇧🇾"),
        LanguageOption("bn", "Bengali • বাংলা", "🇧🇩"),
        LanguageOption("bg", "Bulgarian • Български", "🇧🇬"),
        LanguageOption("ca", "Catalan • Català", "🇪🇸"),
        LanguageOption("zh", "Chinese (Simplified) • 中文", "🇨🇳"),
        LanguageOption("hr", "Croatian • Hrvatski", "🇭🇷"),
        LanguageOption("cs", "Czech • Čeština", "🇨🇿"),
        LanguageOption("da", "Danish • Dansk", "🇩🇰"),
        LanguageOption("nl", "Dutch • Nederlands", "🇳🇱"),
        LanguageOption("eo", "Esperanto • Esperanto", "🌍"),
        LanguageOption("et", "Estonian • Eesti", "🇪🇪"),
        LanguageOption("fi", "Finnish • Suomi", "🇫🇮"),
        LanguageOption("gl", "Galician • Galego", "🇪🇸"),
        LanguageOption("ka", "Georgian • ქართული", "🇬🇪"),
        LanguageOption("de", "German • Deutsch", "🇩🇪"),
        LanguageOption("el", "Greek • Ελληνικά", "🇬🇷"),
        LanguageOption("gu", "Gujarati • ગુજરાતી", "🇮🇳"),
        LanguageOption("ht", "Haitian Creole • Kreyòl ayisyen", "🇭🇹"),
        LanguageOption("he", "Hebrew • עברית", "🇮🇱"),
        LanguageOption("hi", "Hindi • हिन्दी", "🇮🇳"),
        LanguageOption("hu", "Hungarian • Magyar", "🇭🇺"),
        LanguageOption("is", "Icelandic • Íslenska", "🇮🇸"),
        LanguageOption("id", "Indonesian • Bahasa Indonesia", "🇮🇩"),
        LanguageOption("ga", "Irish • Gaeilge", "🇮🇪"),
        LanguageOption("it", "Italian • Italiano", "🇮🇹"),
        LanguageOption("ja", "Japanese • 日本語", "🇯🇵"),
        LanguageOption("kn", "Kannada • ಕನ್ನಡ", "🇮🇳"),
        LanguageOption("ko", "Korean • 한국어", "🇰🇷"),
        LanguageOption("lv", "Latvian • Latviešu", "🇱🇻"),
        LanguageOption("lt", "Lithuanian • Lietuvių", "🇱🇹"),
        LanguageOption("mk", "Macedonian • Македонски", "🇲🇰"),
        LanguageOption("ms", "Malay • Bahasa Melayu", "🇲🇾"),
        LanguageOption("mt", "Maltese • Malti", "🇲🇹"),
        LanguageOption("mr", "Marathi • मराठी", "🇮🇳"),
        LanguageOption("no", "Norwegian • Norsk", "🇳🇴"),
        LanguageOption("fa", "Persian • فارسی", "🇮🇷"),
        LanguageOption("pl", "Polish • Polski", "🇵🇱"),
        LanguageOption("pt", "Portuguese • Português", "🇧🇷"),
        LanguageOption("pa", "Punjabi • ਪੰਜਾਬੀ", "🇨🇦"),
        LanguageOption("ro", "Romanian • Română", "🇷🇴"),
        LanguageOption("ru", "Russian • Русский", "🇷🇺"),
        LanguageOption("sk", "Slovak • Slovenčina", "🇸🇰"),
        LanguageOption("sl", "Slovenian • Slovenščina", "🇸🇮"),
        LanguageOption("es", "Spanish • Español", "🇲🇽"),
        LanguageOption("sw", "Swahili • Kiswahili", "🇰🇪"),
        LanguageOption("sv", "Swedish • Svenska", "🇸🇪"),
        LanguageOption("tl", "Tagalog (Filipino)", "🇵🇭"),
        LanguageOption("ta", "Tamil • தமிழ்", "🇮🇳"),
        LanguageOption("te", "Telugu • తెలుగు", "🇮🇳"),
        LanguageOption("th", "Thai • ไทย", "🇹🇭"),
        LanguageOption("tr", "Turkish • Türkçe", "🇹🇷"),
        LanguageOption("uk", "Ukrainian • Українська", "🇺🇦"),
        LanguageOption("ur", "Urdu • اردو", "🇵🇰"),
        LanguageOption("vi", "Vietnamese • Tiếng Việt", "🇻🇳"),
        LanguageOption("cy", "Welsh • Cymraeg", "🇬🇧")
    )

    private val BUNDLED_ASSET_CODES: Set<String> = BUNDLED_ASSET_LANGUAGES.map { it.code }.toSet()

    fun isAssetLanguage(code: String): Boolean {
        return BUNDLED_ASSET_CODES.contains(code.lowercase().trim())
    }

    fun getTranslations(context: Context?, code: String): Map<String, String> {
        val cleanCode = code.lowercase().trim()
        memoryCache[cleanCode]?.let { return it }

        val assetPath = "$ASSETS_LANG_DIR/$cleanCode.json"

        // 1. Try Android Context assets
        if (context != null) {
            try {
                val jsonString = context.assets.open(assetPath).use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { reader ->
                        reader.readText()
                    }
                }
                val map = parseJsonTranslations(jsonString)
                if (map.isNotEmpty()) {
                    memoryCache[cleanCode] = map
                    return map
                }
            } catch (_: Throwable) {
            }
        }

        // 2. Fallback for JVM unit tests without Android Context
        try {
            var searchDir: File? = File(System.getProperty("user.dir") ?: ".")
            var target: File? = null
            while (searchDir != null) {
                val candidate1 = File(searchDir, "app/src/main/assets/$assetPath")
                val candidate2 = File(searchDir, "src/main/assets/$assetPath")
                if (candidate1.exists() && candidate1.isFile) {
                    target = candidate1
                    break
                }
                if (candidate2.exists() && candidate2.isFile) {
                    target = candidate2
                    break
                }
                searchDir = searchDir.parentFile
            }
            if (target != null && target.isFile) {
                val jsonString = target.readText(StandardCharsets.UTF_8)
                val map = parseJsonTranslations(jsonString)
                if (map.isNotEmpty()) {
                    memoryCache[cleanCode] = map
                    return map
                }
            }
        } catch (_: Throwable) {
        }

        return emptyMap()
    }

    fun parseJsonTranslations(jsonString: String): Map<String, String> {
        try {
            val root = JSONObject(jsonString)
            val translations = mutableMapOf<String, String>()

            val stringsObj = root.optJSONObject("strings")
            if (stringsObj != null) {
                val nestedKeys = stringsObj.keys()
                while (nestedKeys.hasNext()) {
                    val key = nestedKeys.next()
                    val value = stringsObj.opt(key)
                    if (value is String && value.isNotBlank()) {
                        translations[key] = value
                    }
                }
            }

            val rootKeys = root.keys()
            while (rootKeys.hasNext()) {
                val key = rootKeys.next()
                if (key == "strings" || key in METADATA_KEYS) continue
                val value = root.opt(key)
                if (value is String && value.isNotBlank()) {
                    translations[key] = value
                }
            }

            if (translations.isNotEmpty()) {
                return translations
            }
        } catch (_: Throwable) {
            // Fall back to pure-Kotlin JSON parser (e.g., in local JVM unit tests where org.json is unmocked)
        }

        return try {
            parseJsonTranslationsPureKotlin(jsonString)
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun parseJsonTranslationsPureKotlin(jsonString: String): Map<String, String> {
        val root = PureJsonParser(jsonString).parseRootObject() ?: return emptyMap()
        val translations = mutableMapOf<String, String>()

        val nested = root["strings"]
        if (nested is Map<*, *>) {
            for ((k, v) in nested) {
                if (k is String && v is String && v.isNotBlank()) {
                    translations[k] = v
                }
            }
        }

        for ((k, v) in root) {
            if (k == "strings" || k in METADATA_KEYS) continue
            if (v is String && v.isNotBlank()) {
                translations[k] = v
            }
        }
        return translations
    }

    private class PureJsonParser(private val input: String) {
        private var index = 0
        private val len = input.length

        fun parseRootObject(): Map<String, Any?>? {
            skipWhitespace()
            if (index < len && input[index] == '\uFEFF') index++
            skipWhitespace()
            if (index >= len || input[index] != '{') return null
            return parseObject()
        }

        private fun skipWhitespace() {
            while (index < len && input[index].isWhitespace()) {
                index++
            }
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (index >= len) throw IllegalArgumentException("Unexpected end of JSON")
            return when (input[index]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            index++ // '{'
            skipWhitespace()
            if (index < len && input[index] == '}') {
                index++
                return map
            }
            while (index < len) {
                skipWhitespace()
                if (input[index] != '"') throw IllegalArgumentException("Expected string key at $index")
                val key = parseString()
                skipWhitespace()
                if (index >= len || input[index] != ':') throw IllegalArgumentException("Expected ':' at $index")
                index++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (index < len && input[index] == ',') {
                    index++
                    continue
                }
                if (index < len && input[index] == '}') {
                    index++
                    return map
                }
                throw IllegalArgumentException("Expected ',' or '}' at $index")
            }
            throw IllegalArgumentException("Unterminated JSON object")
        }

        private fun parseArray(): List<Any?> {
            val list = ArrayList<Any?>()
            index++ // '['
            skipWhitespace()
            if (index < len && input[index] == ']') {
                index++
                return list
            }
            while (index < len) {
                list.add(parseValue())
                skipWhitespace()
                if (index < len && input[index] == ',') {
                    index++
                    continue
                }
                if (index < len && input[index] == ']') {
                    index++
                    return list
                }
                throw IllegalArgumentException("Expected ',' or ']' at $index")
            }
            throw IllegalArgumentException("Unterminated JSON array")
        }

        private fun parseString(): String {
            index++ // opening '"'
            val sb = StringBuilder()
            while (index < len) {
                val c = input[index++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (index >= len) throw IllegalArgumentException("Unterminated escape")
                        when (val esc = input[index++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (index + 4 > len) throw IllegalArgumentException("Invalid unicode escape")
                                val hex = input.substring(index, index + 4)
                                sb.append(hex.toInt(16).toChar())
                                index += 4
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(c)
                }
            }
            throw IllegalArgumentException("Unterminated JSON string")
        }

        private fun parseLiteral(literal: String, result: Any?): Any? {
            if (!input.startsWith(literal, index)) {
                throw IllegalArgumentException("Invalid JSON literal at $index")
            }
            index += literal.length
            return result
        }

        private fun parseNumber(): Number {
            val start = index
            if (input[index] == '-') index++
            while (index < len && (input[index].isDigit() || input[index] in ".eE+-")) {
                index++
            }
            val numStr = input.substring(start, index)
            return numStr.toLongOrNull() ?: numStr.toDouble()
        }
    }

    fun clearCache() {
        memoryCache.clear()
    }
}
