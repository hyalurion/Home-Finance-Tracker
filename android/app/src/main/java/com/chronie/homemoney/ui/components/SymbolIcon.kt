package com.chronie.homemoney.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * Renders a Miuix [VariableSymbol] using Miuix's [Icon] and [rememberSymbolPainter].
 *
 * Preserves [LocalContentColor] tint inheritance, optional RTL mirroring ([autoMirror]),
 * and optional horizontal flip ([flipHorizontal]).
 */
@Composable
fun SymbolIcon(
    symbol: VariableSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    weight: Float = symbol.defaultWeight,
    defaultSize: Dp = 24.dp,
    autoMirror: Boolean = false,
    flipHorizontal: Boolean = false,
) {
    val layoutDirection = LocalLayoutDirection.current
    val shouldFlip = flipHorizontal xor (autoMirror && layoutDirection == LayoutDirection.Rtl)
    val finalModifier = if (shouldFlip) {
        modifier.graphicsLayer { scaleX = -1f }
    } else {
        modifier
    }
    Icon(
        painter = rememberSymbolPainter(
            symbol = symbol,
            weight = weight,
            defaultSize = defaultSize,
        ),
        contentDescription = contentDescription,
        modifier = finalModifier,
        tint = tint,
    )
}
