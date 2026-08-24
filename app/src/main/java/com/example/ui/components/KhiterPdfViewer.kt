package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Book
import com.example.ui.theme.KhiterGold
import com.example.util.PdfManager
import java.io.File

@Composable
fun KhiterPdfViewer(
    book: Book,
    currentPageIndex: Int,
    onPageCountReady: (Int) -> Unit,
    onPageChanged: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    useAndroidPdfView: Boolean = true
) {
    val context = LocalContext.current
    var pdfFile by remember(book.id) { mutableStateOf<File?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(book.id) {
        isLoading = true
        var file: File? = null
        if (book.pdfUrl.isNotBlank() && book.pdfUrl.startsWith("/")) {
            val localFile = File(book.pdfUrl)
            if (localFile.exists()) {
                file = localFile
            }
        }
        if (file == null) {
            file = PdfManager.createSamplePdfFile(context, book)
        }
        pdfFile = file
        val count = PdfManager.getPdfPageCount(file)
        onPageCountReady(count)
        isLoading = false
    }

    LaunchedEffect(pdfFile, currentPageIndex) {
        pdfFile?.let { file ->
            val bmp = PdfManager.renderPdfPageToBitmap(file, currentPageIndex)
            pageBitmap = bmp
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E2433)),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = KhiterGold)
        } else {
            val file = pdfFile
            if (file != null) {
                if (useAndroidPdfView) {
                    AndroidView(
                        factory = { ctx ->
                            try {
                                com.github.barteksc.pdfviewer.PDFView(ctx, null).apply {
                                    fromFile(file)
                                        .defaultPage(currentPageIndex)
                                        .enableSwipe(true)
                                        .swipeHorizontal(false)
                                        .enableDoubletap(true)
                                        .onPageChange { page, count ->
                                            onPageChanged(page, count)
                                        }
                                        .load()
                                }
                            } catch (e: Throwable) {
                                android.view.View(ctx)
                            }
                        },
                        update = { pdfView ->
                            if (pdfView is com.github.barteksc.pdfviewer.PDFView) {
                                try {
                                    if (pdfView.currentPage != currentPageIndex) {
                                        pdfView.jumpTo(currentPageIndex, true)
                                    }
                                } catch (ignored: Exception) {}
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Compose native pinch-to-zoom renderer
                    pageBitmap?.let { bmp ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(1f, 4f)
                                        if (scale == 1f) {
                                            offsetX = 0f
                                            offsetY = 0f
                                        } else {
                                            offsetX += pan.x
                                            offsetY += pan.y
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "PDF Page ${currentPageIndex + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offsetX,
                                        translationY = offsetY
                                    )
                            )
                        }
                    } ?: CircularProgressIndicator(color = KhiterGold)
                }
            } else {
                Text("Unable to load PDF document", color = Color.White)
            }
        }
    }
}
