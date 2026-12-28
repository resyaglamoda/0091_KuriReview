package com.example.kurireview.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.remote.AdminOtherApiService
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.ui.components.WatchlistPdfTools
import com.example.kurireview.ui.theme.*
import com.google.gson.JsonObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

private fun JsonObject.str(vararg names: String): String {
    for (name in names) {
        try {
            val value = get(name)
            if (value != null && !value.isJsonNull && value.isJsonPrimitive) {
                return value.asString
            }
        } catch (_: Exception) {}
    }
    return ""
}

private fun payload(vararg fields: Pair<String, String>): JsonObject =
    JsonObject().apply {
        fields.forEach { (key, value) -> addProperty(key, value) }
    }

private fun parseRows(response: Response<JsonObject>): List<JsonObject> {
    if (!response.isSuccessful) throw Exception(
        "HTTP ${response.code()}: ${response.errorBody()?.string().orEmpty()}"
    )
    val body = response.body() ?: throw Exception("Respons kosong")
    if (body.get("success")?.asBoolean != true) {
        throw Exception(body.str("message").ifBlank { "Permintaan gagal" })
    }
    val data = body.get("data")
    if (data == null || !data.isJsonArray) {
        throw Exception("Format daftar dari server tidak sesuai")
    }
    return data.asJsonArray.mapNotNull {
        if (it.isJsonObject) it.asJsonObject else null
    }
}

private fun requireSuccess(response: Response<JsonObject>) {
    if (!response.isSuccessful) {
        val detail = try {
            JSONObject(response.errorBody()?.string().orEmpty())
                .optString("message")
        } catch (_: Exception) {
            ""
        }
        throw Exception(detail.ifBlank { "HTTP ${response.code()}" })
    }
    if (response.body()?.get("success")?.asBoolean != true) {
        throw Exception(response.body()?.str("message").orEmpty()
            .ifBlank { "Operasi gagal" })
    }
}

@Composable
fun AdminOtherScreen(
    section: String,
    api: AdminOtherApiService,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var rows by remember(section) { mutableStateOf<List<JsonObject>>(emptyList()) }
    var loading by remember(section) { mutableStateOf(true) }
    var saving by remember(section) { mutableStateOf(false) }
    var error by remember(section) { mutableStateOf<String?>(null) }
    var message by remember(section) { mutableStateOf<String?>(null) }
    var search by remember(section) { mutableStateOf("") }
    var exportOwnerId by remember(section) { mutableStateOf("") }
    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JsonObject?>(null) }
    var deleting by remember { mutableStateOf<JsonObject?>(null) }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("USER") }
    var active by remember { mutableStateOf(true) }
    var userId by remember { mutableStateOf("") }
    var animeId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("PLAN_TO_WATCH") }

    suspend fun reload() {
        loading = true
        error = null
        try {
            val response = when (section) {
                "genres" -> api.genres(search.ifBlank { null })
                "users" -> api.users(search.ifBlank { null })
                "reviews" -> api.reviews(search.ifBlank { null })
                "watchlists" -> api.watchlists(search.ifBlank { null })
                "studios" -> api.studios()
                else -> throw Exception("Halaman tidak dikenal")
            }
            rows = parseRows(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Gagal memuat data"
        } finally {
            loading = false
        }
    }

    fun execute(action: suspend () -> Response<JsonObject>) {
        if (saving) return
        scope.launch {
            saving = true
            message = null
            try {
                requireSuccess(action())
                message = "Operasi berhasil"
                formOpen = false
                deleting = null
                editing = null
                reload()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "Operasi gagal"
            } finally {
                saving = false
            }
        }
    }

    fun openForm(item: JsonObject?) {
        editing = item
        name = item?.str("name").orEmpty()
        description = item?.str("description").orEmpty()
        email = item?.str("email").orEmpty()
        password = ""
        role = item?.str("role")?.ifBlank { "USER" } ?: "USER"
        active = item?.str("is_active") != "false"
        userId = item?.str("user_id").orEmpty()
        animeId = item?.str("anime_id").orEmpty()
        status = item?.str("watch_status")
            ?.ifBlank { "PLAN_TO_WATCH" } ?: "PLAN_TO_WATCH"
        message = null
        formOpen = true
    }

    LaunchedEffect(section) {
        reload()
    }

    val title = when (section) {
        "genres" -> "Manage Genres"
        "users" -> "Manage Users"
        "reviews" -> "Moderate Reviews"
        "watchlists" -> "User Watchlists"
        "studios" -> "Studios"
        else -> "Admin"
    }

    if (formOpen) {
        AlertDialog(
            onDismissRequest = { if (!saving) formOpen = false },
            title = {
                Text(if (editing == null) "Tambah Data" else "Edit Data")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (section == "genres" || section == "users") {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nama") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (section == "genres") {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Deskripsi") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (section == "users") {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = {
                                Text(if (editing == null) "Password" else "Password baru (opsional)")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Role")
                        Row {
                            listOf("USER", "ADMIN").forEach { option ->
                                FilterChip(
                                    selected = role == option,
                                    onClick = { role = option },
                                    label = { Text(option) }
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = active,
                                onCheckedChange = { active = it }
                            )
                            Text("Akun aktif")
                        }
                    }

                    if (section == "watchlists") {
                        if (editing == null) {
                            OutlinedTextField(
                                value = userId,
                                onValueChange = { userId = it.filter(Char::isDigit) },
                                label = { Text("User ID") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = animeId,
                                onValueChange = { animeId = it.filter(Char::isDigit) },
                                label = { Text("Anime ID") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text("Status Watchlist")
                        listOf(
                            "PLAN_TO_WATCH",
                            "WATCHING",
                            "COMPLETED"
                        ).forEach { option ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = status == option,
                                    onClick = { status = option }
                                )
                                Text(option)
                            }
                        }
                    }

                    message?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        val item = editing
                        when (section) {
                            "genres" -> {
                                if (name.isBlank() || name.length > 80 ||
                                    description.length > 10000) {
                                    message = "Periksa nama dan deskripsi genre"
                                } else {
                                    val body = payload(
                                        "name" to name.trim(),
                                        "description" to description.trim()
                                    )
                                    if (item == null) {
                                        execute { api.addGenre(body) }
                                    } else {
                                        execute {
                                            api.editGenre(item.str("genre_id"), body)
                                        }
                                    }
                                }
                            }

                            "users" -> {
                                if (name.isBlank() || email.isBlank() ||
                                    (item == null && password.length < 8) ||
                                    (password.isNotBlank() && password.length < 8)) {
                                    message = "Nama, email, atau password belum valid"
                                } else {
                                    val body = payload(
                                        "name" to name.trim(),
                                        "email" to email.trim(),
                                        "role" to role
                                    )
                                    body.addProperty("is_active", active)
                                    if (password.isNotBlank()) {
                                        body.addProperty("password", password)
                                    }
                                    if (item == null) {
                                        execute { api.addUser(body) }
                                    } else {
                                        execute {
                                            api.editUser(item.str("user_id"), body)
                                        }
                                    }
                                }
                            }

                            "watchlists" -> {
                                val body = payload("watch_status" to status)
                                if (item == null) {
                                    if (userId.toLongOrNull() == null ||
                                        animeId.toLongOrNull() == null) {
                                        message = "User ID dan Anime ID wajib valid"
                                    } else {
                                        body.addProperty("anime_id", animeId)
                                        execute { api.addWatchlist(userId, body) }
                                    }
                                } else {
                                    execute {
                                        api.editWatchlist(
                                            item.str("watchlist_item_id"),
                                            body = body
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(if (saving) "Menyimpan..." else "Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        formOpen = false
                        message = null
                    }
                ) { Text("Batal") }
            }
        )
    }

    deleting?.let { item ->
        val id = when (section) {
            "genres" -> item.str("genre_id")
            "users" -> item.str("user_id")
            "reviews" -> item.str("review_id")
            "watchlists" -> item.str("watchlist_item_id")
            else -> ""
        }

        AlertDialog(
            onDismissRequest = { if (!saving) deleting = null },
            title = { Text("Konfirmasi Hapus") },
            text = {
                Column {
                    Text("Yakin ingin menghapus data ini?")
                    Text("Tindakan ini tidak dapat dibatalkan.")
                    message?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving && id.isNotBlank(),
                    onClick = {
                        execute {
                            when (section) {
                                "genres" -> api.deleteGenre(id)
                                "users" -> api.deleteUser(id)
                                "reviews" -> api.deleteReview(id)
                                "watchlists" -> api.deleteWatchlist(id)
                                else -> throw Exception("Tidak didukung")
                            }
                        }
                    }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        deleting = null
                        message = null
                    }
                ) { Text("Batal") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Kembali ke Dashboard", color = KuriLavender)
        }

        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = KuriTextPrimary
        )

        if (section == "watchlists") {
            Text(
                "Ekspor watchlist pengguna",
                color = KuriTextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = exportOwnerId,
                onValueChange = {
                    exportOwnerId = it.filter(Char::isDigit)
                },
                label = { Text("ID pengguna untuk ekspor PDF") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            val exportItems = remember(rows, exportOwnerId) {
                rows
                    .filter {
                        exportOwnerId.isNotBlank() &&
                            it.str("user_id") == exportOwnerId
                    }
                    .mapNotNull { item ->
                        val id = item.str("watchlist_item_id")
                        val anime = item.str("anime_id")
                        val owner = item.str("user_id")
                        val watchStatus = item.str("watch_status")

                        if (
                            id.isBlank() ||
                            anime.isBlank() ||
                            owner.isBlank() ||
                            watchStatus.isBlank()
                        ) {
                            null
                        } else {
                            WatchlistItem(
                                watchlistItemId = id,
                                userId = owner,
                                animeId = anime,
                                watchStatus = watchStatus,
                                animeTitle = item.str("anime_title"),
                                genreName = item.str("genre_name"),
                                studioName = item.str("studio_name"),
                                posterPath = item.str("poster_path")
                            )
                        }
                    }
            }

            Text(
                if (exportOwnerId.isBlank()) {
                    "Masukkan ID pengguna terlebih dahulu."
                } else {
                    "${exportItems.size} anime siap diekspor."
                },
                color = KuriTextSecondary
            )

            WatchlistPdfTools(
                items = exportItems,
                enabled = !loading &&
                    error == null &&
                    exportOwnerId.isNotBlank()
            )
        }

        if (section != "studios") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Cari data") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (section in listOf("genres", "users", "watchlists")) {
                Button(
                    onClick = { openForm(null) },
                    enabled = !saving
                ) { Text("+ Tambah") }
            }
            OutlinedButton(onClick = { scope.launch { reload() } }) {
                Text("Muat Ulang")
            }
        }

        message?.let { Text(it, color = KuriLavender) }
        error?.let { Text(it, color = KuriError) }

        if (loading) {
            CircularProgressIndicator()
        } else {
            val filtered = if (section == "studios") {
                rows
            } else {
                rows.filter { it.toString().contains(search, ignoreCase = true) }
            }

            Text(
                "${filtered.size} data",
                color = KuriTextSecondary
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered) { item ->
                    val id = when (section) {
                        "genres" -> item.str("genre_id")
                        "users" -> item.str("user_id")
                        "reviews" -> item.str("review_id")
                        "watchlists" -> item.str("watchlist_item_id")
                        "studios" -> item.str("studio_id")
                        else -> ""
                    }

                    Surface(
                        color = KuriSurface,
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val heading = when (section) {
                                "genres", "studios" -> item.str("name")
                                "users" -> item.str("name", "email")
                                "reviews" -> item.str("anime_title", "review_text")
                                "watchlists" -> item.str("anime_title", "title")
                                else -> ""
                            }

                            Text(
                                heading.ifBlank { "Data #$id" },
                                fontWeight = FontWeight.Bold,
                                color = KuriTextPrimary
                            )

                            val details = when (section) {
                                "genres" -> item.str("description")
                                "users" ->
                                    "ID: ${item.str("user_id")} | ${item.str("email")} | ${item.str("role")} | Aktif: ${item.str("is_active")}"
                                "reviews" ->
                                    "Pemilik: ${item.str("user_name", "reviewer_name", "name").ifBlank { "Belum tersedia" }} (ID: ${item.str("user_id")})\nReview ID: $id | Rating: ${item.str("rating")}/10 | ${item.str("status")}\n${item.str("review_text")}"
                                "watchlists" ->
                                    "Pemilik: ${item.str("user_name")} (ID: ${item.str("user_id")}) | Anime ID: ${item.str("anime_id")} | ${item.str("watch_status")}"
                                else -> "Studio ID: $id"
                            }

                            Text(details, color = KuriTextSecondary)

                            if (section == "reviews") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        enabled = !saving && id.isNotBlank(),
                                        onClick = {
                                            val next = if (item.str("status") == "HIDDEN") {
                                                "ACTIVE"
                                            } else {
                                                "HIDDEN"
                                            }
                                            execute {
                                                api.moderateReview(
                                                    id,
                                                    body = payload("status" to next)
                                                )
                                            }
                                        }
                                    ) {
                                        Text(
                                            if (item.str("status") == "HIDDEN")
                                                "Pulihkan" else "Sembunyikan"
                                        )
                                    }
                                    TextButton(
                                        enabled = !saving && id.isNotBlank(),
                                        onClick = { deleting = item }
                                    ) { Text("Hapus", color = KuriError) }
                                }
                            }

                            if (section in listOf("genres", "users", "watchlists")) {
                                Row {
                                    OutlinedButton(
                                        enabled = !saving && id.isNotBlank(),
                                        onClick = { openForm(item) }
                                    ) { Text("Edit") }

                                    Spacer(Modifier.width(8.dp))

                                    TextButton(
                                        enabled = !saving && id.isNotBlank(),
                                        onClick = { deleting = item }
                                    ) { Text("Hapus", color = KuriError) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}