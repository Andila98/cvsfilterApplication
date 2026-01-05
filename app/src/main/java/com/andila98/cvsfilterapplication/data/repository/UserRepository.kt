package com.andila98.cvsfilterapplication.data.repository

import com.andila98.cvsfilterapplication.data.local.UserDao
import com.andila98.cvsfilterapplication.data.local.UserEntity
import com.andila98.cvsfilterapplication.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(
    private val userDao: UserDao
) : IUserRepository {

    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { entities ->
            entities.map { it.toUser() }
        }
    }

    override fun searchUsers(query: String): Flow<List<User>> {
        return userDao.searchUsers("%$query%").map { entities ->
            entities.map { it.toUser() }
        }
    }

    override suspend fun insertUsers(users: List<User>) {
        val entities = users.map { it.toEntity() }
        userDao.insertUsers(entities)
    }

    override suspend fun clearAll() {
        userDao.clearAll()
    }

    override fun getUserCount(): Flow<Int> = userDao.getUserCount()

    private fun UserEntity.toUser() = User(
        id = id,
        firstName = firstName,
        lastName = lastName,
        lastSeen = lastSeen,
        sex = sex,
        followersCount = followersCount,
        countryId = countryId,
        countryTitle = countryTitle,
        cityId = cityId,
        cityTitle = cityTitle,
        bdate = bdate,
        byear = byear,
        contacts = contacts,
        connections = connections,
        canWritePrivateMessage = canWritePrivateMessage,
        canPost = canPost,
        mobilePhone = mobilePhone,
        homePhone = homePhone,
        canAccessClosed = canAccessClosed,
        isClosed = isClosed,
        relation = relation,
        interests = interests
    )


    private fun User.toEntity() = UserEntity(
        id = id,
        firstName = firstName,
        lastName = lastName,
        lastSeen = lastSeen,
        sex = sex,
        followersCount = followersCount,
        countryId = countryId,
        countryTitle = countryTitle,
        cityId = cityId,
        cityTitle = cityTitle,
        bdate = bdate,
        byear = byear,
        contacts = contacts,
        connections = connections,
        canWritePrivateMessage = canWritePrivateMessage,
        canPost = canPost,
        mobilePhone = mobilePhone,
        homePhone = homePhone,
        canAccessClosed = canAccessClosed,
        isClosed = isClosed,
        relation = relation,
        interests = interests
    )


}