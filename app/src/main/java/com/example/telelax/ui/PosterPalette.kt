package com.example.telelax.ui

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class PosterPalette(
    val dominant: Color,
    val accent: Color,
)

@Composable
fun rememberPosterPalette(
    imageUrl: String?,
    fallback: List<Color>,
): PosterPalette {
    val context = LocalContext.current
    var palette by remember { mutableStateOf(fallbackPalette(fallback)) }

    LaunchedEffect(imageUrl) {
        val url = imageUrl?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect

        val request = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        val drawable = (Coil.imageLoader(context).execute(request) as? SuccessResult)?.drawable
        val bitmap = (drawable as? BitmapDrawable)?.bitmap
        bitmap?.let { palette = paletteFromBitmap(it) }
    }

    return palette
}

private fun fallbackPalette(fallback: List<Color>): PosterPalette = PosterPalette(
    dominant = fallback.getOrNull(0) ?: Color(0xFF1A1A1A),
    accent = fallback.getOrNull(1) ?: Color(0xFF444444),
)

private fun paletteFromBitmap(bitmap: Bitmap): PosterPalette {
    val step = maxOf(1, minOf(bitmap.width, bitmap.height) / 48)
    var redSum = 0L
    var greenSum = 0L
    var blueSum = 0L
    var samples = 0
    val buckets = HashMap<Int, ColorBucket>()

    for (y in 0 until bitmap.height step step) {
        for (x in 0 until bitmap.width step step) {
            val pixel = bitmap.getPixel(x, y)
            if (AndroidColor.alpha(pixel) < 160) continue

            val red = AndroidColor.red(pixel)
            val green = AndroidColor.green(pixel)
            val blue = AndroidColor.blue(pixel)

            redSum += red.toLong()
            greenSum += green.toLong()
            blueSum += blue.toLong()
            samples++

            val brightest = maxOf(red, green, blue)
            val darkest = minOf(red, green, blue)
            val saturation = brightest - darkest
            val brightness = (red + green + blue) / 3

            if (saturation < 18 || brightness < 35 || brightness > 225) continue

            val key = ((red / 24) shl 16) or ((green / 24) shl 8) or (blue / 24)
            val bucket = buckets.getOrPut(key) { ColorBucket() }
            bucket.count++
            bucket.red += red.toLong()
            bucket.green += green.toLong()
            bucket.blue += blue.toLong()
            bucket.score += saturation.toLong() *
                maxOf(20L, 255L - abs(brightness - 150).toLong())
        }
    }

    if (samples == 0) return PosterPalette(Color(0xFF1A1A1A), Color(0xFFFF3B30))

    val dominant = rgb(
        red = (redSum / samples).toInt(),
        green = (greenSum / samples).toInt(),
        blue = (blueSum / samples).toInt(),
    )
    val accentBucket = buckets.values.maxByOrNull { it.score }
    val accent = if (accentBucket == null || accentBucket.count == 0) {
        intensify(dominant)
    } else {
        rgb(
            red = (accentBucket.red / accentBucket.count).toInt(),
            green = (accentBucket.green / accentBucket.count).toInt(),
            blue = (accentBucket.blue / accentBucket.count).toInt(),
        ).let(::intensify)
    }

    return PosterPalette(dominant = dominant, accent = accent)
}

private class ColorBucket {
    var count: Int = 0
    var red: Long = 0
    var green: Long = 0
    var blue: Long = 0
    var score: Long = 0
}

private fun rgb(red: Int, green: Int, blue: Int): Color = Color(
    red = red.coerceIn(0, 255) / 255f,
    green = green.coerceIn(0, 255) / 255f,
    blue = blue.coerceIn(0, 255) / 255f,
)

private fun intensify(color: Color): Color {
    val brightest = max(color.red, max(color.green, color.blue))
    if (brightest <= 0.01f) return Color(0xFFFF3B30)
    return Color(
        red = (color.red / brightest).coerceIn(0f, 1f),
        green = (color.green / brightest).coerceIn(0f, 1f),
        blue = (color.blue / brightest).coerceIn(0f, 1f),
    )
}
