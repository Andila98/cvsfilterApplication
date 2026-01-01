package com.andila98.cvsfilterapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("SELECT * FROM users ORDER BY firstName ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE firstName LIKE :query OR lastName LIKE :query OR id LIKE :query")
    fun searchUsers(query: String): Flow<List<UserEntity>>

    @Query("DELETE FROM users")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM users")
    fun getUserCount(): Flow<Int>
}
