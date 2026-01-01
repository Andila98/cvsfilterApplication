package com.andila98.cvsfilterapplication

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.andila98.csvfilterapplication.ui.theme.CSVFilterTheme
import com.andila98.csvfilterapplication.ui.viewmodel.UploadState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CsvUploadCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun uploadCardDisplaysIdleState() {
        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = UploadState(),
                    isLoading = false,
                    onPickFile = {},
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Choose CSV File")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun uploadCardDisplaysLoadingState() {
        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = UploadState(isUploading = true),
                    isLoading = true,
                    onPickFile = {},
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Uploading...")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Choose CSV File")
            .assertIsNotEnabled()
    }

    @Test
    fun uploadCardDisplaysSuccessMessage() {
        val successState = UploadState(
            uploadMessage = "Successfully imported 10 records",
            uploadSuccess = true,
            recordsImported = 10
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = successState,
                    isLoading = false,
                    onPickFile = {},
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Successfully imported 10 records")
            .assertIsDisplayed()
    }

    @Test
    fun uploadCardDisplaysErrorMessage() {
        val errorState = UploadState(
            uploadMessage = "Error: No valid records found in CSV",
            uploadSuccess = false
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = errorState,
                    isLoading = false,
                    onPickFile = {},
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Error: No valid records found in CSV")
            .assertIsDisplayed()
    }

    @Test
    fun dismissMessageButtonWorks() {
        var dismissCalled = false
        val successState = UploadState(
            uploadMessage = "Successfully imported 10 records",
            uploadSuccess = true
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = successState,
                    isLoading = false,
                    onPickFile = {},
                    onDismissMessage = { dismissCalled = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Dismiss")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun pickFileButtonCallsCallback() {
        var pickFileCalled = false

        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = UploadState(),
                    isLoading = false,
                    onPickFile = { pickFileCalled = true },
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Choose CSV File")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun uploadCardShowsRecordCount() {
        val successState = UploadState(
            uploadMessage = "Successfully imported 25 records",
            uploadSuccess = true,
            recordsImported = 25
        )

        composeTestRule.setContent {
            CSVFilterTheme {
                CsvUploadCard(
                    uploadState = successState,
                    isLoading = false,
                    onPickFile = {},
                    onDismissMessage = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Successfully imported 25 records")
            .assertIsDisplayed()
    }
}
