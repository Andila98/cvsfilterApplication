package com.andila98.cvsfilterapplication.data.model

data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val lastSeen: String,
    val sex: Int, // 0 = Female, 1 = Male
    val followersCount: Int,
    val countryId: Int,
    val countryTitle: String,
    val cityId: Int,
    val cityTitle: String,
    val bdate: String,
    val byear: Int,
    val contacts: String = "",
    val connections: String = "",
    val canWritePrivateMessage: Int = 0,
    val canPost: Int = 0,
    val mobilePhone: String = "",
    val homePhone: String = "",
    val canAccessClosed: Int = 0,
    val isClosed: Int = 0,
    val relation: String = "",
    val interests: String = ""
)