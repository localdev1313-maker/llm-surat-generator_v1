package com.pussiber.suratgenerator.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.pussiber.suratgenerator.ui.components.DraftingDeskBackground
import com.pussiber.suratgenerator.ui.components.StudioBadgeTone
import com.pussiber.suratgenerator.ui.components.StudioPillBadge
import com.pussiber.suratgenerator.ui.theme.StudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val MIME_PDF = "application/pdf"
private const val MIME_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewPdfScreen(
    pdfUrl: String,
    perihal: String,
    authHeader: String? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val studio = StudioTheme.colors

    var pdfBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var localPdfFile by remember { mutableStateOf<File?>(null) }
    var localDocxFile by remember { mutableStateOf<File?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isDownloadingPdf by remember { mutableStateOf(false) }
    var isDownloadingDocx by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var showShareMenu by remember { mutableStateOf(false) }

    val docxUrl = remember(pdfUrl) { deriveDocxUrl(pdfUrl) }
    val safeBaseName = remember(perihal) { buildSafeFilenameBase(perihal) }

    LaunchedEffect(pdfUrl) {
        isLoading = true
        errorMessage = null
        localDocxFile = null
        try {
            val file = withContext(Dispatchers.IO) {
                downloadFileToCache(context, pdfUrl, authHeader, prefix = "preview_document_", ext = ".pdf", expectedMimeHint = "pdf")
            }
            localPdfFile = file
            val bitmaps = withContext(Dispatchers.IO) {
                renderPdfToBitmaps(file)
            }
            pdfBitmaps = bitmaps
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            errorMessage = "Gagal memuat PDF: ${e.message}"
        }
    }

    suspend fun ensureDocxFile(): File {
        localDocxFile?.takeIf { it.exists() }?.let { return it }
        val file = withContext(Dispatchers.IO) {
            downloadFileToCache(context, docxUrl, authHeader, prefix = "preview_docx_", ext = ".docx", expectedMimeHint = "docx")
        }
        localDocxFile = file
        return file
    }

    Scaffold(
        containerColor = studio.deskBg,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = perihal.ifBlank { "Pratinjau Naskah Dinas" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (pdfBitmaps.isNotEmpty()) {
                                    Text(
                                        text = "${pdfBitmaps.size} halaman · ${(zoomScale * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                            }
                        },
                        actions = {
                            if (zoomScale > 1.05f) {
                                IconButton(onClick = { zoomScale = 1f }) {
                                    Icon(Icons.Default.ZoomOutMap, contentDescription = "Reset Zoom")
                                }
                            }
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Naskah")
                            }
                            Box {
                                IconButton(onClick = { showShareMenu = true }) {
                                    Icon(Icons.Default.Share, contentDescription = "Bagikan PDF atau DOCX")
                                }
                                DropdownMenu(
                                    expanded = showShareMenu,
                                    onDismissRequest = { showShareMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Bagikan PDF") },
                                        leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            localPdfFile?.let { file ->
                                                shareDocumentFile(context, file, MIME_PDF, perihal, "Bagikan Naskah Dinas PDF")
                                            } ?: Toast.makeText(context, "PDF sedang diunduh...", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Bagikan DOCX (Word)") },
                                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            scope.launch {
                                                isDownloadingDocx = true
                                                try {
                                                    val docxFile = ensureDocxFile()
                                                    shareDocumentFile(context, docxFile, MIME_DOCX, perihal, "Bagikan Naskah Dinas DOCX")
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Gagal mengunduh DOCX: ${e.message}", Toast.LENGTH_LONG).show()
                                                } finally {
                                                    isDownloadingDocx = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                            IconButton(onClick = {
                                localPdfFile?.let { file ->
                                    openDocumentWithExternalApp(context, file, MIME_PDF, "Buka Dokumen PDF")
                                } ?: run {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pdfUrl)))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Tidak ada aplikasi untuk membuka tautan ini", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Buka di App Eksternal")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    HorizontalDivider(color = studio.border, thickness = 1.dp)
                }
            }
        },
        bottomBar = {
            if (!isLoading && errorMessage == null) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = studio.border, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val pdf = localPdfFile ?: return@OutlinedButton
                                    scope.launch {
                                        isDownloadingPdf = true
                                        try {
                                            val savedName = withContext(Dispatchers.IO) {
                                                saveFileToDownloads(context, pdf, "$safeBaseName.pdf", MIME_PDF)
                                            }
                                            Toast.makeText(context, "Tersimpan di Download: $savedName", Toast.LENGTH_LONG).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Gagal menyimpan PDF: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            isDownloadingPdf = false
                                        }
                                    }
                                },
                                enabled = !isDownloadingPdf && localPdfFile != null,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, studio.borderStrong),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                if (isDownloadingPdf) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Menyimpan...")
                                } else {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Unduh PDF", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        isDownloadingDocx = true
                                        try {
                                            val docxFile = ensureDocxFile()
                                            val savedName = withContext(Dispatchers.IO) {
                                                saveFileToDownloads(context, docxFile, "$safeBaseName.docx", MIME_DOCX)
                                            }
                                            Toast.makeText(context, "Tersimpan di Download: $savedName", Toast.LENGTH_LONG).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Gagal mengunduh DOCX: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            isDownloadingDocx = false
                                        }
                                    }
                                },
                                enabled = !isDownloadingDocx,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                if (isDownloadingDocx) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mengunduh...")
                                } else {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Unduh DOCX", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        DraftingDeskBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, studio.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text("Mengunduh & merender dokumen PDF...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, studio.dangerBorder),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = studio.danger, modifier = Modifier.size(32.dp))
                            Text(errorMessage ?: "", color = studio.danger, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pdfUrl)))
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Tidak ada aplikasi browser pada perangkat ini", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Buka PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(docxUrl)))
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Tidak ada aplikasi browser pada perangkat ini", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Buka DOCX")
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                zoomScale = (zoomScale * zoom).coerceIn(1f, 3f)
                            }
                        }
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = zoomScale,
                                scaleY = zoomScale
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(pdfBitmaps) { idx, bitmap ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StudioPillBadge(
                                    text = "Halaman ${idx + 1} / ${pdfBitmaps.size}",
                                    tone = StudioBadgeTone.NEUTRAL,
                                    mono = true
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = RoundedCornerShape(4.dp),
                                            ambientColor = Color(0x2214191F),
                                            spotColor = Color(0x2814191F)
                                        )
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFD5DCE4), RoundedCornerShape(4.dp))
                                ) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Halaman PDF ${idx + 1}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun deriveDocxUrl(pdfUrl: String): String {
    val parts = pdfUrl.split("?", limit = 2)
    val base = parts[0]
    val query = if (parts.size > 1) "?${parts[1]}" else ""
    val docxBase = when {
        base.endsWith(".docx", ignoreCase = true) -> base
        base.endsWith(".pdf", ignoreCase = true) -> base.dropLast(4) + ".docx"
        else -> "$base.docx"
    }
    return docxBase + query
}

private fun buildSafeFilenameBase(perihal: String): String {
    val cleaned = perihal
        .trim()
        .replace(Regex("""[^a-zA-Z0-9\s_-]"""), "")
        .replace(Regex("""\s+"""), "_")
        .take(42)
        .trim('_')
    return if (cleaned.isNotBlank()) "Naskah_$cleaned" else "Naskah_Dinas_${System.currentTimeMillis()}"
}

private fun downloadFileToCache(
    context: Context,
    urlString: String,
    authHeader: String?,
    prefix: String,
    ext: String,
    expectedMimeHint: String
): File {
    context.cacheDir.listFiles { f -> f.name.startsWith(prefix) }?.forEach { it.delete() }

    val connection = URL(urlString).openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        if (!authHeader.isNullOrBlank()) {
            connection.setRequestProperty("Authorization", authHeader)
        }
        connection.connect()

        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            throw IOException("Server merespons HTTP $code — berkas ${expectedMimeHint.uppercase()} belum tersedia.")
        }
        val contentType = connection.contentType
        if (contentType != null && contentType.substringBefore(';').trim().equals("text/html", ignoreCase = true)) {
            throw IOException("Server mengembalikan halaman HTML, bukan berkas ${expectedMimeHint.uppercase()}.")
        }

        val file = File(context.cacheDir, "${prefix}${System.currentTimeMillis()}$ext")
        try {
            connection.inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            return file
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    } finally {
        connection.disconnect()
    }
}

private fun saveFileToDownloads(context: Context, sourceFile: File, displayName: String, mimeType: String): String {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, displayName)
        put(MediaStore.Downloads.MIME_TYPE, mimeType)
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        ?: throw IOException("Tidak dapat membuat berkas di folder Download.")
    try {
        resolver.openOutputStream(uri)?.use { out ->
            sourceFile.inputStream().use { input -> input.copyTo(out) }
        } ?: throw IOException("Gagal membuka stream penyimpanan Download.")
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return displayName
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        throw e
    }
}

private fun renderPdfToBitmaps(pdfFile: File): List<Bitmap> {
    val bitmaps = mutableListOf<Bitmap>()
    val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
    try {
        val renderer = PdfRenderer(fileDescriptor)
        try {
            for (i in 0 until renderer.pageCount) {
                val page = renderer.openPage(i)
                try {
                    val longestSide = maxOf(page.width, page.height)
                    val scale = minOf(2f, MAX_RENDER_DIMENSION.toFloat() / longestSide)
                    val bitmapWidth = (page.width * scale).toInt().coerceAtLeast(1)
                    val bitmapHeight = (page.height * scale).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmaps.add(bitmap)
                } finally {
                    page.close()
                }
            }
        } finally {
            renderer.close()
        }
    } finally {
        fileDescriptor.close()
    }
    return bitmaps
}

private const val MAX_RENDER_DIMENSION = 2048

private fun shareDocumentFile(context: Context, file: File, mimeType: String, perihal: String, chooserTitle: String) {
    try {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, perihal)
            type = mimeType
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membagikan: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun openDocumentWithExternalApp(context: Context, file: File, mimeType: String, chooserTitle: String) {
    try {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membuka berkas: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
