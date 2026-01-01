package com.andila98.cvsfilterapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.andila98.csvfilterapplication.data.model.User
import com.andila98.csvfilterapplication.ui.viewmodel.FilterState
import com.andila98.csvfilterapplication.ui.viewmodel.UserListViewModel

@Composable
fun UserListScreen(
    viewModel: UserListViewModel,
    onPickCsvFile: () -> Unit = {}
) {
    val filterState by viewModel.filterState.collectAsState()
    val filteredUsers by viewModel.filteredUsers.collectAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("CSV Data Filter", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // CSV Upload Card
        CsvUploadCard(
            uploadState = uploadState,
            isLoading = isLoading,
            onPickFile = onPickCsvFile,
            onDismissMessage = { viewModel.clearUploadMessage() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filter Section
        FilterSection(
            filterState = filterState,
            onFilterChange = { viewModel.updateFilter(it) },
            onClearFilters = { viewModel.clearFilters() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Showing ${filteredUsers.size} users",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(filteredUsers) { user ->
                UserItemCard(user)
            }
        }
    }
}

@Composable
fun CsvUploadCard(
    uploadState: com.example.csvfilter.ui.viewmodel.UploadState,
    isLoading: Boolean,
    onPickFile: () -> Unit,
    onDismissMessage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Import CSV File",
                style = MaterialTheme.typography.titleMedium
            )

            Button(
                onClick = onPickFile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isLoading && !uploadState.isUploading
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = "Upload CSV",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (uploadState.isUploading) "Uploading..." else "Choose CSV File",
                    style = MaterialTheme.typography.labelLarge
                )
                if (uploadState.isUploading || isLoading) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            // Upload Status Message
            if (uploadState.uploadMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uploadState.uploadSuccess) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
                        } else {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            text = uploadState.uploadMessage,
                            color = if (uploadState.uploadSuccess) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissMessage) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Dismiss",
                                tint = if (uploadState.uploadSuccess) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserItemCard(user: User) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${user.firstName} ${user.lastName}", style = MaterialTheme.typography.bodyMedium)
                Text("ID: ${user.id}", style = MaterialTheme.typography.bodySmall)
                Text("${user.cityTitle}, ${user.countryTitle}", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text("Followers: ${user.followersCount}", style = MaterialTheme.typography.bodySmall)
                Text("Birth Year: ${user.byear}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun FilterSection(
    filterState: FilterState,
    onFilterChange: (FilterState) -> Unit,
    onClearFilters: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = filterState.searchQuery,
            onValueChange = { onFilterChange(filterState.copy(searchQuery = it)) },
            label = { Text("Search by name or ID") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (filterState.searchQuery.isNotEmpty()) {
                { IconButton(onClick = { onFilterChange(filterState.copy(searchQuery = "")) }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }}
            } else null
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = filterState.minFollowers?.toString() ?: "",
                onValueChange = {
                    onFilterChange(filterState.copy(minFollowers = it.toIntOrNull()))
                },
                label = { Text("Min Followers") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = filterState.maxFollowers?.toString() ?: "",
                onValueChange = {
                    onFilterChange(filterState.copy(maxFollowers = it.toIntOrNull()))
                },
                label = { Text("Max Followers") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = filterState.minYear?.toString() ?: "",
                onValueChange = {
                    onFilterChange(filterState.copy(minYear = it.toIntOrNull()))
                },
                label = { Text("Min Year") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = filterState.maxYear?.toString() ?: "",
                onValueChange = {
                    onFilterChange(filterState.copy(maxYear = it.toIntOrNull()))
                },
                label = { Text("Max Year") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = filterState.selectedCountry,
            onValueChange = { onFilterChange(filterState.copy(selectedCountry = it)) },
            label = { Text("Filter by country") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onClearFilters,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear All Filters")
        }
    }
}