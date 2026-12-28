package com.example.kurireview.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.AdminAnimeRequest
import com.example.kurireview.data.model.Anime
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.AdminAnimeUiState
import com.example.kurireview.data.remote.AdminOtherApiService
import com.example.kurireview.ui.components.AdminPosterTools

@Composable
fun AdminAnimeScreen(
    state: AdminAnimeUiState,
    posterApi: AdminOtherApiService,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onRefresh: () -> Unit,
    onCreate: (AdminAnimeRequest, () -> Unit) -> Unit,
    onUpdate: (String, AdminAnimeRequest, () -> Unit) -> Unit,
    onDelete: (String, () -> Unit) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Anime?>(null) }
    var deleting by remember { mutableStateOf<Anime?>(null) }

    if (showCreate || editing != null) {
        val anime = editing
        val formKey = anime?.animeId ?: "new"

        var title by remember(formKey) {
            mutableStateOf(anime?.title.orEmpty())
        }
        var genreId by remember(formKey) {
            mutableStateOf(anime?.genreId.orEmpty())
        }
        var studioId by remember(formKey) {
            mutableStateOf(anime?.studioId.orEmpty())
        }
        var synopsis by remember(formKey) {
            mutableStateOf(anime?.synopsis.orEmpty())
        }
        var year by remember(formKey) {
            mutableStateOf(anime?.seasonYear?.toString().orEmpty())
        }
        var airingStatus by remember(formKey) {
            mutableStateOf(anime?.airingStatus ?: "FINISHED")
        }

        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    showCreate = false
                    editing = null
                }
            },
            title = {
                Text(if (anime == null) "Add Anime" else "Edit Anime")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 200) title = it },
                        label = { Text("Anime title *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    AdminAnimeChoiceDropdown(
                        label = "Genre *",
                        choices = state.genres.map {
                            it.genreId to it.name
                        },
                        selectedId = genreId,
                        onSelected = { genreId = it },
                        enabled = !state.isSaving &&
                            !state.optionsLoading
                    )

                    AdminAnimeChoiceDropdown(
                        label = "Studio (optional)",
                        choices = listOf("" to "No studio") +
                            state.studios.map {
                                it.studioId to it.name
                            },
                        selectedId = studioId,
                        onSelected = { studioId = it },
                        enabled = !state.isSaving &&
                            !state.optionsLoading
                    )

                    OutlinedTextField(
                        value = year,
                        onValueChange = {
                            year = it.filter(Char::isDigit).take(4)
                        },
                        label = { Text("Release year (optional)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = airingStatus,
                        onValueChange = {
                            if (it.length <= 30) airingStatus = it
                        },
                        label = { Text("Airing status *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = synopsis,
                        onValueChange = {
                            if (it.length <= 50000) synopsis = it
                        },
                        label = { Text("Synopsis") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6
                    )

                    if (state.optionsLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Loading genres and studios...")
                        }
                    }

                    state.optionsError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (state.genres.isEmpty() && !state.optionsLoading) {
                        Text(
                            "Genre list is unavailable. Please retry.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    state.message?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving &&
                        title.isNotBlank() &&
                        state.genres.any { it.genreId == genreId } &&
                        !state.optionsLoading &&
                        (studioId.isBlank() ||
                            state.studios.any { it.studioId == studioId }) &&
                        airingStatus.isNotBlank(),
                    onClick = {
                        val request = AdminAnimeRequest(
                            genreId = genreId,
                            studioId = studioId.ifBlank { null },
                            title = title.trim(),
                            synopsis = synopsis.trim(),
                            seasonYear = year.toIntOrNull(),
                            airingStatus = airingStatus.trim()
                        )

                        if (anime == null) {
                            onCreate(request) {
                                showCreate = false
                            }
                        } else {
                            onUpdate(anime.animeId, request) {
                                editing = null
                            }
                        }
                    }
                ) {
                    Text(if (state.isSaving) "Saving..." else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        showCreate = false
                        editing = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    deleting?.let { anime ->
        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) deleting = null
            },
            title = { Text("Delete Anime?") },
            text = {
                Column {
                    Text("Delete ${anime.title}?")
                    Text(
                        "This action may also affect related reviews " +
                            "and watchlists."
                    )
                    state.message?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        onDelete(anime.animeId) {
                            deleting = null
                        }
                    }
                ) {
                    Text("Delete", color = KuriError)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSaving,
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
            .safeDrawingPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Back to Dashboard", color = KuriLavender)
        }

        Text(
            "Manage Anime",
            style = MaterialTheme.typography.headlineMedium,
            color = KuriTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            "${state.animeList.size} anime in current results",
            color = KuriTextSecondary
        )

        Button(
            onClick = { showCreate = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = KuriPrimary
            )
        ) {
            Text("+ Add Anime")
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = onSearch,
            label = { Text("Search anime") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        TextButton(onClick = onRefresh) {
            Text("Refresh", color = KuriLavender)
        }

        if (state.message != null) {
            Text(state.message, color = KuriLavender)
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = KuriPrimary)
                }
            }

            state.error != null -> {
                Text(
                    state.error,
                    color = KuriError
                )
            }

            state.animeList.isEmpty() -> {
                Text(
                    "No anime found.",
                    color = KuriTextSecondary
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = state.animeList,
                        key = { it.animeId }
                    ) { anime ->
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
                                    anime.title,
                                    color = KuriTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    listOfNotNull(
                                        anime.genreName,
                                        anime.studioName,
                                        anime.seasonYear?.toString()
                                    ).joinToString(" | "),
                                    color = KuriTextSecondary
                                )

                                Text(
                                    anime.airingStatus ?: "Unknown status",
                                    color = KuriLavender
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { editing = anime },
                                        enabled = !state.isSaving
                                    ) {
                                        Text("Edit")
                                    }

                                    TextButton(
                                        onClick = { deleting = anime },
                                        enabled = !state.isSaving
                                    ) {
                                        Text("Delete", color = KuriError)
                                    }
                                }

                                AdminPosterTools(
                                    animeId = anime.animeId,
                                    api = posterApi,
                                    onChanged = onRefresh
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAnimeChoiceDropdown(
    label: String,
    choices: List<Pair<String, String>>,
    selectedId: String,
    onSelected: (String) -> Unit,
    enabled: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = choices
        .firstOrNull { it.first == selectedId }
        ?.second
        ?: if (selectedId.isBlank()) {
            "Select an option"
        } else {
            "Unknown option ($selectedId)"
        }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                enabled = enabled && choices.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedName,
                    modifier = Modifier.weight(1f)
                )
                Text("  ▾")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                choices.forEach { (id, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            onSelected(id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}