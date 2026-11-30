package com.koalasa.enforma.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.koalasa.enforma.data.AppData
import com.koalasa.enforma.data.levelInfo
import java.io.File
import java.io.FileOutputStream

private fun drawWrappedText(
    canvas: Canvas,
    value: String,
    x: Float,
    startY: Float,
    maxWidth: Float,
    lineHeight: Float,
    paint: Paint,
) {
    var y = startY
    var line = StringBuilder()
    value.split(Regex("\\s+")).filter { it.isNotBlank() }.forEach { word ->
        val candidate = if (line.isEmpty()) word else "$line $word"
        if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            line = StringBuilder(word)
            y += lineHeight
        } else {
            if (line.isNotEmpty()) line.append(' ')
            line.append(word)
        }
    }
    if (line.isNotEmpty()) canvas.drawText(line.toString(), x, y, paint)
}

private fun shareBitmap(context: Context, bitmap: Bitmap, summary: String, fileName: String): Boolean {
    return try {
        val directory = File(context.cacheDir, "shared")
        if (!directory.exists() && !directory.mkdirs()) return false
        val imageFile = File(directory, fileName)
        FileOutputStream(imageFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, summary)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Compartir")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
        true
    } catch (e: Exception) {
        false
    }
}

object ShareManager {
    private const val WIDTH = 720f
    private const val HEIGHT = 1280f

    fun shareProgress(context: Context, data: AppData): Boolean {
        return try {
            val info = levelInfo(data.points)
            val sessionCount = data.sessions.size
            val minuteCount = totalMinutes(data.sessions)
            val streak = currentStreak(data.sessions)
            val streakLabel = if (streak == 1) "día" else "días"

            val bitmap = Bitmap.createBitmap(WIDTH.toInt(), HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val background = Paint(Paint.ANTI_ALIAS_FLAG)
            background.shader = LinearGradient(
                0f, 0f, 0f, HEIGHT,
                Color.parseColor("#33170F"),
                Color.parseColor("#C14324"),
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, WIDTH, HEIGHT, background)

            val panel = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22FFFFFF") }
            canvas.drawRoundRect(RectF(56f, 262f, 664f, 850f), 36f, 36f, panel)

            fun text(value: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                paint.textSize = size
                paint.color = color
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                canvas.drawText(value, x, y, paint)
            }

            val cream = Color.parseColor("#FFF3E4")
            val gold = Color.parseColor("#FFD08A")
            text("Mi progreso EnForma", WIDTH / 2f, 150f, 54f, Color.WHITE, true)
            text("Nivel ${info.level}", WIDTH / 2f, 372f, 78f, gold, true)
            text("${info.currentPoints} puntos", WIDTH / 2f, 438f, 38f, Color.WHITE)

            val barLeft = 96f
            val barRight = 624f
            val barTop = 486f
            val barBottom = 512f
            val barBackground = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#55FFFFFF") }
            canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barBottom), 13f, 13f, barBackground)
            val barFillEnd = barLeft + (barRight - barLeft) * info.progress.coerceIn(0f, 1f)
            if (barFillEnd > barLeft) {
                val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
                canvas.drawRoundRect(RectF(barLeft, barTop, barFillEnd, barBottom), 13f, 13f, barFill)
            }

            text("Sesiones totales: $sessionCount", WIDTH / 2f, 600f, 38f, Color.WHITE)
            text("Minutos totales: $minuteCount", WIDTH / 2f, 670f, 38f, Color.WHITE)
            text("Racha: $streak $streakLabel", WIDTH / 2f, 740f, 38f, Color.WHITE)
            text(
                "Faltan ${info.pointsToNext} puntos para el nivel ${info.level + 1}",
                WIDTH / 2f,
                812f,
                28f,
                cream,
            )
            text("Sigue entrenando", WIDTH / 2f, 1150f, 48f, Color.WHITE, true)

            val summary = "Mi progreso EnForma · Nivel ${info.level} · ${info.currentPoints} puntos · " +
                "$sessionCount sesiones · $minuteCount minutos · Racha de $streak $streakLabel. Sigue entrenando"
            shareBitmap(context, bitmap, summary, "enforma_progreso.png")
        } catch (e: Exception) {
            false
        }
    }

    fun shareWorkoutSummary(
        context: Context,
        routineName: String,
        elapsedSeconds: Int,
        calories: Double,
        completedExercises: Int,
        loggedSets: Int,
        effort: Int,
        mood: Int,
        note: String,
    ): Boolean {
        return try {
            val moodLabel = when (mood) {
                1 -> "Muy mal"
                2 -> "Mal"
                3 -> "Normal"
                4 -> "Bien"
                5 -> "Muy bien"
                else -> "Sin registrar"
            }
            val bitmap = Bitmap.createBitmap(WIDTH.toInt(), HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val background = Paint(Paint.ANTI_ALIAS_FLAG)
            background.shader = LinearGradient(
                0f, 0f, 0f, HEIGHT,
                Color.parseColor("#33170F"),
                Color.parseColor("#C14324"),
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, WIDTH, HEIGHT, background)

            val panel = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22FFFFFF") }
            canvas.drawRoundRect(RectF(56f, 210f, 664f, 1010f), 36f, 36f, panel)

            fun centered(value: String, y: Float, size: Float, color: Int, bold: Boolean = false) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                paint.textSize = size
                paint.color = color
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                canvas.drawText(value, WIDTH / 2f, y, paint)
            }

            val cream = Color.parseColor("#FFF3E4")
            val gold = Color.parseColor("#FFD08A")
            centered("Entrenamiento completado", 130f, 48f, Color.WHITE, true)
            centered(routineName, 196f, 40f, gold, true)
            centered("${formatClock(elapsedSeconds)} · ${formatCalories(calories)}", 286f, 38f, Color.WHITE)
            centered("$completedExercises ejercicios · $loggedSets series", 350f, 34f, cream)
            centered("Esfuerzo: $effort/10", 414f, 34f, cream)
            centered("Cómo me sentí: $moodLabel", 478f, 34f, cream)

            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            notePaint.textSize = 30f
            notePaint.color = Color.WHITE
            notePaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Nota de la sesión", 92f, 560f, notePaint)
            if (note.isBlank()) {
                canvas.drawText("Sin nota", 92f, 610f, notePaint)
            } else {
                drawWrappedText(canvas, note, 92f, 610f, 540f, 42f, notePaint)
            }

            centered("Sigue entrenando", 1130f, 48f, Color.WHITE, true)

            val summary = "Entrenamiento completado · $routineName · ${formatClock(elapsedSeconds)} · " +
                "$completedExercises ejercicios · $loggedSets series · Esfuerzo $effort/10 · $moodLabel" +
                if (note.isBlank()) ". Sigue entrenando" else ". Nota: $note"
            shareBitmap(context, bitmap, summary, "enforma_entrenamiento.png")
        } catch (e: Exception) {
            false
        }
    }
}
