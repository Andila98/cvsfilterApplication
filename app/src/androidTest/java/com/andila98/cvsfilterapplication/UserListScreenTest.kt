package com.andila98.cvsfilterapplication

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andila98.csvfilterapplication.data.model.User
import com.andila98.csvfilterapplication.ui.theme.CSVFilterTheme
import com.andila98.csvfilterapplication.ui.viewmodel.FilterState
import com.andila98.csvfilterapplication.ui.viewmodel.UploadState
import com.andila98.csvfilterapplication.ui.viewmodel.UserListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class UserListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Mock
    private lateinit var mockViewModel: UserListViewModel

    private val sampleUsers = listOf(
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

    private fun setupCompose() {
        MockitoAnnotations.openMocks(this)
        whenever(mockViewModel.filterState).thenReturn(
            MutableStateFlow(FilterState())
        )
        whenever(mockViewModel.filteredUsers).thenReturn(flowOf(sampleUsers))
        whenever(mockViewModel.isLoading).thenReturn(MutableStateFlow(false))
        whenever(mockViewModel.uploadState).thenReturn(
            MutableStateFlow(UploadState())
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                UserListScreen(viewModel = mockViewModel, onPickCsvFile = {})
            }
        }
    }

    @Test
    fun titleIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithText("CSV Data Filter")
            .assertIsDisplayed()
    }

    @Test
    fun userListIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithText("John Doe")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Jane Smith")
            .assertIsDisplayed()
    }

    @Test
    fun userCountIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithText("Showing 2 users")
            .assertIsDisplayed()
    }

    @Test
    fun searchFieldIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithContentDescription("Search by name or ID")
            .assertIsDisplayed()
    }

    @Test
    fun uploadButtonIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithText("Choose CSV File")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun userDetailsAreCorrect() {
        setupCompose()

        // Check first user details
        composeTestRule.onNodeWithText("John Doe")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("ID: 1")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("New York, USA")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Followers: 100")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Birth Year: 1990")
            .assertIsDisplayed()
    }

    @Test
    fun filterSectionContainsAllFilterFields() {
        setupCompose()

        composeTestRule.onNodeWithText("Min Followers")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Max Followers")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Min Year")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Max Year")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Filter by country")
            .assertIsDisplayed()
    }

    @Test
    fun clearFiltersButtonIsDisplayed() {
        setupCompose()

        composeTestRule.onNodeWithText("Clear All Filters")
            .assertIsDisplayed()
            .assertIsEnabled()
    }
}