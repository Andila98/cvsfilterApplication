package com.andila98.cvsfilterapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.andila98.cvsfilterapplication.ui.theme.CvsfilterApplicationTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.andila98.csvfilterapplication.ui.screens.UserListScreen
import com.andila98.csvfilterapplication.ui.theme.CSVFilterTheme
import com.andila98.csvfilterapplication.ui.viewmodel.UserListViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val viewModel: UserListViewModel by viewModel()

    private val csvFilePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            contentResolver.openInputStream(it)?.bufferedReader().use { reader ->
                val csvContent = reader?.readText() ?: ""
                viewModel.uploadCsv(csvContent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CSVFilterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UserListScreen(
                        viewModel = viewModel,
                        onPickCsvFile = { csvFilePicker.launch("text/csv") }
                    )
                }
            }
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
    CvsfilterApplicationTheme {
        Greeting("Android")
    }
}