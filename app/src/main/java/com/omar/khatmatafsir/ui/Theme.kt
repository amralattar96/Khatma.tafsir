package com.omar.khatmatafsir.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.unit.sp

// Hosoon5 identity
val Green = Color(0xFF0D4834)
val DarkGreen = Color(0xFF083423)
val Gold = Color(0xFFC9A24A)
val Cream = Color(0xFFF9F8F3)
val Ink = Color(0xFF1E2A24)
val Muted = Color(0xFF7A8580)
val CompletedTint = Color(0xFFE6F0EA)
val MissedTint = Color(0xFFFBF0DA)
val MissedText = Color(0xFFA8741F)
val TodayTint = Color(0xFFFCF6E6)

object Fonts {
    var ui: FontFamily = FontFamily.SansSerif
    var title: FontFamily = FontFamily.Serif
}

/** Loads bundled fonts from assets/fonts if present; otherwise uses the system Arabic fonts. */
private fun loadFonts(ctx: Context) {
    fun load(name: String): android.graphics.Typeface? = try {
        if (ctx.assets.list("fonts")?.contains(name) == true)
            android.graphics.Typeface.createFromAsset(ctx.assets, "fonts/$name") else null
    } catch (e: Exception) { null }
    load("Cairo-Regular.ttf")?.let { Fonts.ui = FontFamily(Typeface(it)) }
    (load("Amiri-Bold.ttf") ?: load("Amiri-Regular.ttf"))?.let { Fonts.title = FontFamily(Typeface(it)) }
}

@Composable
fun KhatmaTheme(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    remember { loadFonts(ctx) }
    val base = TextStyle(fontFamily = Fonts.ui, color = Ink)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Cream, secondary = Gold,
            background = Cream, surface = Color.White, onBackground = Ink, onSurface = Ink,
        ),
        typography = Typography(
            bodyLarge = base.copy(fontSize = 16.sp),
            bodyMedium = base.copy(fontSize = 14.sp),
            bodySmall = base.copy(fontSize = 12.sp, color = Muted),
            titleMedium = base.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            labelLarge = base.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
        ),
        content = content,
    )
}
