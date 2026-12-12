package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLockRepository
import com.example.data.model.AppInfo
import com.example.ui.components.Pin3DStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppSelectionUiState(
  val isLoading: Boolean = true,
  val allApps: List<AppInfo> = emptyList(),
  val filteredApps: List<AppInfo> = emptyList(),
  val selectedPackages: Set<String> = emptySet(),
  val searchQuery: String = "",
  val errorMessage: String? = null,
  val showClearConfirmation: Boolean = false,
  val isSaveSuccess: Boolean = false
) {
  val selectedCount: Int get() = selectedPackages.size
  val totalVisibleCount: Int get() = filteredApps.size
  val areAllVisibleSelected: Boolean
    get() = filteredApps.isNotEmpty() && filteredApps.all { selectedPackages.contains(it.packageName) }
}

class AppSelectionViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = AppLockRepository.getInstance(application)

  private val _uiState = MutableStateFlow(
    AppSelectionUiState(selectedPackages = repository.selectedPackages.value)
  )
  val uiState: StateFlow<AppSelectionUiState> = _uiState.asStateFlow()

  val globalPin3DStyle: StateFlow<Pin3DStyle> = repository.globalPin3DStyle
  val perAppPin3DStyles: StateFlow<Map<String, Pin3DStyle>> = repository.perAppPin3DStyles

  init {
    loadApps()
  }

  fun loadApps() {
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoading = true,
          errorMessage = null,
          selectedPackages = repository.selectedPackages.value
        )
      }
      try {
        val apps = repository.discoverInstalledApps()
        val storedSelections = repository.selectedPackages.value

        _uiState.update { state ->
          state.copy(
            isLoading = false,
            allApps = apps,
            filteredApps = filterAppsList(apps, state.searchQuery),
            selectedPackages = storedSelections
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.localizedMessage ?: "Failed to discover installed applications"
          )
        }
      }
    }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { state ->
      state.copy(
        searchQuery = query,
        filteredApps = filterAppsList(state.allApps, query)
      )
    }
  }

  fun toggleAppSelection(packageName: String) {
    val updated = _uiState.value.selectedPackages.toMutableSet()
    if (updated.contains(packageName)) {
      updated.remove(packageName)
    } else {
      updated.add(packageName)
    }
    // Auto-persist immediately so selecting an app locks/registers it right away
    // even if the user navigates back or switches tabs without tapping bottom Save!
    repository.saveSelectedPackages(updated)
    _uiState.update { state ->
      state.copy(selectedPackages = updated)
    }
  }

  fun selectAllVisible() {
    val state = _uiState.value
    val updated = state.selectedPackages.toMutableSet()
    val visiblePackages = state.filteredApps.map { it.packageName }
    if (state.areAllVisibleSelected) {
      updated.removeAll(visiblePackages.toSet())
    } else {
      updated.addAll(visiblePackages)
    }
    repository.saveSelectedPackages(updated)
    _uiState.update { it.copy(selectedPackages = updated) }
  }

  fun requestClearSelection() {
    if (_uiState.value.selectedPackages.isNotEmpty()) {
      _uiState.update { it.copy(showClearConfirmation = true) }
    }
  }

  fun dismissClearDialog() {
    _uiState.update { it.copy(showClearConfirmation = false) }
  }

  fun confirmClearSelection() {
    repository.saveSelectedPackages(emptySet())
    _uiState.update {
      it.copy(
        selectedPackages = emptySet(),
        showClearConfirmation = false
      )
    }
  }

  fun setAppPin3DStyle(packageName: String, style: Pin3DStyle?) {
    repository.setAppPin3DStyle(packageName, style)
  }

  fun saveSelections(onSaved: () -> Unit) {
    val selections = _uiState.value.selectedPackages
    repository.saveSelectedPackages(selections)
    _uiState.update { it.copy(isSaveSuccess = true) }
    onSaved()
  }

  companion object {
    fun filterAppsList(apps: List<AppInfo>, query: String): List<AppInfo> {
      if (query.isBlank()) return apps
      val trimmed = query.trim().lowercase()
      return apps.filter {
        it.name.lowercase().contains(trimmed) || it.packageName.lowercase().contains(trimmed)
      }
    }
  }
}
