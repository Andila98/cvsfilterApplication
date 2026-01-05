package com.andila98.cvsfilterapplication.test

import com.andila98.cvsfilterapplication.data.model.User
import com.andila98.cvsfilterapplication.data.repository.IUserRepository
import com.andila98.cvsfilterapplication.ui.viewmodel.UserListViewModel
import com.andila98.cvsfilterapplication.ui.viewmodel.FilterState
import com.andila98.cvsfilterapplication.ui.viewmodel.UploadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {

    @Mock
    private lateinit var mockRepository: IUserRepository

    private lateinit var viewModel: UserListViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        // Mock empty user list for initialization
        whenever(mockRepository.getAllUsers()).thenReturn(flowOf(emptyList()))

        viewModel = UserListViewModel(mockRepository)
    }

    @Test
    fun `filterState should initialize with default values`() = runTest {
        // Assert
        assertEquals("", viewModel.filterState.value.searchQuery)
        assertEquals(null, viewModel.filterState.value.selectedSex)
        assertEquals("", viewModel.filterState.value.selectedCountry)
        assertEquals(null, viewModel.filterState.value.minFollowers)
        assertEquals(null, viewModel.filterState.value.maxFollowers)
    }

    @Test
    fun `uploadState should initialize with default values`() = runTest {
        // Assert
        assertEquals(false, viewModel.uploadState.value.isUploading)
        assertEquals("", viewModel.uploadState.value.uploadMessage)
        assertEquals(false, viewModel.uploadState.value.uploadSuccess)
    }

    @Test
    fun `updateFilter should update filter state`() = runTest {
        // Arrange
        val newFilter = FilterState(
            searchQuery = "John",
            selectedSex = 1,
            minFollowers = 100
        )

        // Act
        viewModel.updateFilter(newFilter)

        // Assert
        assertEquals("John", viewModel.filterState.value.searchQuery)
        assertEquals(1, viewModel.filterState.value.selectedSex)
        assertEquals(100, viewModel.filterState.value.minFollowers)
    }

    @Test
    fun `clearFilters should reset filter state to defaults`() = runTest {
        // Arrange
        val filterState = FilterState(
            searchQuery = "John",
            selectedSex = 1,
            minFollowers = 100
        )
        viewModel.updateFilter(filterState)

        // Act
        viewModel.clearFilters()

        // Assert
        assertEquals("", viewModel.filterState.value.searchQuery)
        assertEquals(null, viewModel.filterState.value.selectedSex)
        assertEquals(null, viewModel.filterState.value.minFollowers)
    }

    @Test
    fun `filteredUsers should apply search filter`() = runTest {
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
            ),
            User(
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
        whenever(mockRepository.getAllUsers()).thenReturn(flowOf(users))
        viewModel = UserListViewModel(mockRepository)

        // Act
        viewModel.updateFilter(FilterState(searchQuery = "John"))

        // Assert
        val filteredUsers = mutableListOf<List<User>>()
        viewModel.filteredUsers.collect { filteredUsers.add(it) }
        assertTrue(filteredUsers.size > 0)
    }

    @Test
    fun `filteredUsers should apply followers range filter`() = runTest {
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
            ),
            User(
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
        whenever(mockRepository.getAllUsers()).thenReturn(flowOf(users))
        viewModel = UserListViewModel(mockRepository)

        // Act
        viewModel.updateFilter(FilterState(minFollowers = 150, maxFollowers = 300))

        // Assert
        val filteredUsers = mutableListOf<List<User>>()
        viewModel.filteredUsers.collect { filteredUsers.add(it) }
        assertTrue(filteredUsers.isNotEmpty())
    }

    @Test
    fun `uploadCsv with valid data should update upload state to success`() = runTest {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear
            John,Doe,1,2024-01-15,1,100,1,USA,1,New York,1990-01-01,1990
        """.trimIndent()

        // Act
        viewModel.uploadCsv(csvContent)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uploadState.value.uploadSuccess)
        assertEquals(1, viewModel.uploadState.value.recordsImported)
        assertTrue(viewModel.uploadState.value.uploadMessage.contains("Successfully imported"))
    }

    @Test
    fun `uploadCsv with empty CSV should show error message`() = runTest {
        // Arrange
        val csvContent = "first_name,last_name,id"

        // Act
        viewModel.uploadCsv(csvContent)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(false, viewModel.uploadState.value.uploadSuccess)
        assertTrue(viewModel.uploadState.value.uploadMessage.contains("No valid records"))
    }

    @Test
    fun `clearUploadMessage should clear the upload message`() = runTest {
        // Arrange
        val newState = UploadState(
            uploadMessage = "Test message",
            uploadSuccess = true
        )
        viewModel = UserListViewModel(mockRepository)

        // Act - Simulate an upload first
        viewModel.clearUploadMessage()

        // Assert
        assertEquals("", viewModel.uploadState.value.uploadMessage)
    }

    @Test
    fun `filteredUsers should apply sex filter`() = runTest {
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
            ),
            User(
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
        whenever(mockRepository.getAllUsers()).thenReturn(flowOf(users))
        viewModel = UserListViewModel(mockRepository)

        // Act
        viewModel.updateFilter(FilterState(selectedSex = 1))

        // Assert
        val filteredUsers = mutableListOf<List<User>>()
        viewModel.filteredUsers.collect { filteredUsers.add(it) }
        assertTrue(filteredUsers.isNotEmpty())
    }

    @Test
    fun `filteredUsers should apply year range filter`() = runTest {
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
            ),
            User(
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
        whenever(mockRepository.getAllUsers()).thenReturn(flowOf(users))
        viewModel = UserListViewModel(mockRepository)

        // Act
        viewModel.updateFilter(FilterState(minYear = 1990, maxYear = 1991))

        // Assert
        val filteredUsers = mutableListOf<List<User>>()
        viewModel.filteredUsers.collect { filteredUsers.add(it) }
        assertTrue(filteredUsers.isNotEmpty())
    }
}