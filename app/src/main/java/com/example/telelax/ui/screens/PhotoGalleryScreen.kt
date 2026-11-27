package com.example.telelax.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.app.DownloadManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlin.math.hypot

@Composable
fun PhotoGalleryScreen(
    images: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (images.isEmpty()) return

    val context = LocalContext.current
    val safeInitial = initialIndex.coerceIn(images.indices)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { images.size })
    val currentUrl = images[pagerState.currentPage.coerceIn(images.indices)].toOriginalImageUrl()

    fun startDownload() {
        val error = downloadPhoto(context, currentUrl)
        val message = error?.let { "Couldn't start download: $it" } ?: "Downloading photo"
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startDownload()
        } else {
            Toast.makeText(context, "Storage permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestDownload() {
        val needsPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        startDownload()
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            ZoomableImage(
                url = images[page].toOriginalImageUrl(),
                contentDescription = "Photo ${page + 1} of ${images.size}",
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.88f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close gallery",
                    tint = Color.White,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${pagerState.currentPage + 1} / ${images.size}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { requestDownload() }) {
                Text("Save", color = Color.White)
            }
        }

        Text(
            text = "Swipe to browse · Pinch to zoom · Double-tap to reset",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ZoomableImage(url: String, contentDescription: String) {
    var scale by remember(url) { mutableFloatStateOf(1f) }
    var offset by remember(url) { mutableStateOf(Offset.Zero) }
    var bounds by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { bounds = it }
            .pointerInput(url) {
                fun applyGesture(pan: Offset, zoom: Float) {
                    val nextScale = (scale * zoom).coerceIn(1f, 5f)
                    val maxX = bounds.width * (nextScale - 1f) / 2f
                    val maxY = bounds.height * (nextScale - 1f) / 2f
                    scale = nextScale
                    offset = Offset(
                        x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                        y = (offset.y + pan.y).coerceIn(-maxY, maxY),
                    )
                }

                awaitEachGesture {
                    var previousCentroid = Offset.Zero
                    var previousDistance = 0f
                    var initialized = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        val currentCentroid = centroidOf(pressed.map { it.position })
                        if (!initialized) {
                            previousCentroid = currentCentroid
                            previousDistance = if (pressed.size >= 2) {
                                pointerDistance(pressed[0].position, pressed[1].position)
                            } else {
                                0f
                            }
                            initialized = true
                            continue
                        }

                        when {
                            pressed.size >= 2 -> {
                                val currentDistance = pointerDistance(
                                    pressed[0].position,
                                    pressed[1].position,
                                )
                                if (previousDistance > 0f) {
                                    pressed.consumeAll()
                                    applyGesture(
                                        pan = currentCentroid - previousCentroid,
                                        zoom = currentDistance / previousDistance,
                                    )
                                }
                                previousCentroid = currentCentroid
                                previousDistance = currentDistance
                            }
                            scale > 1f -> {
                                pressed.consumeAll()
                                applyGesture(pan = currentCentroid - previousCentroid, zoom = 1f)
                                previousCentroid = currentCentroid
                                previousDistance = 0f
                            }
                            else -> {
                                // Leave single-finger drags unconsumed so HorizontalPager can swipe.
                                previousCentroid = currentCentroid
                                previousDistance = 0f
                            }
                        }
                    }
                }
            }
            .pointerInput(url) {
                detectTapGestures(onDoubleTap = {
                    scale = 1f
                    offset = Offset.Zero
                })
            },
    ) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y,
                ),
        )
    }
}

private fun List<PointerInputChange>.consumeAll() {
    forEach { it.consume() }
}

private fun centroidOf(points: List<Offset>): Offset {
    var x = 0f
    var y = 0f
    points.forEach {
        x += it.x
        y += it.y
    }
    return Offset(x / points.size, y / points.size)
}

private fun pointerDistance(first: Offset, second: Offset): Float =
    hypot(first.x - second.x, first.y - second.y)

private fun downloadPhoto(context: Context, rawUrl: String): String? {
    val url = rawUrl.toOriginalImageUrl()
    return try {
        val fileName = imageFileName(url)
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle("TeleLax photo")
            .setDescription("Saving full-size photo")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        try {
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        } catch (_: IllegalStateException) {
            request.setDestinationInExternalFilesDir(
                context,
                Environment.DIRECTORY_DOWNLOADS,
                fileName,
            )
        }

        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: return "Download manager unavailable"
        manager.enqueue(request)
        null
    } catch (error: Exception) {
        error.localizedMessage?.takeIf { it.isNotBlank() } ?: "unknown error"
    }
}

private fun imageFileName(url: String): String {
    val segment = Uri.parse(url).lastPathSegment.orEmpty().substringAfterLast('/')
    val base = segment.ifBlank { "telelax_photo_${System.currentTimeMillis()}" }
    val safe = base.replace(Regex("[^A-Za-z0-9._-]"), "_")
    return if (safe.contains('.')) safe else "$safe.jpg"
}

private fun String.toOriginalImageUrl(): String {
    val marker = "/t/p/"
    val prefixEnd = indexOf(marker)
    if (prefixEnd < 0) return this
    val sizeStart = prefixEnd + marker.length
    val sizeEnd = indexOf('/', sizeStart)
    if (sizeEnd < 0) return this
    return substring(0, sizeStart) + "original" + substring(sizeEnd)
}
