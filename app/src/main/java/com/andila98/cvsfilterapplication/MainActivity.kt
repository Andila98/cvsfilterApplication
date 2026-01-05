package com.andila98.cvsfilterapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.andila98.cvsfilterapplication.ui.theme.CSVFilterTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.andila98.cvsfilterapplication.ui.screens.UserListScreen
import com.andila98.cvsfilterapplication.ui.viewmodel.UserListViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.activity.result.contract.ActivityResultContracts
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets


class MainActivity : ComponentActivity() {

    private val viewModel: UserListViewModel by viewModel()

    // Activity result contract for CSV file picking - WITH UTF-8 ENCODING
    private val csvFilePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            try {
                // ============ CRITICAL: Read as UTF-8 to preserve Cyrillic ============
                val csvContent = contentResolver.openInputStream(it)?.bufferedReader(
                    StandardCharsets.UTF_8).use { reader ->
                    reader?.readText() ?: ""
                }

                if (csvContent.isNotEmpty()) {
                    Log.d("MainActivity", "CSV loaded, size: ${csvContent.length}")
                    viewModel.uploadCsv(csvContent)
                } else {
                    Log.w("MainActivity", "CSV file is empty")
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error reading CSV file", e)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "onCreate called")

        setContent {
            CSVFilterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UserListScreen(
                        viewModel = viewModel,
                        onPickCsvFile = { launchCsvFilePicker() }
                    )
                }
            }
        }
    }

    private fun launchCsvFilePicker() {
        try {
            csvFilePicker.launch(arrayOf("*/*"))
        } catch (e: Exception) {
            Log.e("MainActivity", "Error launching file picker", e)
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CSVFilterTheme {
        Greeting("Android")
    }
}