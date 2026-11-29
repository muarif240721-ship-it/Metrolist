/**
 * Muvibe V5 glass surface palette.
 * The upstream source remains licensed under GPL-3.0; see LICENSE.
 */
package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.unit.dp

/** Backdrop used beneath translucent Muvibe surfaces in both theme modes. */
fun muvibeBackdropBrush(darkTheme: Boolean): Brush =
    if (darkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF090711),
                Color(0xFF171027),
                Color(0xFF100B1D),
                Color(0xFF08070F),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF6F2FF),
                Color(0xFFEAE3FA),
                Color(0xFFF8F6FF),
            ),
        )
    }

val MuvibeBackdropBrush: Brush = muvibeBackdropBrush(darkTheme = true)

/**
 * Keeps the selected accent palette, while giving shared surfaces a consistent
 * translucent lavender-tinted glass treatment.
 */
fun ColorScheme.withMuvibeGlassSurfaces(darkTheme: Boolean): ColorScheme =
    if (darkTheme) {
        copy(
            background = Color(0xFF090711),
            surface = Color(0xF0100B1D),
            surfaceDim = Color(0xE80A0712),
            surfaceBright = Color(0xFF33264C),
            surfaceContainerLowest = Color(0xB30D0919),
            surfaceContainerLow = Color(0xD9140F23),
            surfaceContainer = Color(0xE61C152B),
            surfaceContainerHigh = Color(0xEC251C37),
            surfaceContainerHighest = Color(0xF22F2444),
            surfaceVariant = Color(0xE01A1428),
            primaryContainer = primaryContainer.copy(alpha = 0.72f),
            secondaryContainer = secondaryContainer.copy(alpha = 0.68f),
            tertiaryContainer = tertiaryContainer.copy(alpha = 0.64f),
            outline = Color(0xFF8C7DB0),
            outlineVariant = Color(0x668F7ABF),
        )
    } else {
        copy(
            background = Color(0xFFF6F2FF),
            surface = Color(0xF7FCFAFF),
            surfaceDim = Color(0xF0E8E1F5),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceContainerLowest = Color(0xCFFFFFFF),
            surfaceContainerLow = Color(0xDDF4F0FF),
            surfaceContainer = Color(0xE7ECE5FF),
            surfaceContainerHigh = Color(0xEFE5DDFF),
            surfaceContainerHighest = Color(0xF5DDD4F5),
            surfaceVariant = Color(0xE9E2F2FF),
            primaryContainer = primaryContainer.copy(alpha = 0.78f),
            secondaryContainer = secondaryContainer.copy(alpha = 0.74f),
            tertiaryContainer = tertiaryContainer.copy(alpha = 0.70f),
            outline = Color(0xFF6D5D85),
            outlineVariant = Color(0x557B6B98),
        )
    }

fun muvibeGlassBorder(accent: Color): BorderStroke =
    BorderStroke(
        width = 1.dp,
        brush =
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    accent.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.08f),
                ),
            ),
    )
