package com.andila98.cvsfilterapplication.utils

import com.andila98.csvfilterapplication.data.model.User
import java.text.SimpleDateFormat
import java.util.*

// ==================== User Extensions ====================

/**
 * Gets user initials from first and last name
 * Example: User with firstName="John", lastName="Doe" -> "JD"
 */
fun String.getInitials(): String {
    return this
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .take(2)
}

/**
 * Gets the full name of the user
 */
fun User.getFullName(): String = "${this.firstName} ${this.lastName}".trim()

/**
 * Gets sex label from sex code
 * 0 = Female, 1 = Male
 */
fun User.getSexLabel(): String = when (this.sex) {
    0 -> "Female"
    1 -> "Male"
    else -> "Not specified"
}

/**
 * Formats birth date from YYYY-MM-DD format or returns formatted string
 */
fun String.formatBirthDate(): String {
    return if (this.isEmpty()) {
        "Not provided"
    } else {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val date = inputFormat.parse(this)
            if (date != null) outputFormat.format(date) else this
        } catch (e: Exception) {
            this
        }
    }
}

/**
 * Formats last seen timestamp to readable format
 */
fun String.formatLastSeen(): String {
    return if (this.isEmpty()) "Not available" else this
}

/**
 * Gets age from birth year
 */
fun User.getAge(): Int? {
    return if (this.byear > 0) {
        Calendar.getInstance().get(Calendar.YEAR) - this.byear
    } else {
        null
    }
}

/**
 * Checks if user has followers
 */
fun User.hasFollowers(): Boolean = this.followersCount > 0

/**
 * Gets location string as "City, Country"
 */
fun User.getLocationString(): String {
    val city = this.cityTitle.takeIf { it.isNotEmpty() } ?: "Unknown"
    val country = this.countryTitle.takeIf { it.isNotEmpty() } ?: "Unknown"
    return "$city, $country"
}

/**
 * Checks if user has contact information
 */
fun User.hasContactInfo(): Boolean = this.contacts.isNotEmpty()

/**
 * Checks if user has connections
 */
fun User.hasConnections(): Boolean = this.connections.isNotEmpty()

/**
 * Checks if user can receive private messages
 */
fun User.canReceiveMessages(): Boolean = this.canWritePrivateMessage == 1

/**
 * Checks if user can be posted on
 */
fun User.canBePostedOn(): Boolean = this.canPost == 1

/**
 * Gets a summary string of user permissions
 */
fun User.getPermissionsSummary(): String {
    val canMessage = if (this.canWritePrivateMessage == 1) "Messages" else null
    val canPostOn = if (this.canPost == 1) "Posts" else null
    val perms = listOfNotNull(canMessage, canPostOn)
    return if (perms.isEmpty()) "No permissions" else perms.joinToString(", ")
}

// ==================== String Extensions ====================

/**
 * Capitalizes the first character of the string
 */
fun String.capitalize(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

/**
 * Checks if string is a valid email format
 */
fun String.isValidEmail(): Boolean {
    return this.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

/**
 * Checks if string is a valid phone number (basic validation)
 */
fun String.isValidPhone(): Boolean {
    val cleanPhone = this.replace(Regex("[^0-9]"), "")
    return cleanPhone.length in 10..15
}

/**
 * Converts string to title case
 */
fun String.toTitleCase(): String {
    return this.split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

/**
 * Truncates string to specified length and adds ellipsis
 */
fun String.truncate(maxLength: Int): String {
    return if (this.length > maxLength) {
        this.take(maxLength - 3) + "..."
    } else {
        this
    }
}

/**
 * Removes leading and trailing whitespace and collapses internal spaces
 */
fun String.normalizeWhitespace(): String {
    return this.trim().replace(Regex("\\s+"), " ")
}

/**
 * Checks if string contains only numbers
 */
fun String.isNumeric(): Boolean {
    return this.isNotEmpty() && this.all { it.isDigit() }
}

/**
 * Checks if string is empty or contains only whitespace
 */
fun String.isBlankOrEmpty(): Boolean {
    return this.isBlank() || this.isEmpty()
}

// ==================== List/Collection Extensions ====================

/**
 * Safely gets element at index or returns null
 */
fun <T> List<T>.getOrDefault(index: Int, default: T): T {
    return getOrNull(index) ?: default
}

/**
 * Chunks list into smaller lists of specified size
 */
fun <T> List<T>.chunk(size: Int): List<List<T>> {
    return this.chunked(size)
}

/**
 * Filters list by predicate and returns count
 */
fun <T> List<T>.countMatching(predicate: (T) -> Boolean): Int {
    return this.count(predicate)
}

/**
 * Finds first matching element or returns null
 */
fun <T> List<T>.findFirst(predicate: (T) -> Boolean): T? {
    return this.firstOrNull(predicate)
}

/**
 * Groups list by a key selector
 */
fun <T, K> List<T>.groupByKey(keySelector: (T) -> K): Map<K, List<T>> {
    return this.groupBy(keySelector)
}

// ==================== Number Extensions ====================

/**
 * Formats number as currency with dollar sign
 */
fun Float.formatCurrency(): String {
    return String.format("$%,.2f", this)
}

/**
 * Checks if number is positive
 */
fun Number.isPositive(): Boolean {
    return this.toDouble() > 0
}

/**
 * Checks if number is negative
 */
fun Number.isNegative(): Boolean {
    return this.toDouble() < 0
}

/**
 * Checks if number is zero
 */
fun Number.isZero(): Boolean {
    return this.toDouble() == 0.0
}

/**
 * Formats large numbers with abbreviations (K, M, B)
 */
fun Int.formatCompact(): String {
    return when {
        this >= 1_000_000 -> String.format("%.1fM", this / 1_000_000.0)
        this >= 1_000 -> String.format("%.1fK", this / 1_000.0)
        else -> this.toString()
    }
}

// ==================== Boolean Extensions ====================

/**
 * Returns value if condition is true, otherwise returns alternative
 */
fun <T> Boolean.ifTrue(value: T, alternative: T): T {
    return if (this) value else alternative
}

/**
 * Returns value if condition is false, otherwise returns alternative
 */
fun <T> Boolean.ifFalse(value: T, alternative: T): T {
    return if (!this) value else alternative
}

/**
 * Converts boolean to readable string
 */
fun Boolean.toReadableString(): String {
    return if (this) "Yes" else "No"
}