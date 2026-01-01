package com.andila98.cvsfilterapplication.utils

import com.andila98.cvsfilterapplication.data.model.User

object CsvParser {
    fun parse(csvContent: String): List<User> {
        val lines = csvContent.trim().split("\n")
        if (lines.isEmpty()) return emptyList()

        val headers = lines[0].split(",").map { it.trim() }
        val headerMap = headers.withIndex().associateBy({ it.value }) { it.index }

        return lines.drop(1)
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                try {
                    val values = line.split(",").map { it.trim() }
                    User(
                        id = values[headerMap["id"] ?: 2] ?: "",
                        firstName = values[headerMap["first_name"] ?: 0] ?: "",
                        lastName = values[headerMap["last_name"] ?: 1] ?: "",
                        lastSeen = values[headerMap["last_seen"] ?: 3] ?: "",
                        sex = values[headerMap["sex"] ?: 4]?.toIntOrNull() ?: 0,
                        followersCount = values[headerMap["followers_count"] ?: 5]?.toIntOrNull() ?: 0,
                        countryId = values[headerMap["country_id"] ?: 6]?.toIntOrNull() ?: 0,
                        countryTitle = values[headerMap["country_title"] ?: 7] ?: "",
                        cityId = values[headerMap["city_id"] ?: 8]?.toIntOrNull() ?: 0,
                        cityTitle = values[headerMap["city_title"] ?: 9] ?: "",
                        bdate = values[headerMap["bdate"] ?: 10] ?: "",
                        byear = values[headerMap["byear"] ?: 11]?.toIntOrNull() ?: 0,
                        contacts = values.getOrNull(headerMap["contacts"] ?: 12) ?: "",
                        connections = values.getOrNull(headerMap["connections"] ?: 13) ?: "",
                        canWritePrivateMessage = values.getOrNull(headerMap["can_write_private_message"] ?: 14)?.toIntOrNull() ?: 0,
                        canPost = values.getOrNull(headerMap["can_post"] ?: 15)?.toIntOrNull() ?: 0
                    )
                } catch (e: Exception) {
                    null
                }
            }
    }
}