package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.AdminAnimeRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.Genre
import com.example.kurireview.data.model.Studio
import com.example.kurireview.data.repository.AdminAnimeOptionsRepository
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.repository.AdminAnimeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminAnimeUiState(
    val animeList: List<Anime> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val studios: List<Studio> = emptyList(),
    val optionsLoading: Boolean = false,
    val optionsError: String? = null,
    val search: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class AdminAnimeViewModel(
    private val repository: AdminAnimeRepository,
    private val optionsRepository: AdminAnimeOptionsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminAnimeUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        refresh()
        loadOptions()
    }

    fun loadOptions() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    optionsLoading = true,
                    optionsError = null
                )
            }

            val genreResult = optionsRepository.getGenres()
            val studioResult = optionsRepository.getStudios()

            val errors = mutableListOf<String>()

            when (genreResult) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(genres = genreResult.data)
                    }
                }

                is ApiResult.Error -> {
                    errors.add("Genre: ${genreResult.message}")
                }
            }

            when (studioResult) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(studios = studioResult.data)
                    }
                }

                is ApiResult.Error -> {
                    errors.add("Studio: ${studioResult.message}")
                }
            }

            _uiState.update {
                it.copy(
                    optionsLoading = false,
                    optionsError = errors
                        .takeIf { list -> list.isNotEmpty() }
                        ?.joinToString("\n")
                )
            }
        }
    }

    fun updateSearch(value: String) {
        _uiState.update {
            it.copy(search = value)
        }

        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(350)
            fetchAnime()
        }
    }

    fun refresh() {
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            fetchAnime()
        }
    }

    private suspend fun fetchAnime() {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }

        when (
            val result = repository.getAnimeList(
                _uiState.value.search
            )
        ) {
            is ApiResult.Success -> {
                _uiState.update {
                    it.copy(
                        animeList = result.data,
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

    fun createAnime(
        request: AdminAnimeRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    message = null
                )
            }

            when (
                val result = repository.createAnime(request)
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = "Anime berhasil ditambahkan"
                        )
                    }

                    onSuccess()
                    refresh()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun updateAnime(
        animeId: String,
        request: AdminAnimeRequest,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    message = null
                )
            }

            when (
                val result = repository.updateAnime(
                    animeId,
                    request
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = "Anime berhasil diperbarui"
                        )
                    }

                    onSuccess()
                    refresh()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteAnime(
        animeId: String,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    message = null
                )
            }

            when (
                val result = repository.deleteAnime(animeId)
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = "Anime berhasil dihapus"
                        )
                    }

                    onSuccess()
                    refresh()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: AdminAnimeRepository,
        private val optionsRepository: AdminAnimeOptionsRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    AdminAnimeViewModel::class.java
                )
            ) {
                return AdminAnimeViewModel(repository, optionsRepository) as T
            }

            throw IllegalArgumentException(
                "Unknown Admin Anime ViewModel"
            )
        }
    }
}