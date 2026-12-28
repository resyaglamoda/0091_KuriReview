package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.WatchStatus
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.WatchlistUiState
import com.example.kurireview.ui.components.WatchlistPdfTools

@Composable
fun WatchlistScreen(
    state: WatchlistUiState,
    onSearchChange: (String) -> Unit,
    onStatusFilter: (String?) -> Unit,
    onRefresh: () -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onAnimeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember {
        mutableStateOf<WatchlistItem?>(null)
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove anime?") },
            text = {
                Text(
                    "Remove ${item.animeTitle ?: "this anime"} from your Watchlist?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item.watchlistItemId)
                        pendingDelete = null
                    }
                ) {
                    Text("Remove", color = KuriError)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.padding(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = 12.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "My Watchlist",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KuriTextPrimary,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onRefresh) {
                    Text("Refresh", color = KuriLavender)
                }
            }

            Text(
                "Keep track of your anime journey.",
                color = KuriTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )

            WatchlistPdfTools(
                items = state.items,
                enabled = !state.isLoading &&
                    state.error == null &&
                    state.search.isBlank() &&
                    state.selectedStatus == null
            )

            if (state.search.isNotBlank() ||
                state.selectedStatus != null) {
                Text(
                    "Hapus pencarian dan filter untuk mengekspor seluruh watchlist.",
                    color = KuriTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = state.search,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search your watchlist...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KuriPrimary,
                    unfocusedBorderColor = KuriBorder,
                    focusedContainerColor = KuriSurface,
                    unfocusedContainerColor = KuriSurface
                )
            )

            Spacer(Modifier.height(12.dp))
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedStatus == null,
                    onClick = { onStatusFilter(null) },
                    label = { Text("All") }
                )
            }

            items(WatchStatus.all) { status ->
                FilterChip(
                    selected = state.selectedStatus == status,
                    onClick = { onStatusFilter(status) },
                    label = { Text(WatchStatus.label(status)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KuriPrimary,
                        selectedLabelColor = KuriTextPrimary
                    )
                )
            }
        }

        state.message?.let { message ->
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 18.dp),
                color = KuriLavender,
                style = MaterialTheme.typography.bodySmall
            )
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = KuriPrimary)
                }
            }

            state.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error, color = KuriError)
                    TextButton(onClick = onRefresh) {
                        Text("Try again")
                    }
                }
            }

            state.items.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "No anime in your Watchlist",
                        color = KuriTextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Explore anime and save your favorites.",
                        color = KuriTextSecondary
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.items,
                        key = { it.watchlistItemId }
                    ) { item ->
                        WatchlistCard(
                            item = item,
                            busy = state.busyItemId != null,
                            onUpdateStatus = { status ->
                                onUpdateStatus(item.watchlistItemId, status)
                            },
                            onDelete = { pendingDelete = item },
                            onAnimeClick = {
                                onAnimeClick(item.animeId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchlistCard(
    item: WatchlistItem,
    busy: Boolean,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onAnimeClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = KuriSurface,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = item.animeTitle ?: "Anime",
                modifier = Modifier.clickable(onClick = onAnimeClick),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = KuriTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            item.genreName?.let {
                Text(
                    text = it,
                    color = KuriTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        enabled = !busy
                    ) {
                        Text(WatchStatus.label(item.watchStatus))
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        WatchStatus.all.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(WatchStatus.label(status)) },
                                onClick = {
                                    expanded = false
                                    if (status != item.watchStatus) {
                                        onUpdateStatus(status)
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                TextButton(
                    onClick = onDelete,
                    enabled = !busy
                ) {
                    Text("Remove", color = KuriError)
                }
            }
        }
    }
}