package com.example.kurireview.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.WatchlistItem
import com.example.kurireview.data.model.WatchStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun makeWatchlistPdf(
    items: List<WatchlistItem>
): PdfDocument {
    require(items.isNotEmpty()) { "Watchlist masih kosong" }

    val document = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(55, 25, 100)
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 11f
    }

    val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.DKGRAY
        textSize = 9f
    }

    var pageNumber = 0
    var page: PdfDocument.Page? = null
    var y = 0f

    fun newPage() {
        page?.let { document.finishPage(it) }
        pageNumber++

        page = document.startPage(
            PdfDocument.PageInfo.Builder(
                pageWidth,
                pageHeight,
                pageNumber
            ).create()
        )

        val canvas = requireNotNull(page).canvas

        canvas.drawText("KuriReview", margin, 57f, titlePaint)

        val dateText = SimpleDateFormat(
            "dd MMMM yyyy HH:mm",
            Locale("id", "ID")
        ).format(Date())

        canvas.drawText(
            "Ekspor Watchlist | $dateText",
            margin,
            80f,
            smallPaint
        )

        canvas.drawLine(
            margin,
            95f,
            pageWidth - margin,
            95f,
            smallPaint
        )

        y = 125f
    }

    fun trimText(value: String, paint: Paint): String {
        val maxWidth = pageWidth - margin * 2
        if (paint.measureText(value) <= maxWidth) return value

        var result = value
        while (
            result.isNotEmpty() &&
            paint.measureText("$result...") > maxWidth
        ) {
            result = result.dropLast(1)
        }

        return "$result..."
    }

    try {
        newPage()

        items.forEachIndexed { index, item ->
            if (y + 65f > pageHeight - margin) {
                newPage()
            }

            val canvas = requireNotNull(page).canvas

            val title = item.animeTitle
                ?.ifBlank { "Anime ${item.animeId}" }
                ?: "Anime ${item.animeId}"

            val genre = item.genreName
                ?.ifBlank { "-" } ?: "-"

            canvas.drawText(
                trimText("${index + 1}. $title", bodyPaint),
                margin,
                y,
                bodyPaint
            )

            y += 17f

            canvas.drawText(
                trimText("Genre: $genre", smallPaint),
                margin + 15f,
                y,
                smallPaint
            )

            y += 15f

            canvas.drawText(
                "Status: ${WatchStatus.label(item.watchStatus)}",
                margin + 15f,
                y,
                smallPaint
            )

            y += 31f
        }

        page?.let {
            document.finishPage(it)
            page = null
        }

        return document
    } catch (e: Exception) {
        document.close()
        throw e
    }
}

@Composable
fun WatchlistPdfTools(
    items: List<WatchlistItem>,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    var feedback by remember { mutableStateOf<String?>(null) }

    val savePdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri == null) {
            feedback = "Penyimpanan PDF dibatalkan."
        } else {
            var document: PdfDocument? = null

            try {
                document = makeWatchlistPdf(items)

                context.contentResolver.openOutputStream(uri, "w")
                    ?.use { output ->
                        document.writeTo(output)
                    }
                    ?: error("Tidak dapat membuka lokasi penyimpanan")

                feedback = "PDF berhasil disimpan."
            } catch (e: Exception) {
                feedback = "Gagal menyimpan PDF: ${e.message}"
            } finally {
                document?.close()
            }
        }
    }

    val openPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) {
            feedback = "Pemilihan PDF dibatalkan."
        } else {
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                context.startActivity(intent)
                feedback = "PDF dibuka."
            } catch (_: ActivityNotFoundException) {
                feedback = "Tidak ada aplikasi pembaca PDF."
            } catch (e: Exception) {
                feedback = "Tidak dapat membuka PDF: ${e.message}"
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = {
                if (items.isEmpty()) {
                    feedback = "Watchlist kosong, tidak ada data untuk diekspor."
                } else {
                    feedback = null
                    savePdf.launch(
                        "KuriReview_Watchlist_${
                            SimpleDateFormat(
                                "yyyyMMdd_HHmm",
                                Locale.US
                            ).format(Date())
                        }.pdf"
                    )
                }
            },
            enabled = enabled && items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ekspor Watchlist ke PDF")
        }

        OutlinedButton(
            onClick = {
                feedback = null
                openPdf.launch(arrayOf("application/pdf"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buka / Baca PDF")
        }

        feedback?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}