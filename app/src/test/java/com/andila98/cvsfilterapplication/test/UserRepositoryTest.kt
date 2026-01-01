package com.andila98.cvsfilterapplication.test

import com.andila98.csvfilterapplication.data.local.UserDao
import com.andila98.csvfilterapplication.data.local.UserEntity
import com.andila98.csvfilterapplication.data.model.User
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

class UserRepositoryTest {

    @Mock
    private lateinit var mockUserDao: UserDao

    private lateinit var userRepository: UserRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        userRepository = UserRepository(mockUserDao)
    }

    @Test
    fun `getAllUsers should return list of users from dao`() = runTest {
        // Arrange
        val userEntities = listOf(
            UserEntity(
                id = "1",
                firstName = "John",
                lastName = "Doe",
                lastSeen = "2024-01-15",
                sex = 1,
                followersCount = 100,
                countryId = 1,
                countryTitle = "USA",
                cityId = 1,
                cityTitle = "New York",
                bdate = "1990-01-01",
                byear = 1990
            ),
            UserEntity(
                id = "2",
                firstName = "Jane",
                lastName = "Smith",
                lastSeen = "2024-01-14",
                sex = 0,
                followersCount = 250,
                countryId = 1,
                countryTitle = "USA",
                cityId = 2,
                cityTitle = "Los Angeles",
                bdate = "1992-05-20",
                byear = 1992
            )
        )
        whenever(mockUserDao.getAllUsers()).thenReturn(flowOf(userEntities))

        // Act
        val result = mutableListOf<List<User>>()
        userRepository.getAllUsers().collect { result.add(it) }

        // Assert
        assertEquals(1, result.size)
        assertEquals(2, result[0].size)
        assertEquals("John", result[0][0].firstName)
        assertEquals("Jane", result[0][1].firstName)
        verify(mockUserDao).getAllUsers()
    }

    @Test
    fun `searchUsers should return filtered users`() = runTest {
        // Arrange
        val searchQuery = "John"
        val userEntities = listOf(
            UserEntity(
                id = "1",
                firstName = "John",
                lastName = "Doe",
                lastSeen = "2024-01-15",
                sex = 1,
                followersCount = 100,
                countryId = 1,
                countryTitle = "USA",
                cityId = 1,
                cityTitle = "New York",
                bdate = "1990-01-01",
                byear = 1990
            )
        )
        whenever(mockUserDao.searchUsers("%$searchQuery%")).thenReturn(flowOf(userEntities))

        // Act
        val result = mutableListOf<List<User>>()
        userRepository.searchUsers(searchQuery).collect { result.add(it) }

        // Assert
        assertEquals(1, result.size)
        assertEquals(1, result[0].size)
        assertEquals("John", result[0][0].firstName)
        verify(mockUserDao).searchUsers("%$searchQuery%")
    }

    @Test
    fun `insertUsers should convert and insert user entities`() = runTest {
        // Arrange
        val users = listOf(
            User(
                id = "1",
                firstName = "John",
                lastName = "Doe",
                lastSeen = "2024-01-15",
                sex = 1,
                followersCount = 100,
                countryId = 1,
                countryTitle = "USA",
                cityId = 1,
                cityTitle = "New York",
                bdate = "1990-01-01",
                byear = 1990
            )
        )

        // Act
        userRepository.insertUsers(users)

        // Assert
        verify(mockUserDao).insertUsers(
            listOf(
                UserEntity(
                    id = "1",
                    firstName = "John",
                    lastName = "Doe",
                    lastSeen = "2024-01-15",
                    sex = 1,
                    followersCount = 100,
                    countryId = 1,
                    countryTitle = "USA",
                    cityId = 1,
                    cityTitle = "New York",
                    bdate = "1990-01-01",
                    byear = 1990
                )
            )
        )
    }

    @Test
    fun `clearAll should call dao clearAll`() = runTest {
        // Act
        userRepository.clearAll()

        // Assert
        verify(mockUserDao).clearAll()
    }

    @Test
    fun `getUserCount should return count from dao`() = runTest {
        // Arrange
        whenever(mockUserDao.getUserCount()).thenReturn(flowOf(5))

        // Act
        val result = mutableListOf<Int>()
        userRepository.getUserCount().collect { result.add(it) }

        // Assert
        assertEquals(1, result.size)
        assertEquals(5, result[0])
        verify(mockUserDao).getUserCount()
    }
}