package com.phaircipe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * The colours of PhairCipe.
 *
 * WHY two palettes: on Android 12 and newer the app follows the wallpaper
 * colours of the user (Material You). Where that is not available, or where
 * the user turned it off, the brand blue of the launcher icon is used, so the
 * app never falls back to an arbitrary colour.
 *
 * Usage: `PhairCipeTheme { PhairCipeApp(viewModel) }`.
 */
object PhairCipeColors {
    /** The brand blue; it is also the background of the launcher icon. */
    val Brand = Color(0xFF0A6CFF)

    /** The palette for a light interface. */
    val Light = lightColorScheme(
        primary = Brand,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD8E6FF),
        onPrimaryContainer = Color(0xFF001A41),
        secondary = Color(0xFF565E71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDAE2F9),
        onSecondaryContainer = Color(0xFF131C2B),
        tertiary = Color(0xFF715573),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBD7FC),
        onTertiaryContainer = Color(0xFF29132D),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        background = Color(0xFFFDFBFF),
        onBackground = Color(0xFF1A1B1F),
        surface = Color(0xFFFDFBFF),
        onSurface = Color(0xFF1A1B1F),
        surfaceVariant = Color(0xFFE1E2EC),
        onSurfaceVariant = Color(0xFF44474F),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC4C6D0),
        scrim = Color.Black,
    )

    /** The palette for a dark interface. */
    val Dark = darkColorScheme(
        primary = Color(0xFFADC6FF),
        onPrimary = Color(0xFF002E69),
        primaryContainer = Color(0xFF004494),
        onPrimaryContainer = Color(0xFFD8E6FF),
        secondary = Color(0xFFBEC6DC),
        onSecondary = Color(0xFF283041),
        secondaryContainer = Color(0xFF3E4759),
        onSecondaryContainer = Color(0xFFDAE2F9),
        tertiary = Color(0xFFDFBBDF),
        onTertiary = Color(0xFF402843),
        tertiaryContainer = Color(0xFF583E5A),
        onTertiaryContainer = Color(0xFFFBD7FC),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF1A1B1F),
        onBackground = Color(0xFFE3E2E6),
        surface = Color(0xFF1A1B1F),
        onSurface = Color(0xFFE3E2E6),
        surfaceVariant = Color(0xFF44474F),
        onSurfaceVariant = Color(0xFFC4C6D0),
        outline = Color(0xFF8E9099),
        outlineVariant = Color(0xFF44474F),
        scrim = Color.Black,
    )
}

/**
 * The theme of the app.
 *
 * [dynamicColor] is on by default: the interface follows the wallpaper colours
 * of the user where the system offers them. The window itself is themed in
 * `res/values/themes.xml`; this composable only supplies the Material colours.
 *
 * Usage: `PhairCipeTheme { content() }`.
 */
@Composable
fun PhairCipeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> PhairCipeColors.Dark
        else -> PhairCipeColors.Light
    }
    MaterialTheme(colorScheme = colors, content = content)
}
