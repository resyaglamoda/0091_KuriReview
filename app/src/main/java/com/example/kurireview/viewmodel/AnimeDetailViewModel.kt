package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.repository.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AnimeDetailUiState(
    val anime: Anime? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AnimeDetailViewModel(
    private val repository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AnimeDetailUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var detailJob: Job? = null
    private var currentAnimeId: String? = null

    fun loadAnime(animeId: String) {
        currentAnimeId = animeId
        detailJob?.cancel()

        _uiState.value = AnimeDetailUiState(
            isLoading = true
        )

        detailJob = viewModelScope.launch {
            when (
                val result = repository.getAnimeDetail(animeId)
            ) {
                is ApiResult.Success -> {
                    _uiState.value = AnimeDetailUiState(
                        anime = result.data
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = AnimeDetailUiState(
                        error = result.message
                    )
                }
            }
        }
    }

    fun retry() {
        currentAnimeId?.let(::loadAnime)
    }

    class Factory(
        private val repository: CatalogRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    AnimeDetailViewModel::class.java
                )
            ) {
                return AnimeDetailViewModel(repository) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}