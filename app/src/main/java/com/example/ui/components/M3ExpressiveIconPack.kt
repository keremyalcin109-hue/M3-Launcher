package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.ui.theme.M3ExpressiveColors
import com.example.ui.theme.M3ExpressiveTonalPair
import kotlin.math.abs

internal fun resolveM3ExpressiveTonalPair(app: AppInfo): M3ExpressiveTonalPair {
    val pkg = app.packageName.lowercase()
    val lbl = app.label.lowercase()
    val key = "$pkg $lbl"

    return when {
        "dialer" in key || "phone" in key || "telefon" in key || "whatsapp" in key ->
            M3ExpressiveColors.Mint
        "messaging" in key || "mms" in key || "sms" in key || "mesaj" in key || "telegram" in key ->
            M3ExpressiveColors.Cobalt
        "camera" in key || "kamera" in key || "youtube" in key || "gmail" in key || "mail" in key ->
            M3ExpressiveColors.Coral
        "chrome" in key || "browser" in key || "tarayıcı" in key || "weather" in key || "calendar" in key ->
            M3ExpressiveColors.Azure
        "photos" in key || "gallery" in key || "galeri" in key || "notes" in key || "keep" in key ->
            M3ExpressiveColors.Ochre
        "music" in key || "spotify" in key || "settings" in key || "ayarlar" in key ->
            M3ExpressiveColors.Iris
        "clock" in key || "alarm" in key || "contacts" in key || "files" in key ->
            M3ExpressiveColors.Apricot
        "maps" in key || "harita" in key || "calculator" in key || "hesap" in key ->
            M3ExpressiveColors.Chartreuse
        else -> {
            val swatches = M3ExpressiveColors.AllSwatches
            swatches[abs(app.packageName.hashCode()) % swatches.size]
        }
    }
}

@Composable
fun M3ExpressiveIconSurface(
    app: AppInfo,
    shape: Shape,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val tonal = remember(app.packageName, app.label) { resolveM3ExpressiveTonalPair(app) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f || isSystemInDarkTheme()
    val containerColor = tonal.container(isDark)
    val contentColor = tonal.onContainer(isDark)
    val glyph = app.glyphBitmap

    Surface(
        modifier = modifier.size(iconSize),
        shape = shape,
        color = containerColor,
        tonalElevation = 2.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (glyph != null) {
                Image(
                    bitmap = glyph,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(contentColor),
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (app.iconBitmap != null) {
                Image(
                    bitmap = app.iconBitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(contentColor),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(iconSize * 0.16f),
                )
            } else if (app.label.isNotBlank()) {
                Text(
                    text = app.label.first().uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.label,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize * 0.48f),
                )
            }
        }
    }
}
