package com.shikhar.scholarship.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.linearOutSlowInEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.R

/** Light / dark look for Shikhar — soft, warm, kid-friendly, accessible contrast. */
data class Look(
    val name: Int,
    val light: Boolean,
    val brand: Color,        // primary brand color
    val brandContainer: Color,
    val onBrand: Color,
    val surface: Color,      // card surface
    val surfaceVariant: Color,
    val background: Color,   // screen background
    val onSurface: Color,    // primary text on surface
    val onSurfaceVariant: Color, // secondary text
    val outline: Color,      // borders/dividers
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val errorContainer: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

val LOOKS = listOf(
    // Light theme — warm paper, soft peach/s sky accents. High contrast for readability.
    Look(
        name = R.string.th_light,
        light = true,
        brand = Color(0xFF0E5A45),        // deep green — trust, growth
        brandContainer = Color(0xFFD1FAE5),
        onBrand = Color.White,
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF5F5F0),
        background = Color(0xFFFBF8F3),
        onSurface = Color(0xFF1C1A22),
        onSurfaceVariant = Color(0xFF57534E),
        outline = Color(0xFFE7E0D4),
        inverseSurface = Color(0xFF1C1A22),
        inverseOnSurface = Color(0xFFFBF8F3),
        error = Color(0xFFB3261E),
        errorContainer = Color(0xFFF9DEDC),
        success = Color(0xFF0B7A4B),
        successContainer = Color(0xFFD1FAE5),
        warning = Color(0xFF92400E),
        warningContainer = Color(0xFFFEF3C7),
    ),
    // Dark theme — deep ink, low amber/teal washes, easy on eyes at night.
    Look(
        name = R.string.th_dark,
        light = false,
        brand = Color(0xFF6ECAA0),
        brandContainer = Color(0xFF064E3B),
        onBrand = Color(0xFF064E3B),
        surface = Color(0xFF1A1B1E),
        surfaceVariant = Color(0xFF27272A),
        background = Color(0xFF0F1115),
        onSurface = Color(0xFFF3F1EC),
        onSurfaceVariant = Color(0xFFA8A29A),
        outline = Color(0xFF3F3F46),
        inverseSurface = Color(0xFFF3F1EC),
        inverseOnSurface = Color(0xFF0F1115),
        error = Color(0xFFF87171),
        errorContainer = Color(0xFF450A0A),
        success = Color(0xFF4ADE9B),
        successContainer = Color(0xFF064E3B),
        warning = Color(0xFFFCD34D),
        warningContainer = Color(0xFF451A03),
    ),
)

object C {
    var theme by mutableIntStateOf(0)
    val look get() = LOOKS[theme.coerceIn(0, LOOKS.lastIndex)]
    val light get() = look.light

    // Brand tokens
    val Brand get() = look.brand
    val BrandContainer get() = look.brandContainer
    val OnBrand get() = look.onBrand

    // Surface tokens
    val Surface get() = look.surface
    val SurfaceVariant get() = look.surfaceVariant
    val Background get() = look.background
    val OnSurface get() = look.onSurface
    val OnSurfaceVariant get() = look.onSurfaceVariant
    val Outline get() = look.outline
    val InverseSurface get() = look.inverseSurface
    val InverseOnSurface get() = look.inverseOnSurface

    // Semantic tokens
    val Error get() = look.error
    val ErrorContainer get() = look.errorContainer
    val Success get() = look.success
    val SuccessContainer get() = look.successContainer
    val Warning get() = look.warning
    val WarningContainer get() = look.warningContainer

    // Legacy aliases for backward compat
    val Ink get() = look.background
    val Ink2 get() = look.surface
    val Text get() = look.onSurface
    val Dim get() = look.onSurfaceVariant
    val Faint get() = look.onSurfaceVariant.copy(alpha = if (light) 0.5f else 0.42f)
    val Ok get() = look.success
    val Bad get() = look.error
    val Sun get() = Color(0xFFFFC93C)

    fun subjectColor(subject: String): Color = when (subject) {
        "mat" -> if (light) Color(0xFF0E5A45) else Color(0xFF6ECAA0)   // Maths — green
        "iq"  -> if (light) Color(0xFF2B7FE0) else Color(0xFF7FA8F0)   // Reasoning — blue
        "mar" -> if (light) Color(0xFF7B5CF0) else Color(0xFFB497F0)   // Marathi — purple
        "eng" -> if (light) Color(0xFFE53E70) else Color(0xFFFF8AA0)   // English — rose
        else -> Brand
    }
    fun tint(a: Float) = if (light) Color(0xFF1C1A22).copy(alpha = a * 0.9f) else Color.White.copy(alpha = a)

    /** Elevation shadows for depth (no-lag, precomputed). */
    fun shadow(dp: Int) = when (dp) {
        1 -> 0.dp to Color.Black.copy(alpha = 0.05f)
        2 -> 1.dp to Color.Black.copy(alpha = 0.08f)
        4 -> 2.dp to Color.Black.copy(alpha = 0.10f)
        8 -> 4.dp to Color.Black.copy(alpha = 0.12f)
        else -> 2.dp to Color.Black.copy(alpha = 0.08f)
    }

    val bg get() = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(look.background, look.surfaceVariant))

    private val darkAccents = listOf(
        Color(0xFFFF8A3D), Color(0xFF9B7BFF), Color(0xFF2EC4B6),
        Color(0xFFFF5C8A), Color(0xFF4DA3FF), Color(0xFFB4E33D),
    )
    private val lightAccents = listOf(
        Color(0xFFF26B1D), Color(0xFF7B5CF0), Color(0xFF119C90),
        Color(0xFFE53E70), Color(0xFF2B7FE0), Color(0xFF6E9E12),
    )
    val accents get() = if (light) lightAccents else darkAccents
    fun accent(i: Int) = accents.let { it[((i % it.size) + it.size) % it.size] }
    val OnAccent get() = if (light) Color.White else Color(0xFF120A02)

    /** Standard easings for smooth (no-lag) animations. */
    val standardEasing = FastOutSlowInEasing
    val springEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val gentleEasing = linearOutSlowInEasing
}

/** Plus Jakarta Sans (bundled font). Falls back to system Devanagari for Marathi. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Jakarta = androidx.compose.ui.text.font.FontFamily(
    listOf(200, 300, 400, 500, 600, 700, 800).map { w ->
        androidx.compose.ui.text.font.Font(
            R.font.plus_jakarta,
            androidx.compose.ui.text.font.FontWeight(w),
            variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(w)),
        )
    },
)

/** Current UI language ("mr" or "en"), set from Store. */
var lang by androidx.compose.runtime.mutableStateOf("mr")

private val JakartaType = androidx.compose.material3.Typography().let { t ->
    fun androidx.compose.ui.text.TextStyle.j() = copy(fontFamily = Jakarta)
    androidx.compose.material3.Typography(
        displayLarge = t.displayLarge.j().copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
        displayMedium = t.displayMedium.j().copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        displaySmall = t.displaySmall.j().copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
        headlineLarge = t.headlineLarge.j().copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        headlineMedium = t.headlineMedium.j().copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
        headlineSmall = t.headlineSmall.j().copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.j().copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.j().copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
        titleSmall = t.titleSmall.j().copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
        bodyLarge = t.bodyLarge.j().copy(fontSize = 16.sp, fontWeight = FontWeight.Normal),
        bodyMedium = t.bodyMedium.j().copy(fontSize = 14.sp, fontWeight = FontWeight.Normal),
        bodySmall = t.bodySmall.j().copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
        labelLarge = t.labelLarge.j().copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
        labelMedium = t.labelMedium.j().copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
        labelSmall = t.labelSmall.j().copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun ShikharTheme(store: com.shikhar.scholarship.data.Store, content: @Composable () -> Unit) {
    val currentLang by store.lang.collectAsState()
    // Keep top-level lang in sync so tx() works in all composables.
    LaunchedEffect(currentLang) { lang = currentLang }
    val d = LocalDensity.current
    val scheme = if (C.light)
        lightColorScheme(
            primary = C.Brand, background = C.Background, surface = C.Surface,
            onSurface = C.OnSurface, surfaceContainerHigh = C.SurfaceVariant, onPrimary = C.OnBrand,
            primaryContainer = C.BrandContainer, onPrimaryContainer = C.OnBrand,
            secondaryContainer = C.BrandContainer.copy(alpha = 0.18f), onSecondaryContainer = C.OnSurface,
            tertiaryContainer = C.BrandContainer.copy(alpha = 0.18f), onTertiaryContainer = C.OnSurface,
            error = C.Error, errorContainer = C.ErrorContainer,
            surfaceVariant = C.SurfaceVariant, onSurfaceVariant = C.OnSurfaceVariant,
            outline = C.Outline,
        )
    else
        darkColorScheme(
            primary = C.Brand, background = C.Background, surface = C.Surface,
            onSurface = C.OnSurface, surfaceContainerHigh = C.SurfaceVariant, onPrimary = C.OnBrand,
            primaryContainer = C.BrandContainer, onPrimaryContainer = C.OnBrand,
            secondaryContainer = C.BrandContainer.copy(alpha = 0.18f), onSecondaryContainer = C.OnSurface,
            tertiaryContainer = C.BrandContainer.copy(alpha = 0.18f), onTertiaryContainer = C.OnSurface,
            error = C.Error, errorContainer = C.ErrorContainer,
            surfaceVariant = C.SurfaceVariant, onSurfaceVariant = C.OnSurfaceVariant,
            outline = C.Outline,
        )
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale.coerceIn(0.85f, 1.3f))) {
        MaterialTheme(colorScheme = scheme, typography = JakartaType, content = content)
    }
}

/** dp helpers. */
fun Dp(d: Float) = androidx.compose.ui.unit.dp(d)
fun Sp(s: Float) = androidx.compose.ui.unit.sp(s)

/** Text in current language: tx(marathi, english). */
fun tx(mr: String, en: String): String = if (lang == "mr") mr else en