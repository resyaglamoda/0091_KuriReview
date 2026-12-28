package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.WatchStatus
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.data.repository.WatchlistRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WatchlistUiState(
    val items: List<WatchlistItem> = emptyList(),
    val search: String = "",
    val selectedStatus: String? = null,
    val isLoading: Boolean = true,
    val busyItemId: String? = null,
    val error: String? = null,
    val message: String? = null
)

class WatchlistViewModel(
    private val repository: WatchlistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchlistUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        load(delayMs = 350L)
    }

    fun onStatusChange(value: String?) {
        if (value != null && value !in WatchStatus.all) return
        _uiState.update { it.copy(selectedStatus = value) }
        load()
    }

    fun refresh() {
        load()
    }

    private fun load(delayMs: Long = 0L) {
        loadJob?.cancel()

        val search = _uiState.value.search
        val status = _uiState.value.selectedStatus

        _uiState.update {
            it.copy(isLoading = true, error = null)
        }

        loadJob = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)

            when (val result = repository.getWatchlist(search, status)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            items = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun changeStatus(itemId: String, newStatus: String) {
        if (_uiState.value.busyItemId != null) return
        if (newStatus !in WatchStatus.all) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(busyItemId = itemId, message = null)
            }

            when (val result = repository.updateStatus(itemId, newStatus)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busyItemId = null,
                            message = "Status berhasil diperbarui"
                        )
                    }
                    refresh()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            busyItemId = null,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteItem(itemId: String) {
        if (_uiState.value.busyItemId != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(busyItemId = itemId, message = null)
            }

            when (val result = repository.removeAnime(itemId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            busyItemId = null,
                            message = "Anime dihapus dari Watchlist"
                        )
                    }
                    refresh()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            busyItemId = null,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    class Factory(
        private val repository: WatchlistRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(WatchlistViewModel::class.java)) {
                return WatchlistViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}