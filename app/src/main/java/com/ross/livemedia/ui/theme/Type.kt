package com.ross.livemedia.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font as PlatformFont
import android.graphics.fonts.FontFamily as PlatformFontFamily
import android.graphics.fonts.FontStyle as PlatformFontStyle
import android.graphics.fonts.SystemFonts
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Resolves system Google Sans Flex (Latin/digits/symbols) paired with Pixel's Google Sans
 * Cyrillic fallback with calibrated GRAD optical-weight compensation so Russian Medium/SemiBold/Bold
 * headings match English Google Sans Flex stroke density without fake-bold or Roboto fallback.
 * Gracefully falls back to FontFamily.SansSerif on non-Pixel devices.
 */
private object GoogleSansFlexResolver {
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()

    private val fontPair: Pair<File, File?>? by lazy {
        var flexFile: File? = null
        var googleSansFile: File? = null

        runCatching {
            for (font in SystemFonts.getAvailableFonts()) {
                val file = font.file ?: continue
                when (file.name) {
                    "GoogleSansFlex-Regular.ttf" -> flexFile = file
                    "GoogleSans-Regular.ttf" -> googleSansFile = file
                }
            }
        }

        if (flexFile == null) {
            File("/product/fonts/GoogleSansFlex-Regular.ttf")
                .takeIf { it.isFile && it.canRead() }
                ?.let { flexFile = it }
        }
        if (googleSansFile == null) {
            File("/product/fonts/GoogleSans-Regular.ttf")
                .takeIf { it.isFile && it.canRead() }
                ?.let { googleSansFile = it }
        }

        val resolvedFlex = flexFile ?: return@lazy null
        resolvedFlex to googleSansFile
    }

    val isAvailable: Boolean
        get() = fontPair != null

    fun loadTypeface(spec: SystemFlexFont): Typeface? {
        val (flexFile, cyrillicFile) = fontPair ?: return null
        val key = "${spec.wght}|${spec.opsz}|${spec.cyrillicGrad}"
        return typefaceCache.getOrPut(key) {
            runCatching {
                val slant = PlatformFontStyle.FONT_SLANT_UPRIGHT
                val clampedWeight = spec.weight.weight.coerceIn(100, 900)

                val latinVariations = String.format(
                    Locale.US,
                    "'wght' %.0f, 'opsz' %.1f, 'wdth' 100, 'GRAD' 0, 'ROND' 0",
                    spec.wght,
                    spec.opsz
                )
                val latinFont = PlatformFont.Builder(flexFile)
                    .setWeight(clampedWeight)
                    .setSlant(slant)
                    .setFontVariationSettings(latinVariations)
                    .build()

                val builder = Typeface.CustomFallbackBuilder(
                    PlatformFontFamily.Builder(latinFont).build()
                )

                // Pixel's GoogleSansFlex-Regular.ttf has 0 Cyrillic glyphs, so we explicitly chain
                // GoogleSans-Regular.ttf capped at its true max wght=700 + GRAD optical boost.
                if (cyrillicFile != null) {
                    val cyrWght = spec.wght.coerceIn(400f, 700f)
                    val cyrVariations = String.format(
                        Locale.US,
                        "'wght' %.0f, 'opsz' 18, 'GRAD' %.0f",
                        cyrWght,
                        spec.cyrillicGrad
                    )
                    val cyrillicFont = PlatformFont.Builder(cyrillicFile)
                        .setWeight(clampedWeight.coerceAtMost(700))
                        .setSlant(slant)
                        .setFontVariationSettings(cyrVariations)
                        .build()
                    builder.addCustomFallback(PlatformFontFamily.Builder(cyrillicFont).build())
                }

                builder.setSystemFallback("sans-serif").build()
            }.getOrElse { Typeface.SANS_SERIF }
        }
    }
}

private object SystemFlexTypefaceLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
        val spec = font as? SystemFlexFont ?: return null
        return GoogleSansFlexResolver.loadTypeface(spec)
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? =
        loadBlocking(context, font)
}

private class SystemFlexFont(
    override val weight: FontWeight,
    val wght: Float,
    val opsz: Float,
    val cyrillicGrad: Float,
    override val style: FontStyle = FontStyle.Normal,
) : AndroidFont(
    FontLoadingStrategy.Blocking,
    SystemFlexTypefaceLoader,
    FontVariation.Settings(FontVariation.weight(weight.weight))
)

private val GoogleSansFlexUiFamily: FontFamily by lazy {
    if (!GoogleSansFlexResolver.isAvailable) {
        FontFamily.SansSerif
    } else {
        FontFamily(
            SystemFlexFont(weight = FontWeight.Normal, wght = 400f, opsz = 16f, cyrillicGrad = 0f),
            SystemFlexFont(weight = FontWeight.Medium, wght = 500f, opsz = 16f, cyrillicGrad = 14f),
            SystemFlexFont(weight = FontWeight.SemiBold, wght = 600f, opsz = 18f, cyrillicGrad = 28f),
            SystemFlexFont(weight = FontWeight.Bold, wght = 700f, opsz = 24f, cyrillicGrad = 48f),
        )
    }
}

private val GoogleSansFlexDisplayFamily: FontFamily by lazy {
    if (!GoogleSansFlexResolver.isAvailable) {
        FontFamily.SansSerif
    } else {
        FontFamily(
            SystemFlexFont(weight = FontWeight.Normal, wght = 400f, opsz = 28f, cyrillicGrad = 0f),
            SystemFlexFont(weight = FontWeight.Medium, wght = 500f, opsz = 28f, cyrillicGrad = 16f),
            SystemFlexFont(weight = FontWeight.SemiBold, wght = 600f, opsz = 28f, cyrillicGrad = 32f),
            SystemFlexFont(weight = FontWeight.Bold, wght = 700f, opsz = 32f, cyrillicGrad = 52f),
        )
    }
}

val ExpressiveTypography: Typography by lazy {
    Typography(
        headlineLarge = TextStyle(
            fontFamily = GoogleSansFlexDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = GoogleSansFlexDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontFamily = GoogleSansFlexDisplayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.2).sp
        ),
        titleMedium = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        bodySmall = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.15.sp
        ),
        labelLarge = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.25.sp
        ),
        labelSmall = TextStyle(
            fontFamily = GoogleSansFlexUiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.35.sp
        )
    )
}
