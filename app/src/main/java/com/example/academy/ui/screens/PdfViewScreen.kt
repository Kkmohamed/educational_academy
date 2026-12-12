package com.example.academy.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.academy.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private sealed interface PdfState {
    object Loading : PdfState
    data class Error(val message: String) : PdfState
    data class Ready(val file: File) : PdfState
}

/** روابط Google Drive العادية بتتحول لرابط تحميل مباشر. */
private fun directPdfUrl(url: String): String {
    val m = Regex("drive\\.google\\.com/file/d/([A-Za-z0-9_-]+)").find(url)
        ?: Regex("drive\\.google\\.com/(?:open|uc)\\?(?:.*&)?id=([A-Za-z0-9_-]+)").find(url)
    return if (m != null) "https://drive.google.com/uc?export=download&id=${m.groupValues[1]}" else url
}

private suspend fun downloadPdf(context: Context, url: String): PdfState =
    withContext(Dispatchers.IO) {
        try {
            val direct = directPdfUrl(url)
            val target = File(context.cacheDir, "pdf_${direct.hashCode()}.pdf")
            if (!target.exists() || target.length() == 0L) {
                val conn = URL(direct).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                conn.instanceFollowRedirects = true
                conn.connect()
                if (conn.responseCode !in 200..299) {
                    return@withContext PdfState.Error("Could not download the file (code ${conn.responseCode}).")
                }
                val tmp = File(context.cacheDir, target.name + ".tmp")
                conn.inputStream.use { input -> tmp.outputStream().use { out -> input.copyTo(out) } }
                tmp.renameTo(target)
            }
            val head = ByteArray(4)
            target.inputStream().use { it.read(head) }
            if (head.decodeToString() != "%PDF") {
                target.delete()
                return@withContext PdfState.Error("This link is not a direct PDF file.")
            }
            PdfState.Ready(target)
        } catch (e: Exception) {
            PdfState.Error("Could not load the PDF. Check your internet connection.")
        }
    }

/** الـ PDF بيتحمّل ويتعرض جوه التطبيق صفحة صفحة. */
@Composable
fun PdfViewerScreen(
    title: String,
    url: String,
    onBack: () -> Unit = {}
) {
    SecureWindow()
    val context = LocalContext.current
    val state by produceState<PdfState>(PdfState.Loading, url) {
        value = downloadPdf(context, url)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title, "LESSON PDF", onBack)
        when (val s = state) {
            is PdfState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is PdfState.Error -> EmptyNote(s.message)
            is PdfState.Ready -> PdfPages(s.file)
        }
    }
}
@Composable
private fun PdfPages(file: File) {
    val renderer = remember(file) {
        runCatching {
            PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY))
        }.getOrNull()
    }
    DisposableEffect(renderer) {
        onDispose { runCatching { renderer?.close() } }
    }
    if (renderer == null) {
        EmptyNote("Could not open this PDF.")
        return
    }

    val mutex = remember { Mutex() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }.coerceIn(300, 1400)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(renderer.pageCount) { index ->
                val bitmap by produceState<ImageBitmap?>(null, index, widthPx) {
                    value = withContext(Dispatchers.IO) {
                        mutex.withLock {
                            try {
                                val page = renderer.openPage(index)
                                try {
                                    val h = (widthPx.toFloat() / page.width * page.height)
                                        .toInt().coerceAtLeast(1)
                                    val b = Bitmap.createBitmap(widthPx, h, Bitmap.Config.ARGB_8888)
                                    b.eraseColor(android.graphics.Color.WHITE)
                                    page.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    b.asImageBitmap()
                                } finally {
                                    page.close()
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }
                }
                val bmp = bitmap
                if (bmp == null) {
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(0.707f).background(Color.White),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                } else {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Page ${index + 1}",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        }
    }
}
