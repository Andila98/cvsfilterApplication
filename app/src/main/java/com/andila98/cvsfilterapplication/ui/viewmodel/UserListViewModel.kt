package com.andila98.cvsfilterapplication.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andila98.cvsfilterapplication.data.model.User
import com.andila98.cvsfilterapplication.data.repository.IUserRepository
import com.andila98.cvsfilterapplication.utils.CsvParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FilterState(
    val searchQuery: String = "",
    val selectedSex: Int? = null,
    val selectedCountry: String = "",
    val minFollowers: Int? = null,
    val maxFollowers: Int? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null
)

data class UploadState(
    val isUploading: Boolean = false,
    val uploadMessage: String = "",
    val uploadSuccess: Boolean = false,
    val recordsImported: Int = 0
)

class UserListViewModel(
    private val repository: IUserRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _uploadState = MutableStateFlow(UploadState())
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val filteredUsers: Flow<List<User>> = combine(
        _allUsers,
        _filterState
    ) { users, filter ->
        users.filter { user ->
            val matchesSearch = filter.searchQuery.isEmpty() ||
                    user.firstName.contains(filter.searchQuery, ignoreCase = true) ||
                    user.lastName.contains(filter.searchQuery, ignoreCase = true) ||
                    user.id.contains(filter.searchQuery)

            val matchesSex = filter.selectedSex == null || user.sex == filter.selectedSex
            val matchesCountry = filter.selectedCountry.isEmpty() ||
                    user.countryTitle.contains(filter.selectedCountry, ignoreCase = true)

            val matchesFollowers = (filter.minFollowers == null || user.followersCount >= filter.minFollowers) &&
                    (filter.maxFollowers == null || user.followersCount <= filter.maxFollowers)

            val matchesYear = (filter.minYear == null || user.byear >= filter.minYear) &&
                    (filter.maxYear == null || user.byear <= filter.maxYear)

            matchesSearch && matchesSex && matchesCountry && matchesFollowers && matchesYear
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            repository.getAllUsers().collect { users ->
                _allUsers.value = users
            }
        }
    }

    fun uploadCsv(csvContent: String) {
        viewModelScope.launch {
            _uploadState.value = UploadState(isUploading = true)
            try {
                Log.d("CSV", "CSV length = ${csvContent.length}")
                Log.d("CSV", csvContent.take(500))

                val users = CsvParser.parse(csvContent)
                if (users.isEmpty()) {
                    _uploadState.value = UploadState(
                        isUploading = false,
                        uploadMessage = "No valid records found in CSV",
                        uploadSuccess = false
                    )
                    return@launch
                }
                repository.clearAll()
                repository.insertUsers(users)
                _uploadState.value = UploadState(
                    isUploading = false,
                    uploadMessage = "Successfully imported ${users.size} records",
                    uploadSuccess = true,
                    recordsImported = users.size
                )
            } catch (e: Exception) {
                _uploadState.value = UploadState(
                    isUploading = false,
                    uploadMessage = "Error: ${e.message}",
                    uploadSuccess = false
                )
            }
        }
    }

    fun updateFilter(filter: FilterState) {
        _filterState.value = filter
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    fun clearUploadMessage() {
        _uploadState.value = _uploadState.value.copy(uploadMessage = "")
    }
}