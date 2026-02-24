package com.example.notes.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5E7DC0),
    onPrimary = Color(0xFF002E69),

    primaryContainer = Color(0xFF004494),
    onPrimaryContainer = Color(0xFFD6E3FF),

    secondary = Color(0xFFA3CDDB),
    onSecondary = Color(0xFF00363F),

    secondaryContainer = Color(0xFF004D59),
    onSecondaryContainer = Color(0xFFD0EFFF),

    tertiary = Color(0xFFD7BEE5),
    onTertiary = Color(0xFF3A2948),

    background = Color(0xFF121316),
    onBackground = Color(0xFFE2E2E9),

    surface = Color(0xFF121316),
    onSurface = Color(0xFFE2E2E9),

    surfaceVariant = Color(0xFF44474F),
    onSurfaceVariant = Color(0xFFC4C6D0),

    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474F),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
//    surface = Blue,
//    onSurface = Navy,
//    primary = Navy,
//    onPrimary = Chartreuse,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF69A0FA),
    onPrimary = Color(0xFFFFFFFF),

    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3F),

    secondary = Color(0xFF3B6470),
    onSecondary = Color(0xFFFFFFFF),

    secondaryContainer = Color(0xFFBFE9F8),
    onSecondaryContainer = Color(0xFF001F26),

    tertiary = Color(0xFF6B5778),
    onTertiary = Color(0xFFFFFFFF),

    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF1A1C20),

    surface = Color(0xFFFDFBFF),
    onSurface = Color(0xFF1A1C20),

    surfaceVariant = Color(0xFFE0E2EC),
    onSurfaceVariant = Color(0xFF44474F),

    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),

    error = Color(0xFFBA1A1A),
    onError = Color.White ,
    surfaceTint = Color(0xFF69A0FA),
//    surface = Blue,
//    onSurface = Color.White,
//    primary = LightBlue,
//    onPrimary = Navy,
//    secondary = PurpleGrey40,
//    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun Codelab1NotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

//    val view = LocalView.current
//    if (!view.isInEditMode) {
//        SideEffect {
//            (view.context as Activity).window.statusBarColor = colorScheme.primary.toArgb()
//            ViewCompat.getWindowInsetsController(view)?.isAppearanceLightStatusBars = darkTheme
//        }
//    }


    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}