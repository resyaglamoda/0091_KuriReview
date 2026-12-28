package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.data.repository.ReviewRepository
import com.example.kurireview.data.remote.ApiConfig
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.AnimeDetailUiState

@Composable
fun AnimeDetailScreen(
    state: AnimeDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    isAddingToWatchlist: Boolean,
    watchlistMessage: String?,
    onAddToWatchlist: () -> Unit,
    reviewRepository: ReviewRepository
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← Back", color = KuriLavender)
            }

            Text(
                text = "Anime details",
                color = KuriTextPrimary,
                style = MaterialTheme.typography.titleMedium
            )
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = KuriPrimary
                    )
                }
            }

            state.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.error,
                        color = KuriError
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(onClick = onRetry) {
                        Text("Try again")
                    }
                }
            }

            state.anime != null -> {
                AnimeDetailContent(
                    anime = state.anime,
                    isAddingToWatchlist = isAddingToWatchlist,
                    watchlistMessage = watchlistMessage,
                    onAddToWatchlist = onAddToWatchlist,
                    reviewRepository = reviewRepository
                )
            }
        }
    }
}

@Composable
private fun AnimeDetailContent(
    anime: Anime,
    isAddingToWatchlist: Boolean,
    watchlistMessage: String?,
    onAddToWatchlist: () -> Unit,
    reviewRepository: ReviewRepository
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        val poster = anime.posterPath?.takeIf {
            it.startsWith("/uploads/posters/") &&
                !it.contains("..")
        }?.let {
            ApiConfig.SERVER_URL + it
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    KuriSurfaceVariant,
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (poster != null) {
                AsyncImage(
                    model = ImageRequest.Builder(
                        LocalContext.current
                    )
                        .data(poster)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Poster ${anime.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "No poster available",
                    color = KuriTextMuted
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = anime.title,
            style = MaterialTheme.typography.headlineMedium,
            color = KuriTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = KuriSurface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailInfo("Genre", anime.genreName)
                DetailInfo("Studio", anime.studioName)
                DetailInfo(
                    "Year",
                    anime.seasonYear?.toString()
                )
                DetailInfo(
                    "Status",
                    anime.airingStatus
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "Synopsis",
            style = MaterialTheme.typography.titleLarge,
            color = KuriTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = anime.synopsis
                ?.takeIf { it.isNotBlank() }
                ?: "No synopsis available.",
            color = KuriTextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Community rating",
            style = MaterialTheme.typography.titleLarge,
            color = KuriTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        val ratingText = anime.averageRating
            ?.let { "%.1f / 10".format(it) }
            ?: "No ratings yet"

        Text(
            text = ratingText,
            color = KuriRating,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "${anime.reviewCount} reviews",
            color = KuriTextMuted,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = onAddToWatchlist,
            enabled = !isAddingToWatchlist,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KuriPrimary
            )
        ) {
            if (isAddingToWatchlist) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = KuriTextPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Add to Watchlist")
            }
        }

        watchlistMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = KuriLavender,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(Modifier.height(24.dp))

        AnimeReviewsSection(
            animeId = anime.animeId,
            repository = reviewRepository
        )

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun DetailInfo(
    label: String,
    value: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = KuriTextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value?.takeIf { it.isNotBlank() } ?: "—",
            color = KuriTextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}