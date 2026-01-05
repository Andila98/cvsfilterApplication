package com.andila98.cvsfilterapplication.utils

import android.util.Log
import com.andila98.cvsfilterapplication.data.model.User
import java.nio.charset.Charset

object CsvParser {

    /**
     * Parse CSV content with proper encoding handling for Cyrillic text
     * Fixes mojibake issues caused by Windows-1251 being read as Latin-1/UTF-8
     */
    fun parse(csvContent: String): List<User> {
        // Try to fix mojibake by re-decoding if necessary
        val correctedContent = fixMojibake(csvContent)

        val lines = correctedContent.trim().split("\n")
        if (lines.isEmpty()) {
            Log.d("CsvParser", "Empty CSV content")
            return emptyList()
        }

        val headers = lines[0].split("\t").map { it.trim().lowercase() }
        Log.d("CsvParser", "Headers found: $headers")

        // Create header index map
        val headerMap = mutableMapOf<String, Int>()
        headers.forEachIndexed { index, header ->
            headerMap[header] = index
        }

        return lines.drop(1)
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                try {
                    val values = line.split("\t").map { it.trim() }

                    // Safe getter with fallback
                    fun getString(vararg keys: String, default: String = ""): String {
                        for (key in keys) {
                            val index = headerMap[key] ?: continue
                            if (index < values.size) {
                                val value = values[index]
                                return if (value.isEmpty()) default else value
                            }
                        }
                        return default
                    }

                    fun getInt(vararg keys: String, default: Int = 0): Int {
                        for (key in keys) {
                            val index = headerMap[key] ?: continue
                            if (index < values.size) {
                                return values[index].toIntOrNull() ?: default
                            }
                        }
                        return default
                    }

                    User(
                        id = getString("id", "user_id"),
                        firstName = getString("first_name", "firstname"),
                        lastName = getString("last_name", "lastname"),
                        cityId = getInt("city_id", "cityid"),
                        cityTitle = getString("city_title", "city"),
                        countryId = getInt("country_id", "countryid"),
                        countryTitle = getString("country_title", "country"),
                        lastSeen = getString("last_seen", "lastseen"),
                        sex = getInt("sex"),
                        followersCount = getInt("followers_count", "followerscount"),
                        bdate = getString("bdate", "birth_date"),
                        byear = getInt("byear", "birth_year"),
                        // ============ NEW FIELDS WITH FALLBACKS ============
                        canPost = getInt("can_post", "canpost"),
                        canWritePrivateMessage = getInt("can_write_private_message", "canwriteprivatemessage"),
                        mobilePhone = getString("mobile_phone", "mobilephone"),
                        homePhone = getString("home_phone", "homephone"),
                        canAccessClosed = getInt("can_access_closed", "canaccessclosed"),
                        isClosed = getInt("is_closed", "isclosed"),
                        relation = getString("relation"),
                        interests = getString("interests")
                    )
                } catch (e: Exception) {
                    Log.e("CsvParser", "Error parsing line: $line", e)
                    null
                }
            }
    }

    /**
     * Fix mojibake caused by Windows-1251 being misinterpreted as Latin-1/UTF-8
     * This happens when Cyrillic text gets corrupted during import
     */
    private fun fixMojibake(input: String): String {
        return try {
            // Detect if mojibake exists (Cyrillic chars misread as Latin-1)
            if (hasMojibake(input)) {
                Log.d("CsvParser", "Mojibake detected, attempting to fix...")

                // Convert back from UTF-8 string to Windows-1251 bytes and re-decode
                val bytes = input.toByteArray(Charsets.ISO_8859_1)
                String(bytes, Charset.forName("Windows-1251"))
            } else {
                input
            }
        } catch (e: Exception) {
            Log.w("CsvParser", "Failed to fix mojibake, using original: ${e.message}")
            input
        }
    }

    /**
     * Detect mojibake patterns in the string
     * Signs of mojibake:
     * - Presence of rare Latin-1 characters that shouldn't appear in English/Cyrillic data
     * - Double-width characters that look corrupted
     */
    private fun hasMojibake(input: String): Boolean {
        // Check for common mojibake patterns
        // Windows-1251 Cyrillic misread as Latin-1 creates specific character sequences
        val mojibakePatterns = listOf(
            Regex("[À-ß][à-ÿ]{2,}"), // Multiple accented Latin chars (typical mojibake)
            Regex("[ÀÁÂÃÄÅàáâãäå]"), // Common Cyrillic-as-Latin patterns
            Regex("[èéêëìíîïòóôõöùúûü]{2,}"), // Multiple consecutive accented chars
        )

        return mojibakePatterns.any { it.containsMatchIn(input) }
    }

    /**
     * Alternative: Ensure CSV is read as UTF-8 when loading from file
     * Use this when reading CSV from file input:
     *
     * val csvContent = file.readText(Charsets.UTF_8)
     * // or
     * val csvContent = file.inputStream().bufferedReader(Charsets.UTF_8).readText()
     */
}