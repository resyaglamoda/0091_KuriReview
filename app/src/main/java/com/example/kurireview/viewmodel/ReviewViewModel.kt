package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.Review
import com.example.kurireview.data.repository.ReviewRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val reviews: List<Review> = emptyList(),
    val search: String = "",
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class ReviewViewModel(
    private val repository: ReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        refresh()
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(search = value) }
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(350)
            fetch()
        }
    }

    fun refresh() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            fetch()
        }
    }

    private suspend fun fetch() {
        _uiState.update {
            it.copy(loading = true, error = null)
        }

        when (
            val result = repository.getMyReviews(
                _uiState.value.search
            )
        ) {
            is ApiResult.Success -> {
                _uiState.update {
                    it.copy(
                        reviews = result.data,
                        loading = false,
                        error = null
                    )
                }
            }

            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = result.message
                    )
                }
            }
        }
    }

    fun updateReview(
        reviewId: String,
        rating: Int,
        reviewText: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.saving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(saving = true, message = null)
            }

            when (
                val result = repository.updateReview(
                    reviewId, rating, reviewText
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            message = "Review berhasil diperbarui"
                        )
                    }
                    onSuccess()
                    refresh()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteReview(
        reviewId: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.saving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(saving = true, message = null)
            }

            when (
                val result = repository.deleteReview(reviewId)
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            message = "Review berhasil dihapus"
                        )
                    }
                    onSuccess()
                    refresh()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: ReviewRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
                return ReviewViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}