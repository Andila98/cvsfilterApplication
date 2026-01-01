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
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class UserListScreenInteractionTest {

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

    private fun setupCompose(
        onPickCsvFile: () -> Unit = {},
        filterState: FilterState = FilterState(),
        uploadState: UploadState = UploadState()
    ) {
        MockitoAnnotations.openMocks(this)
        whenever(mockViewModel.filterState).thenReturn(
            MutableStateFlow(filterState)
        )
        whenever(mockViewModel.filteredUsers).thenReturn(flowOf(sampleUsers))
        whenever(mockViewModel.isLoading).thenReturn(MutableStateFlow(false))
        whenever(mockViewModel.uploadState).thenReturn(
            MutableStateFlow(uploadState)
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                UserListScreen(
                    viewModel = mockViewModel,
                    onPickCsvFile = onPickCsvFile
                )
            }
        }
    }

    @Test
    fun typeInSearchField() {
        var searchQuery = ""
        setupCompose()

        // Find search field and type text
        composeTestRule.onNodeWithContentDescription("Search by name or ID")
            .performTextInput("John")

        // Wait for composition
        composeTestRule.waitForIdle()

        // Verify text was entered
        composeTestRule.onNodeWithContentDescription("Search by name or ID")
            .assert(hasText("John"))
    }

    @Test
    fun clearSearchFieldWithClearButton() {
        val filterState = FilterState(searchQuery = "John")
        setupCompose(filterState = filterState)

        // Click clear button
        composeTestRule.onNodeWithContentDescription("Clear")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun typeMinFollowersValue() {
        setupCompose()

        composeTestRule.onNodeWithText("Min Followers")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Min Followers")
            .assert(hasText("100"))
    }

    @Test
    fun typeMaxFollowersValue() {
        setupCompose()

        composeTestRule.onNodeWithText("Max Followers")
            .performTextInput("500")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Max Followers")
            .assert(hasText("500"))
    }

    @Test
    fun typeCountryFilter() {
        setupCompose()

        composeTestRule.onNodeWithText("Filter by country")
            .performTextInput("USA")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Filter by country")
            .assert(hasText("USA"))
    }

    @Test
    fun clickClearFiltersButton() {
        val onClearFilters: () -> Unit = {}
        setupCompose()

        composeTestRule.onNodeWithText("Clear All Filters")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun clickUploadButton() {
        var filePickerCalled = false
        val onPickCsvFile = { filePickerCalled = true }

        setupCompose(onPickCsvFile = onPickCsvFile)

        composeTestRule.onNodeWithText("Choose CSV File")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun scrollThroughUserList() {
        setupCompose()

        // Scroll down to see more users
        composeTestRule.onNodeWithText("John Doe")
            .performScrollTo()

        composeTestRule.onNodeWithText("Jane Smith")
            .performScrollTo()

        composeTestRule.waitForIdle()
    }

    @Test
    fun multipleFilterInteractions() {
        setupCompose()

        // Apply multiple filters
        composeTestRule.onNodeWithContentDescription("Search by name or ID")
            .performTextInput("John")

        composeTestRule.onNodeWithText("Min Followers")
            .performTextInput("50")

        composeTestRule.onNodeWithText("Max Followers")
            .performTextInput("200")

        composeTestRule.waitForIdle()

        // Verify all values are entered
        composeTestRule.onNodeWithContentDescription("Search by name or ID")
            .assert(hasText("John"))

        composeTestRule.onNodeWithText("Min Followers")
            .assert(hasText("50"))

        composeTestRule.onNodeWithText("Max Followers")
            .assert(hasText("200"))
    }

    @Test
    fun clearSearchWithClearIcon() {
        val filterState = FilterState(searchQuery = "test")
        setupCompose(filterState = filterState)

        // Search field should have clear icon when not empty
        composeTestRule.onNodeWithContentDescription("Clear")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
    }
}
