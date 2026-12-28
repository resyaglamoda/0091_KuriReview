package com.example.kurireview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.Genre
import com.example.kurireview.data.repository.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val anime: List<Anime> = emptyList(),
    val genres: List<Genre> = emptyList(),

    val searchQuery: String = "",
    val selectedGenreId: String? = null,

    val isLoading: Boolean = true,
    val isGenresLoading: Boolean = true,

    val error: String? = null,
    val genresError: String? = null
) {

    val isEmpty: Boolean
        get() = !isLoading &&
            error == null &&
            anime.isEmpty()

    val isFiltered: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedGenreId != null
}

class CatalogViewModel(
    private val repository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CatalogUiState()
    )

    val uiState: StateFlow<CatalogUiState> =
        _uiState.asStateFlow()

    private var catalogJob: Job? = null
    private var genresJob: Job? = null

    init {
        refreshCatalog()
        loadGenres()
    }

    fun onSearchChange(query: String) {

        if (_uiState.value.searchQuery == query) {
            return
        }

        _uiState.update {
            it.copy(searchQuery = query)
        }

        scheduleCatalogLoad(delayMillis = 350L)
    }

    fun onGenreSelected(genreId: String?) {

        if (_uiState.value.selectedGenreId == genreId) {
            return
        }

        _uiState.update {
            it.copy(selectedGenreId = genreId)
        }

        scheduleCatalogLoad(delayMillis = 0L)
    }

    fun clearFilters() {

        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedGenreId = null
            )
        }

        scheduleCatalogLoad(delayMillis = 0L)
    }

    fun refreshCatalog() {
        scheduleCatalogLoad(delayMillis = 0L)
    }

    private fun scheduleCatalogLoad(
        delayMillis: Long
    ) {

        catalogJob?.cancel()

        val search = _uiState.value.searchQuery
        val genreId = _uiState.value.selectedGenreId

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }

        catalogJob = viewModelScope.launch {

            if (delayMillis > 0) {
                delay(delayMillis)
            }

            when (
                val result = repository.getAnime(
                    search = search,
                    genreId = genreId
                )
            ) {

                is ApiResult.Success -> {

                    _uiState.update {
                        it.copy(
                            anime = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }

                is ApiResult.Error -> {

                    _uiState.update {
                        it.copy(
                            anime = emptyList(),
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun loadGenres() {

        genresJob?.cancel()

        _uiState.update {
            it.copy(
                isGenresLoading = true,
                genresError = null
            )
        }

        genresJob = viewModelScope.launch {

            when (val result = repository.getGenres()) {

                is ApiResult.Success -> {

                    _uiState.update {
                        it.copy(
                            genres = result.data,
                            isGenresLoading = false,
                            genresError = null
                        )
                    }
                }

                is ApiResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isGenresLoading = false,
                            genresError = result.message
                        )
                    }
                }
            }
        }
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
                    CatalogViewModel::class.java
                )
            ) {
                return CatalogViewModel(repository) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }
    }
}