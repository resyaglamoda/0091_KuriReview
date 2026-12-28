package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.ApiResult
import com.example.kurireview.data.model.Review
import com.example.kurireview.data.repository.ReviewRepository
import com.example.kurireview.data.repository.ReviewTextValidator
import com.example.kurireview.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AnimeReviewsSection(
    animeId: String,
    repository: ReviewRepository,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    var reviews by remember(animeId) {
        mutableStateOf<List<Review>>(emptyList())
    }
    var loading by remember(animeId) { mutableStateOf(true) }
    var saving by remember(animeId) { mutableStateOf(false) }
    var error by remember(animeId) { mutableStateOf<String?>(null) }
    var message by remember(animeId) { mutableStateOf<String?>(null) }
    var showDialog by remember(animeId) { mutableStateOf(false) }

    suspend fun reload() {
        loading = true
        when (val result = repository.getAnimeReviews(animeId)) {
            is ApiResult.Success -> {
                reviews = result.data
                error = null
            }
            is ApiResult.Error -> {
                error = result.message
            }
        }
        loading = false
    }

    LaunchedEffect(animeId) {
        reload()
    }

    if (showDialog) {
        var rating by remember(animeId) { mutableIntStateOf(8) }
        var comment by remember(animeId) {
            mutableStateOf("")
        }
        var dialogError by remember(animeId) {
            mutableStateOf<String?>(null)
        }

        AlertDialog(
            onDismissRequest = {
                if (!saving) showDialog = false
            },
            title = { Text("Write a Review") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Your rating: $rating / 10",
                        fontWeight = FontWeight.Bold
                    )

                    Slider(
                        value = rating.toFloat(),
                        onValueChange = {
                            rating = it.toInt().coerceIn(1, 10)
                        },
                        valueRange = 1f..10f,
                        steps = 8,
                        enabled = !saving
                    )

                    OutlinedTextField(
                        value = comment,
                        onValueChange = {
                            if (it.length <= 10000) {
                                comment = it
                            }
                        },
                        label = { Text("Your thoughts (optional)") },
                        minLines = 3,
                        maxLines = 5,
                        enabled = !saving
                    )

                    dialogError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        if (rating !in 1..10) return@TextButton

                        val validationError =
                            ReviewTextValidator.error(comment)

                        if (validationError != null) {
                            dialogError = validationError
                            return@TextButton
                        }

                        saving = true
                        dialogError = null

                        scope.launch {
                            try {
                                when (
                                    val result = repository.createReview(
                                        animeId = animeId,
                                        rating = rating,
                                        reviewText = comment
                                    )
                                ) {
                                    is ApiResult.Success -> {
                                        showDialog = false
                                        message = "Review berhasil dikirim"
                                        reload()
                                    }
                                    is ApiResult.Error -> {
                                        dialogError = result.message
                                    }
                                }
                            } finally {
                                saving = false
                            }
                        }
                    }
                ) {
                    Text(if (saving) "Sending..." else "Post Review")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !saving,
                    onClick = { showDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Community Reviews",
                color = KuriTextPrimary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            TextButton(
                onClick = {
                    scope.launch { reload() }
                }
            ) {
                Text("Refresh")
            }
        }

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KuriPrimary
            )
        ) {
            Text("Write a Review")
        }

        message?.let {
            Text(
                text = it,
                color = KuriLavender
            )
        }

        if (loading) {
            CircularProgressIndicator(color = KuriPrimary)
        } else if (error != null) {
            Text(
                text = error.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        } else if (reviews.isEmpty()) {
            Text(
                "No reviews yet. Be the first to review!",
                color = KuriTextSecondary
            )
        } else {
            reviews.forEach { review ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = KuriSurface,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            review.userName ?: "Anime Fan",
                            color = KuriTextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Rating: ${review.rating}/10",
                            color = KuriLavender
                        )

                        if (!review.reviewText.isNullOrBlank()) {
                            Text(
                                review.reviewText,
                                color = KuriTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}