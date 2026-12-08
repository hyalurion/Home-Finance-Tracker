package com.chronie.homemoney.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Backdrop sampled by every miuix-glass surface in the app.
 *
 * A null value means the device cannot run AGSL shaders; glass components then fall back to
 * opaque theme containers. Only the ambient wallpaper layer is recorded, so glass surfaces
 * never sample (and ghost) themselves.
 */
val LocalHftGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** True when the active color scheme is dark. */
@Composable
fun hftGlassIsDark(): Boolean =
    MiuixTheme.colorScheme.background.luminance() < 0.5f

/**
 * Application-level liquid-glass host.
 *
 * The recorded layer is a subtle ambient glow derived from the active theme palette. Glass
 * bars, cards, dialogs and sheets sample it for refraction and tint. Page backgrounds stay
 * opaque so body text keeps a stable contrast ratio.
 */
@Composable
fun HftGlassHost(content: @Composable () -> Unit) {
    val scheme = MiuixTheme.colorScheme
    val base = scheme.background
    // backgroundColor guarantees an opaque single-pass recording and avoids blur artifacts
    // coming from transparent pixels.
    val backdrop = if (isRuntimeShaderSupported()) {
        rememberLayerBackdrop(backgroundColor = base)
    } else {
        null
    }

    CompositionLocalProvider(LocalHftGlassBackdrop provides backdrop) {
        Box(Modifier.fillMaxSize()) {
            HftAmbientWallpaper(
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (backdrop != null) it.layerBackdrop(backdrop) else it },
                base = base,
                accentPrimary = scheme.primary,
                accentSecondary = scheme.secondaryContainer,
                accentTertiary = scheme.tertiaryContainer,
                isDark = hftGlassIsDark(),
            )
            content()
        }
    }
}

/** Ambient theme glow used as the glass sampling source. */
@Composable
private fun HftAmbientWallpaper(
    modifier: Modifier,
    base: Color,
    accentPrimary: Color,
    accentSecondary: Color,
    accentTertiary: Color,
    isDark: Boolean,
) {
    val primaryAlpha = if (isDark) 0.16f else 0.20f
    val secondaryAlpha = if (isDark) 0.10f else 0.14f
    val tertiaryAlpha = if (isDark) 0.08f else 0.12f

    Box(
        modifier
            .background(base)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentPrimary.copy(alpha = primaryAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.08f),
                        radius = size.minDimension * 1.10f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentSecondary.copy(alpha = secondaryAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.40f),
                        radius = size.minDimension * 0.95f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentTertiary.copy(alpha = tertiaryAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.94f),
                        radius = size.minDimension * 1.00f,
                    ),
                )
            },
    )
}
