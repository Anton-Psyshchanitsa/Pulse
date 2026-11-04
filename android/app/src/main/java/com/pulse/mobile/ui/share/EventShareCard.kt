package com.pulse.mobile.ui.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextUtils
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1440
private const val SHARE_CARD_MAX_AGE_MS = 24 * 60 * 60 * 1000L

/**
 * Renders an offline event summary into app cache and shares it through a
 * temporary, read-only content URI. Old cards are retained briefly so target
 * apps can finish reading them after the Sharesheet closes.
 */
fun shareEventSummary(context: Context, event: PulseEvent) {
    val cacheDirectory = File(context.cacheDir, "event-share-cards")
    if (!cacheDirectory.exists() && !cacheDirectory.mkdirs()) {
        throw IOException("Could not create event share-card cache")
    }
    removeExpiredCards(cacheDirectory)

    val imageFile = File.createTempFile("event-${event.id}-", ".png", cacheDirectory)
    var shared = false
    try {
        renderEventCard(context, event, imageFile)
        val imageUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        val date = reportedAt(event.timestamp.toEpochMilli(), context)
        val text = context.getString(
            R.string.share_event_text,
            event.title,
            event.country.ifBlank { context.getString(R.string.value_unavailable) },
            severityLabel(context, event.severity),
            date
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, text)
            clipData = ClipData.newUri(context.contentResolver, "Pulse event summary", imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, context.getString(R.string.share_event))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
        shared = true
    } finally {
        if (!shared) imageFile.delete()
    }
}

private fun removeExpiredCards(directory: File) {
    val cutoff = System.currentTimeMillis() - SHARE_CARD_MAX_AGE_MS
    directory.listFiles()
        ?.filter { it.isFile && it.lastModified() < cutoff }
        ?.forEach { it.delete() }
}

private fun renderEventCard(context: Context, event: PulseEvent, output: File) {
    val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
    try {
        val canvas = Canvas(bitmap)
        val accent = severityColor(event.severity)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        paint.shader = LinearGradient(
            0f,
            0f,
            CARD_WIDTH.toFloat(),
            CARD_HEIGHT.toFloat(),
            intArrayOf(0xFF0A1420.toInt(), 0xFF111A2B.toInt(), 0xFF080D16.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = 0x1FFFFFFF
        canvas.drawCircle(955f, 170f, 200f, paint)
        canvas.drawCircle(955f, 170f, 145f, paint)
        paint.style = Paint.Style.FILL

        paint.color = accent
        canvas.drawCircle(105f, 103f, 13f, paint)
        paint.color = 0xFFEAF0F8.toInt()
        paint.textSize = 42f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        canvas.drawText("PULSE", 137f, 118f, paint)
        paint.color = 0xFF9AA9B8.toInt()
        paint.textSize = 21f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText(context.getString(R.string.header_subtitle), 137f, 150f, paint)

        val type = eventTypeLabel(context, event.type)
        val severity = severityLabel(context, event.severity)
        paint.textSize = 23f
        paint.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
        val pillText = "$type  ·  $severity"
        val pillWidth = (paint.measureText(pillText) + 52f).coerceAtMost(888f)
        paint.color = 0x263FFFFF
        canvas.drawRoundRect(RectF(96f, 218f, 96f + pillWidth, 274f), 28f, 28f, paint)
        paint.color = accent
        canvas.drawRoundRect(RectF(96f, 218f, 102f, 274f), 3f, 3f, paint)
        paint.color = accent
        canvas.drawText(
            TextUtils.ellipsize(pillText, paint, 820f, TextUtils.TruncateAt.END).toString(),
            124f,
            254f,
            paint
        )

        paint.color = 0xFFF3F6FB.toInt()
        paint.textSize = 66f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        val titleLines = wrapText(event.title.ifBlank { context.getString(R.string.value_unavailable) }, paint, 888f, 4)
        var baseline = 368f
        titleLines.forEach { line ->
            canvas.drawText(line, 96f, baseline, paint)
            baseline += 80f
        }

        val description = event.description
            .takeIf { it.isNotBlank() && it != event.title }
        if (description != null) {
            paint.color = 0xFFB8C3D2.toInt()
            paint.textSize = 31f
            paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            baseline += 34f
            wrapText(description, paint, 888f, 4).forEach { line ->
                canvas.drawText(line, 96f, baseline, paint)
                baseline += 43f
            }
        }

        val panelTop = 1000f
        paint.color = 0xB8142030.toInt()
        canvas.drawRoundRect(RectF(72f, panelTop, 1008f, 1380f), 28f, 28f, paint)
        paint.color = 0x334A5A70
        canvas.drawRoundRect(RectF(72f, panelTop, 1008f, 1380f), 28f, 28f, paint.apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
        })
        paint.style = Paint.Style.FILL
        paint.color = 0xFF8F9EB1.toInt()
        paint.textSize = 21f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        canvas.drawText(
            context.getString(R.string.detail_location).uppercase(locale),
            112f,
            1054f,
            paint
        )
        canvas.drawText(
            context.getString(R.string.detail_time).uppercase(locale),
            112f,
            1160f,
            paint
        )
        canvas.drawText(
            context.getString(R.string.detail_source).uppercase(locale),
            112f,
            1266f,
            paint
        )

        paint.color = 0xFFEAF0F8.toInt()
        paint.textSize = 30f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val location = listOf(event.country, event.region)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" · ")
            .ifBlank { context.getString(R.string.value_unavailable) }
        canvas.drawText(singleLine(location, paint, 850f), 112f, 1094f, paint)
        canvas.drawText(reportedAt(event.timestamp.toEpochMilli(), context), 112f, 1200f, paint)
        canvas.drawText(
            singleLine(
                event.source.ifBlank { context.getString(R.string.value_unavailable) },
                paint,
                850f
            ),
            112f,
            1306f,
            paint
        )

        paint.color = 0xFF758499.toInt()
        paint.textSize = 19f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText(
            context.getString(R.string.coordinates, event.latitude, event.longitude),
            112f,
            1356f,
            paint
        )
        paint.color = accent
        canvas.drawRoundRect(RectF(72f, 1400f, 1008f, 1406f), 3f, 3f, paint)

        FileOutputStream(output).use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                throw IOException("Could not encode event share card")
            }
        }
    } finally {
        bitmap.recycle()
    }
}

private fun wrapText(text: String, paint: TextPaint, maxWidth: Float, maxLines: Int): List<String> {
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val lines = mutableListOf<String>()
    var current = ""
    var truncated = false
    for (word in words) {
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (paint.measureText(candidate) <= maxWidth) {
            current = candidate
            continue
        }
        if (current.isNotEmpty()) {
            lines += current
            current = ""
        }
        if (lines.size == maxLines) {
            truncated = true
            break
        }
        if (paint.measureText(word) > maxWidth) {
            lines += TextUtils.ellipsize(word, paint, maxWidth, TextUtils.TruncateAt.END).toString()
        } else {
            current = word
        }
        if (lines.size == maxLines && word != words.lastOrNull()) {
            truncated = true
            break
        }
    }
    if (current.isNotEmpty() && lines.size < maxLines) lines += current
    if (truncated && lines.isNotEmpty()) {
        lines[lines.lastIndex] = TextUtils.ellipsize(
            lines.last(),
            paint,
            maxWidth,
            TextUtils.TruncateAt.END
        ).toString()
    }
    return lines
}

private fun singleLine(text: String, paint: TextPaint, maxWidth: Float): String =
    TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString()

private fun reportedAt(timestamp: Long, context: Context): String {
    val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
    return SimpleDateFormat("dd MMM yyyy · HH:mm 'UTC'", locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(timestamp))
}

private fun eventTypeLabel(context: Context, type: EventType): String = context.getString(
    when (type) {
        EventType.CONFLICT -> R.string.type_conflict
        EventType.PROTEST -> R.string.type_protest
        EventType.EARTHQUAKE -> R.string.type_earthquake
        EventType.FIRE -> R.string.type_fire
        EventType.POLITICAL -> R.string.type_political
        EventType.ECONOMIC -> R.string.type_economic
        EventType.HUMANITARIAN -> R.string.type_humanitarian
        EventType.OTHER -> R.string.type_other
    }
)

private fun severityLabel(context: Context, severity: EventSeverity): String = context.getString(
    when (severity) {
        EventSeverity.LOW -> R.string.severity_low
        EventSeverity.MEDIUM -> R.string.severity_medium
        EventSeverity.HIGH -> R.string.severity_high
        EventSeverity.CRITICAL -> R.string.severity_critical
    }
)

private fun severityColor(severity: EventSeverity): Int = when (severity) {
    EventSeverity.LOW -> 0xFF71D7C0.toInt()
    EventSeverity.MEDIUM -> 0xFF75A9FF.toInt()
    EventSeverity.HIGH -> 0xFFF06464.toInt()
    EventSeverity.CRITICAL -> 0xFFB48BFF.toInt()
}
