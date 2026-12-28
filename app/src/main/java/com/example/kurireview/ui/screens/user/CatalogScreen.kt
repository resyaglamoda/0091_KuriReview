package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.model.Genre
import com.example.kurireview.data.remote.ApiConfig
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.CatalogUiState

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onSearchChange: (String) -> Unit,
    onGenreSelected: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onRefresh: () -> Unit,
    onAnimeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(
        state.searchQuery,
        state.selectedGenreId
    ) {
        gridState.scrollToItem(0)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 18.dp,
            bottom = 32.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Discover",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = KuriTextPrimary
                        )

                        Text(
                            text = "Find your next favorite anime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KuriTextSecondary
                        )
                    }

                    TextButton(onClick = onRefresh) {
                        Text(
                            text = "Refresh",
                            color = KuriLavender
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("Search anime titles...")
                    },
                    leadingIcon = {
                        Text(
                            text = "⌕",
                            style = MaterialTheme.typography.headlineMedium,
                            color = KuriLavender
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    onSearchChange("")
                                }
                            ) {
                                Text(
                                    text = "Clear",
                                    color = KuriLavender
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KuriPrimary,
                        unfocusedBorderColor = KuriBorder,
                        focusedContainerColor = KuriSurface,
                        unfocusedContainerColor = KuriSurface
                    )
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Genres",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KuriTextPrimary
                )

                Spacer(Modifier.height(10.dp))

                GenreFilterRow(
                    genres = state.genres,
                    selectedGenreId = state.selectedGenreId,
                    isLoading = state.isGenresLoading,
                    onGenreSelected = onGenreSelected
                )

                state.genresError?.let { message ->
                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = message,
                        color = KuriError,
                        style = MaterialTheme.typography.bodySmall
                    )

                    TextButton(
                        onClick = onRefresh
                    ) {
                        Text("Refresh catalog")
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (state.isFiltered) {
                                "Search results"
                            } else {
                                "Explore anime"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = KuriTextPrimary
                        )

                        if (!state.isLoading &&
                            state.error == null
                        ) {
                            Text(
                                text = "${state.anime.size} anime",
                                style = MaterialTheme.typography.bodySmall,
                                color = KuriTextMuted
                            )
                        }
                    }

                    if (state.isFiltered) {
                        TextButton(
                            onClick = onClearFilters
                        ) {
                            Text(
                                text = "Reset",
                                color = KuriLavender
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        when {
            state.isLoading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = KuriPrimary
                        )
                    }
                }
            }

            state.error != null -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage(
                        title = "Couldn't load anime",
                        description = state.error,
                        buttonText = "Try again",
                        onButtonClick = onRefresh
                    )
                }
            }

            state.isEmpty -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage(
                        title = "No anime found",
                        description = if (state.isFiltered) {
                            "Try another title or genre."
                        } else {
                            "The anime catalog is empty."
                        },
                        buttonText = if (state.isFiltered) {
                            "Clear filters"
                        } else {
                            "Refresh"
                        },
                        onButtonClick = if (state.isFiltered) {
                            onClearFilters
                        } else {
                            onRefresh
                        }
                    )
                }
            }

            else -> {
                items(
                    items = state.anime,
                    key = { it.animeId }
                ) { anime ->
                    AnimePosterCard(
                        anime = anime,
                        onClick = {
                            onAnimeClick(anime.animeId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreFilterRow(
    genres: List<Genre>,
    selectedGenreId: String?,
    isLoading: Boolean,
    onGenreSelected: (String?) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedGenreId == null,
                onClick = {
                    onGenreSelected(null)
                },
                label = {
                    Text("All")
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KuriPrimary,
                    selectedLabelColor = KuriTextPrimary
                )
            )
        }

        items(
            items = genres,
            key = { it.genreId }
        ) { genre ->
            FilterChip(
                selected = selectedGenreId == genre.genreId,
                onClick = {
                    onGenreSelected(genre.genreId)
                },
                label = {
                    Text(genre.name)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KuriPrimary,
                    selectedLabelColor = KuriTextPrimary
                )
            )
        }

        if (isLoading) {
            item {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp),
                    strokeWidth = 2.dp,
                    color = KuriLavender
                )
            }
        }
    }
}

@Composable
private fun AnimePosterCard(
    anime: Anime,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(16.dp))
                .background(KuriSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val path = anime.posterPath
            val posterUrl = remember(path) {
                when {
                    path.isNullOrBlank() -> null
                    path.startsWith("/uploads/posters/") &&
                        !path.contains("..") ->
                        ApiConfig.SERVER_URL + path
                    else -> null
                }
            }

            if (posterUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(
                        LocalContext.current
                    )
                        .data(posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Poster ${anime.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "K",
                        style = MaterialTheme.typography.displayLarge,
                        color = KuriLavender
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "No poster",
                        style = MaterialTheme.typography.bodySmall,
                        color = KuriTextMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = anime.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = KuriTextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CatalogMessage(
    title: String,
    description: String,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = KuriTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = KuriTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onButtonClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = KuriPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(buttonText)
        }
    }
}