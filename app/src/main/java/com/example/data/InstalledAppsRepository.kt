package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.example.model.AppInfo
import com.example.model.DeviceTelemetry
import com.example.model.NetworkStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class InstalledAppsRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val iconCache = mutableMapOf<String, ImageBitmap>()
    private val glyphCache = mutableMapOf<String, ImageBitmap>()

    suspend fun loadLaunchableApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = runCatching {
            packageManager.queryIntentActivities(mainIntent, 0)
        }.getOrDefault(emptyList())
        val trLocale = Locale("tr", "TR")
        val collator = Collator.getInstance(trLocale).apply {
            strength = Collator.PRIMARY
        }

        val seenPackages = HashSet<String>()
        val apps = ArrayList<AppInfo>(resolveInfos.size)

        for (info in resolveInfos) {
            val activityInfo = info.activityInfo ?: continue
            val packageName = activityInfo.packageName ?: continue
            if (packageName == context.packageName) continue
            if (!seenPackages.add(packageName)) continue

            val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                .ifEmpty { packageName }

            val cacheKey = "$packageName/${activityInfo.name}"
            var cachedIcon = iconCache[cacheKey]
            var cachedGlyph = glyphCache[cacheKey]

            if (cachedIcon == null || cachedGlyph == null) {
                val drawable = runCatching { info.loadIcon(packageManager) }.getOrNull()
                if (drawable != null) {
                    if (cachedIcon == null) {
                        cachedIcon = runCatching {
                            drawableToImageBitmap(drawable, sizePx = 144).also { bmp ->
                                iconCache[cacheKey] = bmp
                            }
                        }.getOrNull()
                    }
                    if (cachedGlyph == null) {
                        cachedGlyph = runCatching {
                            extractThemedGlyphBitmap(drawable, sizePx = 128)?.also { bmp ->
                                glyphCache[cacheKey] = bmp
                            }
                        }.getOrNull()
                    }
                }
            }

            val isSystem = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val firstChar = label.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
            val sectionLetter = if (firstChar.firstOrNull()?.isLetter() == true) firstChar else "#"

            apps.add(
                AppInfo(
                    packageName = packageName,
                    activityName = activityInfo.name,
                    label = label,
                    iconBitmap = cachedIcon,
                    glyphBitmap = cachedGlyph,
                    isSystemApp = isSystem,
                    sectionLetter = sectionLetter,
                )
            )
        }

        apps.sortWith { a, b -> collator.compare(a.label, b.label) }
        apps
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED,
            )
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun clearCacheForPackage(packageName: String) {
        iconCache.keys.filter { it.startsWith("$packageName/") }.forEach { iconCache.remove(it) }
        glyphCache.keys.filter { it.startsWith("$packageName/") }.forEach { glyphCache.remove(it) }
    }

    fun readDeviceTelemetry(): DeviceTelemetry {
        val batteryIntent = runCatching {
            ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (availBytes, totalBytes) = runCatching {
            val statFs = StatFs(Environment.getDataDirectory().path)
            statFs.availableBytes.toDouble() to statFs.totalBytes.toDouble()
        }.getOrDefault(0.0 to 0.0)
        val gbDivisor = 1024.0 * 1024.0 * 1024.0

        val networkStatus = runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            when {
                caps == null -> NetworkStatus.OFFLINE
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatus.CELLULAR
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkStatus.WIFI
                else -> NetworkStatus.OFFLINE
            }
        }.getOrDefault(NetworkStatus.OFFLINE)

        return DeviceTelemetry(
            batteryPercent = batteryPct.coerceIn(0, 100),
            isCharging = isCharging,
            freeStorageGb = availBytes / gbDivisor,
            totalStorageGb = totalBytes / gbDivisor,
            networkStatus = networkStatus,
        )
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    /**
     * Automatically extracts a clean, centered alpha-masked foreground glyph from any app icon:
     * 1. Uses AdaptiveIconDrawable.monochrome (Android 13+) when present and non-solid.
     * 2. Otherwise isolates the foreground icon symbol by stripping uniform outer plates
     *    or preserving internal multi-color edges/cutouts, then tightly auto-centers the glyph.
     */
    private fun extractThemedGlyphBitmap(drawable: Drawable, sizePx: Int): ImageBitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            val mono = drawable.monochrome
            if (mono != null) {
                val monoBmp = renderDrawableScaled(mono, sizePx, scale = 1.15f)
                val pure = convertPureSilhouette(monoBmp)
                if (pure != null) {
                    return trimAndCenterGlyph(pure, sizePx, targetFillRatio = 0.62f)?.asImageBitmap()
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
            val fg = drawable.foreground
            if (fg != null) {
                val fgBmp = renderDrawableScaled(fg, sizePx, scale = 1.15f)
                val mask = extractGlyphFromColorBitmap(fgBmp)
                if (mask != null) {
                    return trimAndCenterGlyph(mask, sizePx, targetFillRatio = 0.62f)?.asImageBitmap()
                }
            }
        }

        val rawBmp = renderDrawableScaled(drawable, sizePx, scale = 1.0f)
        val mask = extractGlyphFromColorBitmap(rawBmp) ?: return null
        return trimAndCenterGlyph(mask, sizePx, targetFillRatio = 0.62f)?.asImageBitmap()
    }

    private fun renderDrawableScaled(drawable: Drawable, sizePx: Int, scale: Float): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f
        canvas.save()
        canvas.scale(scale, scale, center, center)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        canvas.restore()
        return bitmap
    }

    private fun convertPureSilhouette(src: Bitmap): Bitmap? {
        val w = src.width
        val h = src.height
        val total = w * h
        val pixels = IntArray(total)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        var nonTransparent = 0
        for (i in 0 until total) {
            val a = Color.alpha(pixels[i])
            if (a > 18) {
                nonTransparent++
                pixels[i] = (a shl 24) or 0x00FFFFFF
            } else {
                pixels[i] = 0
            }
        }
        val ratio = nonTransparent.toFloat() / total.toFloat()
        if (ratio < 0.015f || ratio > 0.78f) return null
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun extractGlyphFromColorBitmap(src: Bitmap): Bitmap? {
        val w = src.width
        val h = src.height
        val total = w * h
        val pixels = IntArray(total)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val cx = w / 2f
        val cy = h / 2f
        val radiusPx = w / 2f

        var opaqueCount = 0
        var minLum = 1f
        var maxLum = 0f
        var minR = 255
        var maxR = 0
        var minG = 255
        var maxG = 0
        var minB = 255
        var maxB = 0

        // 4-bit quantized histogram for outer ring (0.34..0.47 radius)
        val ringHistogram = IntArray(4096)
        val ringR = LongArray(4096)
        val ringG = LongArray(4096)
        val ringB = LongArray(4096)
        var outerRingSamples = 0
        var outerRingOpaque = 0
        var outerRingLumSum = 0f

        for (y in 0 until h) {
            for (x in 0 until w) {
                val p = pixels[y * w + x]
                val a = Color.alpha(p)
                val distNorm = hypot(x - cx, y - cy) / radiusPx
                val inRing = distNorm in 0.34f..0.47f
                if (inRing) outerRingSamples++

                if (a >= 28) {
                    opaqueCount++
                    val r = Color.red(p)
                    val g = Color.green(p)
                    val b = Color.blue(p)
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                    if (lum < minLum) minLum = lum
                    if (lum > maxLum) maxLum = lum
                    if (r < minR) minR = r
                    if (r > maxR) maxR = r
                    if (g < minG) minG = g
                    if (g > maxG) maxG = g
                    if (b < minB) minB = b
                    if (b > maxB) maxB = b

                    if (inRing) {
                        outerRingOpaque++
                        outerRingLumSum += lum
                        val key = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
                        ringHistogram[key]++
                        ringR[key] += r
                        ringG[key] += g
                        ringB[key] += b
                    }
                }
            }
        }

        val opaqueRatio = opaqueCount.toFloat() / total.toFloat()
        if (opaqueRatio < 0.015f) return null

        val rgbSpread = max(maxR - minR, max(maxG - minG, maxB - minB))

        // Branch 1: Already a crisp floating single-color logo on transparent background
        if (opaqueRatio < 0.38f && (maxLum - minLum) < 0.28f && rgbSpread < 70) {
            val out = IntArray(total)
            for (i in 0 until total) {
                val a = Color.alpha(pixels[i])
                out[i] = if (a > 20) (a shl 24) or 0x00FFFFFF else 0
            }
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(out, 0, w, 0, 0, w, h)
            }
        }

        // Branch 2: Check for uniform outer plate color via mode of outer ring
        val outerRingOpaqueRatio = if (outerRingSamples > 0) {
            outerRingOpaque.toFloat() / outerRingSamples.toFloat()
        } else 0f

        var bestKey = 0
        var bestCount = 0
        for (k in 0 until 4096) {
            if (ringHistogram[k] > bestCount) {
                bestCount = ringHistogram[k]
                bestKey = k
            }
        }

        if (outerRingOpaqueRatio > 0.42f && bestCount > 0) {
            val modeR = (ringR[bestKey] / bestCount).toInt()
            val modeG = (ringG[bestKey] / bestCount).toInt()
            val modeB = (ringB[bestKey] / bestCount).toInt()

            // Count how many outer-ring opaque pixels are within RGB distance 56 of mode
            var modeMatchCount = 0
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val distNorm = hypot(x - cx, y - cy) / radiusPx
                    if (distNorm !in 0.34f..0.47f) continue
                    val p = pixels[y * w + x]
                    if (Color.alpha(p) < 28) continue
                    val d = hypot(
                        hypot((Color.red(p) - modeR).toFloat(), (Color.green(p) - modeG).toFloat()),
                        (Color.blue(p) - modeB).toFloat(),
                    )
                    if (d <= 56f) modeMatchCount++
                }
            }

            val modeFraction = modeMatchCount.toFloat() / outerRingOpaque.toFloat()
            if (modeFraction >= 0.52f) {
                val plateMask = IntArray(total)
                var distinctCount = 0
                for (y in 0 until h) {
                    for (x in 0 until w) {
                        val idx = y * w + x
                        val p = pixels[idx]
                        val a = Color.alpha(p)
                        if (a < 24) continue
                        val distNorm = hypot(x - cx, y - cy) / radiusPx
                        if (distNorm > 0.46f) continue

                        val d = hypot(
                            hypot((Color.red(p) - modeR).toFloat(), (Color.green(p) - modeG).toFloat()),
                            (Color.blue(p) - modeB).toFloat(),
                        )
                        if (d > 42f) {
                            val mappedAlpha = (((d - 42f) / 38f).coerceIn(0f, 1f) * a).roundToInt()
                            if (mappedAlpha > 20) {
                                distinctCount++
                                plateMask[idx] = (mappedAlpha shl 24) or 0x00FFFFFF
                            }
                        }
                    }
                }
                val glyphRatio = distinctCount.toFloat() / total.toFloat()
                if (glyphRatio in 0.02f..0.60f) {
                    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                        setPixels(plateMask, 0, w, 0, 0, w, h)
                    }
                }
            }
        }

        // Branch 3: Multi-color emblem or complex icon (Chrome, Photos, Clock, Calendar)
        // Preserve distinct color-boundary edges and cut out white separator lines / white plates
        val edgeOut = IntArray(total)
        val outerMeanLum = if (outerRingOpaque > 0) outerRingLumSum / outerRingOpaque else 0f
        val hasLightOuter = outerRingOpaqueRatio > 0.45f && outerMeanLum > 0.78f

        var fgCount = 0
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val idx = y * w + x
                val p = pixels[idx]
                val a = Color.alpha(p)
                if (a < 24) continue

                val r = Color.red(p)
                val g = Color.green(p)
                val b = Color.blue(p)
                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val sat = if (maxC > 0) (maxC - minC).toFloat() / maxC.toFloat() else 0f

                if (hasLightOuter && lum > 0.80f && sat < 0.18f) {
                    // Strip white/light outer plate
                    continue
                }

                // Cut out bright white internal separator rings inside multi-color icons
                if (lum > 0.89f && sat < 0.14f && minLum < 0.55f) {
                    continue
                }

                // Compute 4-neighbor RGB gradient so color boundaries become crisp separation lines
                val pLeft = pixels[idx - 1]
                val pRight = pixels[idx + 1]
                val pUp = pixels[idx - w]
                val pDown = pixels[idx + w]
                val dx = abs(Color.red(pRight) - Color.red(pLeft)) +
                    abs(Color.green(pRight) - Color.green(pLeft)) +
                    abs(Color.blue(pRight) - Color.blue(pLeft))
                val dy = abs(Color.red(pDown) - Color.red(pUp)) +
                    abs(Color.green(pDown) - Color.green(pUp)) +
                    abs(Color.blue(pDown) - Color.blue(pUp))
                val colorEdge = (dx + dy) / (6f * 255f)

                // If the icon is a dark body with bright details (e.g. Clock/Camera), carve out edges
                val finalAlpha = if (colorEdge > 0.22f && opaqueRatio > 0.35f) {
                    (a * 0.20f).roundToInt()
                } else {
                    a
                }
                if (finalAlpha > 20) {
                    fgCount++
                    edgeOut[idx] = (finalAlpha shl 24) or 0x00FFFFFF
                }
            }
        }

        // If Branch 3 produced a clean non-blob glyph, return it; otherwise fallback to Sobel edge silhouette
        val fgRatio = fgCount.toFloat() / total.toFloat()
        if (fgRatio in 0.02f..0.62f) {
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(edgeOut, 0, w, 0, 0, w, h)
            }
        }

        // Final fallback: Extract clean high-contrast edges/highlights so icon is never a solid blob
        val fallbackOut = IntArray(total)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val idx = y * w + x
                val p = pixels[idx]
                val a = Color.alpha(p)
                if (a < 24) continue
                val pLeft = pixels[idx - 1]
                val pRight = pixels[idx + 1]
                val pUp = pixels[idx - w]
                val pDown = pixels[idx + w]
                val dx = abs(Color.red(pRight) - Color.red(pLeft)) +
                    abs(Color.green(pRight) - Color.green(pLeft)) +
                    abs(Color.blue(pRight) - Color.blue(pLeft))
                val dy = abs(Color.red(pDown) - Color.red(pUp)) +
                    abs(Color.green(pDown) - Color.green(pUp)) +
                    abs(Color.blue(pDown) - Color.blue(pUp))
                val edge = ((dx + dy) / 3f).coerceIn(0f, 255f).roundToInt()
                if (edge > 36) {
                    fallbackOut[idx] = (min(255, edge * 2) shl 24) or 0x00FFFFFF
                }
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(fallbackOut, 0, w, 0, 0, w, h)
        }
    }

    private fun trimAndCenterGlyph(src: Bitmap, sizePx: Int, targetFillRatio: Float): Bitmap? {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1

        for (y in 0 until h) {
            for (x in 0 until w) {
                if (Color.alpha(pixels[y * w + x]) > 24) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX <= minX || maxY <= minY) return null

        val contentW = (maxX - minX + 1).toFloat()
        val contentH = (maxY - minY + 1).toFloat()
        val targetMaxDim = sizePx * targetFillRatio
        val scale = targetMaxDim / max(contentW, contentH)

        val dstW = contentW * scale
        val dstH = contentH * scale
        val left = (sizePx - dstW) / 2f
        val top = (sizePx - dstH) / 2f

        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val matrix = Matrix().apply {
            postTranslate(-minX.toFloat(), -minY.toFloat())
            postScale(scale, scale)
            postTranslate(left, top)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(src, matrix, paint)
        return out
    }
}
