package com.example.kurireview.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.remote.AdminOtherApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import com.google.gson.JsonObject
import java.io.ByteArrayOutputStream

private fun checkPosterResponse(response: Response<JsonObject>) {
    if (!response.isSuccessful) {
        val message = try {
            JSONObject(response.errorBody()?.string().orEmpty())
                .optString("message")
        } catch (_: Exception) { "" }
        throw Exception(message.ifBlank { "HTTP ${response.code()}" })
    }
    if (response.body()?.get("success")?.asBoolean != true) {
        throw Exception("Operasi poster tidak berhasil")
    }
}

@Composable
fun AdminPosterTools(
    animeId: String,
    api: AdminOtherApiService,
    onChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(animeId) { mutableStateOf(false) }
    var feedback by remember(animeId) { mutableStateOf<String?>(null) }
    var confirmRemove by remember(animeId) { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && !busy) {
            scope.launch {
                busy = true
                feedback = null
                try {
                    withContext(Dispatchers.IO) {
                        val type = context.contentResolver.getType(uri)
                            ?: throw Exception("Jenis file tidak diketahui")

                        val extension = when (type) {
                            "image/jpeg" -> "jpg"
                            "image/png" -> "png"
                            "image/webp" -> "webp"
                            else -> throw Exception(
                                "Hanya JPG, PNG, dan WebP yang diizinkan"
                            )
                        }

                        val data = context.contentResolver
                            .openInputStream(uri)
                            ?.use { stream ->
                                val output = ByteArrayOutputStream()
                                val buffer = ByteArray(8192)
                                val maxSize = 5 * 1024 * 1024
                                while (true) {
                                    val read = stream.read(buffer)
                                    if (read < 0) break
                                    if (output.size() + read > maxSize) {
                                        throw Exception(
                                            "Poster maksimal 5 MB"
                                        )
                                    }
                                    output.write(buffer, 0, read)
                                }
                                output.toByteArray()
                            }
                            ?: throw Exception("File tidak dapat dibaca")

                        if (data.isEmpty()) {
                            throw Exception("File gambar kosong")
                        }

                        val body = data.toRequestBody(type.toMediaType())
                        val part = MultipartBody.Part.createFormData(
                            "poster",
                            "poster.$extension",
                            body
                        )

                        checkPosterResponse(
                            api.uploadPoster(animeId, part)
                        )
                    }
                    feedback = "Poster berhasil diunggah"
                    onChanged()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    feedback = "Upload gagal: ${e.message}"
                } finally {
                    busy = false
                }
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = {
                if (!busy) confirmRemove = false
            },
            title = { Text("Hapus poster?") },
            text = { Text("Poster anime ini akan dihapus.") },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        confirmRemove = false
                        scope.launch {
                            busy = true
                            feedback = null
                            try {
                                withContext(Dispatchers.IO) {
                                    checkPosterResponse(
                                        api.removePoster(animeId)
                                    )
                                }
                                feedback = "Poster berhasil dihapus"
                                onChanged()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                feedback = "Gagal menghapus: ${e.message}"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = !busy,
                onClick = { picker.launch("image/*") }
            ) {
                Text(if (busy) "Memproses..." else "Upload / Ganti Poster")
            }
            TextButton(
                enabled = !busy,
                onClick = { confirmRemove = true }
            ) {
                Text("Hapus Poster")
            }
        }
        feedback?.let {
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }
}