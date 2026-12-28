package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.Review
import com.example.kurireview.ui.theme.*
import com.example.kurireview.data.repository.ReviewTextValidator
import com.example.kurireview.viewmodel.ReviewUiState

@Composable
fun ReviewScreen(
    state: ReviewUiState,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onUpdate: (String, Int, String, () -> Unit) -> Unit,
    onDelete: (String, () -> Unit) -> Unit,
    onAnimeClick: (String) -> Unit
) {
    var editing by remember { mutableStateOf<Review?>(null) }
    var deleting by remember { mutableStateOf<Review?>(null) }

    editing?.let { review ->
        var rating by remember(review.reviewId) {
            mutableIntStateOf(review.rating)
        }
        var comment by remember(review.reviewId) {
            mutableStateOf(review.reviewText.orEmpty())
        }

        var validationError by remember(review.reviewId) {
            mutableStateOf<String?>(null)
        }

        AlertDialog(
            onDismissRequest = {
                if (!state.saving) editing = null
            },
            title = { Text("Edit Review") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(review.animeTitle ?: "Anime")

                    Text("Rating: $rating / 10")

                    Slider(
                        value = rating.toFloat(),
                        onValueChange = {
                            rating = it.toInt().coerceIn(1, 10)
                        },
                        valueRange = 1f..10f,
                        steps = 8
                    )

                    OutlinedTextField(
                        value = comment,
                        onValueChange = {
                            if (it.length <= 10000) comment = it
                        },
                        label = { Text("Your review") },
                        minLines = 3,
                        maxLines = 6,
                        isError = validationError != null
                    )

                    validationError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.saving,
                    onClick = {
                        validationError =
                            ReviewTextValidator.error(comment)

                        if (validationError != null) {
                            return@TextButton
                        }

                        onUpdate(
                            review.reviewId,
                            rating,
                            comment
                        ) {
                            editing = null
                        }
                    }
                ) {
                    Text(if (state.saving) "Saving..." else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.saving,
                    onClick = { editing = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    deleting?.let { review ->
        AlertDialog(
            onDismissRequest = {
                if (!state.saving) deleting = null
            },
            title = { Text("Delete Review?") },
            text = {
                Text("Delete your review for ${review.animeTitle ?: "this anime"}?")
            },
            confirmButton = {
                TextButton(
                    enabled = !state.saving,
                    onClick = {
                        onDelete(review.reviewId) {
                            deleting = null
                        }
                    }
                ) {
                    Text("Delete", color = KuriError)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.saving,
                    onClick = { deleting = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "My Reviews",
                color = KuriTextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = onRefresh) {
                Text("Refresh", color = KuriLavender)
            }
        }

        Text(
            "Your ratings and anime opinions.",
            color = KuriTextSecondary
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.search,
            onValueChange = onSearchChange,
            label = { Text("Search reviews") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        state.message?.let {
            Text(it, color = KuriLavender)
            Spacer(Modifier.height(8.dp))
        }

        when {
            state.loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = KuriPrimary)
                }
            }

            state.error != null -> {
                Column {
                    Text(state.error, color = KuriError)
                    TextButton(onClick = onRefresh) {
                        Text("Try again")
                    }
                }
            }

            state.reviews.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No reviews yet. Explore anime to write one!",
                        color = KuriTextSecondary
                    )
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = state.reviews,
                        key = { it.reviewId }
                    ) { review ->
                        Surface(
                            color = KuriSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    review.animeTitle ?: "Anime",
                                    modifier = Modifier.clickable {
                                        onAnimeClick(review.animeId)
                                    },
                                    color = KuriTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "Rating ${review.rating}/10",
                                    color = KuriLavender
                                )

                                if (!review.reviewText.isNullOrBlank()) {
                                    Text(
                                        review.reviewText,
                                        color = KuriTextSecondary
                                    )
                                }

                                if (review.status == "HIDDEN") {
                                    Text(
                                        "Hidden by moderator",
                                        color = KuriError
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        enabled = !state.saving,
                                        onClick = { editing = review }
                                    ) {
                                        Text("Edit")
                                    }

                                    TextButton(
                                        enabled = !state.saving,
                                        onClick = { deleting = review }
                                    ) {
                                        Text("Delete", color = KuriError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}