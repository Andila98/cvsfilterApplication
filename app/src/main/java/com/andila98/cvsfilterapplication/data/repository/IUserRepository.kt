package com.andila98.cvsfilterapplication.data.repository

import com.andila98.csvfilterapplication.data.model.User
import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    fun getAllUsers(): Flow<List<User>>
    fun searchUsers(query: String): Flow<List<User>>
    suspend fun insertUsers(users: List<User>)
    suspend fun clearAll()
    fun getUserCount(): Flow<Int>
}