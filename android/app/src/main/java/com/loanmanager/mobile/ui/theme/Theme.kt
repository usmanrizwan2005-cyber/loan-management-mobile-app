package com.loanmanager.mobile.ui.theme

import android.app.Activity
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

private val LightColors = lightColorScheme(
    primary = Color(0xFF1155FF),
    onPrimary = Color.White,
    secondary = Color(0xFF00A693),
    onSecondary = Color.White,
    tertiary = Color(0xFFF2AD3D),
    background = Color(0xFFF3F8FF),
    onBackground = Color(0xFF121826),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121826),
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = Color(0xFF5D6677),
    error = Color(0xFFD92D20),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF79A7FF),
    onPrimary = Color(0xFF082452),
    secondary = Color(0xFF5EE0D0),
    onSecondary = Color(0xFF003B35),
    tertiary = Color(0xFFFFD08A),
    background = Color(0xFF080C14),
    onBackground = Color(0xFFE8EEF8),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFE8EEF8),
    surfaceVariant = Color(0xFF1D2738),
    onSurfaceVariant = Color(0xFFBCC7DA),
    error = Color(0xFFFFB4AB),
)

@Composable
fun LoanManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    val activity = LocalContext.current as? Activity
    if (activity != null) {
        activity.window.navigationBarColor = android.graphics.Color.TRANSPARENT
        activity.window.statusBarColor = android.graphics.Color.TRANSPARENT
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LoanManagerTypography,
        content = content,
    )
}
