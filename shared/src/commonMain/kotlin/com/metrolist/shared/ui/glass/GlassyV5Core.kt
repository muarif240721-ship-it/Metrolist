/*
 * Muvibe • Glassy V5 — CORE (Jetpack Compose)
 * Menggantikan GlassyV5.kt versi sebelumnya (hapus file lama agar tidak bentrok).
 *
 * Dependencies are declared in shared/build.gradle.kts:
 *   dev.chrisbanes.haze:haze:2.1.0
 *   dev.chrisbanes.haze:haze-blur:2.1.0
 *   org.jetbrains.compose.material:material-icons-extended:1.7.3
 *
 * ── STRATEGI OPTIMASI ───────────────────────────────────────────────
 * 1. Kualitas default Balanced agar konsisten lintas target Compose Multiplatform.
 *    Bisa di-override oleh host: GlassScaffold(quality = GlassQuality.Low/High).
 * 2. Hanya lapisan Raised & Floating yang pakai blur live. Lapisan Base (kartu, baris, chip)
 *    TIDAK pernah blur: cukup fill translusen + border gradien (hampir gratis).
 * 3. Radius blur dikecilkan di Balanced (x0.6) dan dimatikan di Low; shadow hanya di High.
 * 4. Animasi dibaca di fase draw / graphicsLayer (bukan di composition) sehingga tidak ada
 *    recomposition per frame. Nilai yang sering berubah dioper sebagai lambda: () -> Float.
 * 5. Animasi orb, putaran cookie, dan equalizer mati otomatis pada kualitas Low.
 * 6. Satu HazeState per layar; sumber blur dimatikan sama sekali di Low.
 */
package com.metrolist.shared.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ───────────────────────── Token ─────────────────────────

object GlassTokens {
    val Lavender = Color(0xFFA78BFA)
    val Violet = Color(0xFF7C5AE6)
    val Cyan = Color(0xFF5EEAD4)
    val Rose = Color(0xFFF472B6)
    val Ink = Color(0xFF07060F)
    val Indigo = Color(0xFF14102B)

    val TextPrimary = Color.White.copy(alpha = 0.92f)
    val TextSecondary = Color.White.copy(alpha = 0.60f)

    val AccentBrush: Brush = Brush.linearGradient(listOf(Lavender, Violet))
    val EdgeBrush: Brush = Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.05f))
    )
    val BackdropBrush: Brush = Brush.verticalGradient(listOf(Ink, Indigo, Ink))

    val RadiusCard = 28.dp
    val RadiusSheet = 32.dp
}

enum class GlassQuality { High, Balanced, Low }

/** Base = tanpa blur (murah). Raised & Floating = blur live lewat Haze. */
enum class GlassLayer(val blur: Dp, val fill: Float) {
    Base(0.dp, 0.09f),
    Raised(28.dp, 0.12f),
    Floating(32.dp, 0.14f),
}

@Stable
class GlassCtx(val haze: HazeState, val quality: GlassQuality, val animate: Boolean)

val LocalGlass = compositionLocalOf<GlassCtx> { error("Bungkus layar dengan GlassScaffold") }


val LocalMuvibeHazeState = compositionLocalOf<HazeState?> { null }

private val MuvibeGlassBlurStyle = HazeBlurStyle {
    backgroundColor(Color(0xFF100B1D))
    blurRadius(24.dp)
    colorEffects(listOf(HazeColorEffect.tint(Color(0xFFBDA7FF).copy(alpha = 0.16f))))
    noiseFactor(0.02f)
}

/** Apply the V5 live-glass blur to chrome outside the captured scrolling content. */
@Composable
fun Modifier.muvibeGlassBlur(): Modifier {
    val hazeState = LocalMuvibeHazeState.current ?: return this
    return hazeBlur(
        input = HazeInput.Sources(hazeState),
        style = MuvibeGlassBlurStyle,
        performanceMode = HazePerformanceMode.Default,
        expandLayerBounds = false,
    )
}

@Composable
fun rememberReduceMotion(): Boolean {
    // Keep this shared implementation platform-neutral. The host app can provide
    // a platform-specific reduced-motion policy in a later adapter.
    return remember { false }
}

@Composable
fun rememberGlassQuality(override: GlassQuality? = null): GlassQuality =
    remember(override) { override ?: GlassQuality.Balanced }

// ───────────────────────── Modifier kaca ─────────────────────────

@Composable
fun Modifier.glass(
    layer: GlassLayer = GlassLayer.Base,
    shape: Shape = RoundedCornerShape(GlassTokens.RadiusCard),
    tint: Color = Color.White,
): Modifier {
    val g = LocalGlass.current
    val radius = when (g.quality) {
        GlassQuality.High -> layer.blur
        GlassQuality.Balanced -> layer.blur * 0.6f
        GlassQuality.Low -> 0.dp
    }
    val live = layer != GlassLayer.Base && radius > 0.dp

    var m = this
    if (live && g.quality == GlassQuality.High) {
        m = m.shadow(16.dp, shape, ambientColor = Color.Black.copy(0.35f), spotColor = Color.Black.copy(0.35f))
    }
    m = m.clip(shape)
    m = if (live) {
        m.hazeBlur(
            input = HazeInput.Sources(g.haze),
            style = HazeBlurStyle {
                backgroundColor(GlassTokens.Ink)
                blurRadius(radius)
                colorEffects(listOf(HazeColorEffect.tint(tint.copy(alpha = layer.fill))))
                noiseFactor(if (g.quality == GlassQuality.High) 0.02f else 0f)
            },
            performanceMode = HazePerformanceMode.Default,
            expandLayerBounds = false,
        )
    } else {
        // Base, atau Low: fill translusen biasa. Tanpa blur = tanpa biaya GPU berarti.
        m.background(tint.copy(alpha = layer.fill + if (layer == GlassLayer.Base) 0f else 0.10f))
    }
    return m
        .border(1.dp, GlassTokens.EdgeBrush, shape)
        .drawWithCache {
            val highlight = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                endY = size.height * 0.35f,
            )
            onDrawWithContent {
                drawRect(highlight)   // highlight tepi atas, di bawah konten
                drawContent()
            }
        }
}

// ───────────────────────── Scaffold + latar orb ─────────────────────────

/**
 * orbColors : 3 warna dominan artwork (ambil dari palette, bukan blur bitmap = jauh lebih murah).
 * overlay   : tempat sheet/dialog; digambar di atas semua lapisan.
 */
@Composable
fun GlassScaffold(
    orbColors: List<Color>,
    modifier: Modifier = Modifier,
    quality: GlassQuality = rememberGlassQuality(),
    miniPlayer: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val reduce = rememberReduceMotion()
    val haze = rememberHazeState()
    val ctx = remember(haze, quality, reduce) {
        GlassCtx(haze, quality, animate = quality != GlassQuality.Low && !reduce)
    }
    CompositionLocalProvider(LocalGlass provides ctx) {
        Box(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (quality != GlassQuality.Low) Modifier.hazeSource(haze) else Modifier)
            ) {
                OrbBackground(orbColors)
                content()
            }
            if (miniPlayer != null || bottomBar != null) {
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    miniPlayer?.invoke()
                    bottomBar?.invoke()
                }
            }
            overlay()
        }
    }
}

/** Orb hanya bergerak di High. `phase` dibaca di blok draw → tidak ada recomposition. */
@Composable
fun OrbBackground(orbColors: List<Color>, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    val phase: State<Float>? = if (g.animate && g.quality == GlassQuality.High) {
        rememberInfiniteTransition(label = "orbs").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(40_000, easing = LinearEasing)),
            label = "orbPhase",
        )
    } else null

    Canvas(modifier.fillMaxSize().background(GlassTokens.BackdropBrush)) {
        val p = phase?.value ?: 0f
        orbColors.take(3).forEachIndexed { i, c ->
            val a = (p + i / 3f) * 2f * PI.toFloat()
            val center = Offset(
                size.width * (0.25f + 0.25f * i) + cos(a) * size.width * 0.08f,
                size.height * (0.20f + 0.25f * i) + sin(a) * size.height * 0.05f,
            )
            val radius = size.minDimension * 0.7f
            drawCircle(
                brush = Brush.radialGradient(listOf(c.copy(alpha = 0.50f), Color.Transparent), center, radius),
                radius = radius,
                center = center,
            )
        }
    }
}

// ───────────────────────── Teks & komponen dasar ─────────────────────────

@Composable
fun GlassText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FontWeight = FontWeight.Normal,
    color: Color = GlassTokens.TextPrimary,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign? = null,
) = Text(
    text, modifier, color = color, fontSize = size, fontWeight = weight,
    maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = textAlign,
)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    layer: GlassLayer = GlassLayer.Base,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.glass(layer).padding(16.dp), content = content)
}

@Composable
fun GlassChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .then(
                if (selected) Modifier.clip(CircleShape).background(GlassTokens.AccentBrush)
                else Modifier.glass(GlassLayer.Base, CircleShape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassText(text, size = 14.sp, weight = FontWeight.Medium)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    size: Dp = 44.dp,
) {
    Box(
        modifier.size(size).glass(GlassLayer.Base, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, desc,
            tint = if (active) GlassTokens.Lavender else GlassTokens.TextPrimary,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
fun GlassSheet(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .glass(
                GlassLayer.Raised,
                RoundedCornerShape(topStart = GlassTokens.RadiusSheet, topEnd = GlassTokens.RadiusSheet),
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.width(40.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
        Spacer(Modifier.height(16.dp))
        content()
    }
}

/** Sheet modal: scrim + geser dari bawah + tombol Back. Pakai di slot `overlay` GlassScaffold. */
@Composable
fun BoxScope.GlassModalSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    AnimatedVisibility(visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(150))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.40f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
        )
    }
    AnimatedVisibility(
        visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it },
        exit = slideOutVertically(tween(220)) { it },
    ) {
        GlassSheet(Modifier.navigationBarsPadding(), content = content)
    }
}

/** Tombol play gradien dengan spring saat ditekan (skala dibaca di graphicsLayer). */
@Composable
fun GradientPlayButton(isPlaying: Boolean, size: Dp, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "playScale",
    )
    Box(
        Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(GlassTokens.AccentBrush)
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = Color.White,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

// ───────────────────────── Navigasi bawah ─────────────────────────

data class NavItem(val label: String, val icon: ImageVector)

@Composable
fun GlassBottomNav(items: List<NavItem>, selected: Int, onSelect: (Int) -> Unit, slim: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(if (slim) 56.dp else 68.dp)
            .glass(GlassLayer.Floating, CircleShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEachIndexed { i, item ->
            val sel = i == selected
            val bgAlpha by animateFloatAsState(if (sel) 0.40f else 0f, tween(250), label = "navBg")
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(GlassTokens.AccentBrush, CircleShape, alpha = bgAlpha)
                    .clickable { onSelect(i) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    item.icon, item.label,
                    tint = if (sel) Color.White else GlassTokens.TextSecondary,
                    modifier = Modifier.size(24.dp),
                )
                if (!slim) {
                    GlassText(item.label, size = 11.sp, color = if (sel) Color.White else GlassTokens.TextSecondary)
                }
            }
        }
    }
}

// ───────────────────────── Mini player ─────────────────────────

/** Bentuk "cookie" bergelombang. Statis; rotasi dilakukan di graphicsLayer, bukan dengan membuat ulang Shape. */
class CookieShape(private val lobes: Int = 9, private val amplitude: Float = 0.05f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val steps = 120
        val path = Path()
        for (i in 0..steps) {
            val a = i / steps.toFloat() * 2f * PI.toFloat()
            val rad = r * (1f - amplitude + amplitude * cos(lobes * a))
            val x = cx + rad * cos(a)
            val y = cy + rad * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

@Composable
fun GlassMiniPlayer(
    title: String,
    artist: String,
    progress: () -> Float,          // lambda: dibaca di draw, tidak memicu recomposition
    isPlaying: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    artwork: @Composable () -> Unit,
) {
    val animate = LocalGlass.current.animate
    val cookie = remember { CookieShape() }
    val angle = remember { Animatable(0f) }
    LaunchedEffect(isPlaying, animate) {
        if (isPlaying && animate) {
            while (true) {
                angle.animateTo(angle.value + 360f, tween(12_000, easing = LinearEasing))
                angle.snapTo(angle.value % 360f)
            }
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .height(68.dp)
            .glass(GlassLayer.Floating, RoundedCornerShape(34.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 3.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(Color.White.copy(alpha = 0.18f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(
                    GlassTokens.AccentBrush, -90f, 360f * progress().coerceIn(0f, 1f), false,
                    Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            // Cookie berputar, artwork diputar balik → artwork tetap tegak. Semua di layer GPU.
            Box(
                Modifier
                    .size(42.dp)
                    .graphicsLayer { rotationZ = angle.value; shape = cookie; clip = true }
            ) {
                Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = -angle.value }) { artwork() }
            }
        }
        Column(Modifier.weight(1f)) {
            GlassText(title, size = 15.sp, weight = FontWeight.SemiBold, maxLines = 1)
            GlassText(artist, size = 13.sp, color = GlassTokens.TextSecondary, maxLines = 1)
        }
        GradientPlayButton(isPlaying, 44.dp, onToggle)
    }
}

// ───────────────────────── Baris lagu + equalizer ─────────────────────────

@Composable
fun EqualizerBars(active: Boolean, modifier: Modifier = Modifier.size(18.dp)) {
    val animate = active && LocalGlass.current.animate
    val levels: List<State<Float>>? = if (animate) {
        val t = rememberInfiniteTransition(label = "eq")
        listOf(420, 560, 480).map { d ->
            t.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(d, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "bar$d",
            )
        }
    } else null
    Canvas(modifier) {
        val bw = size.width / 5f
        for (i in 0 until 3) {
            val v = levels?.get(i)?.value ?: 0.35f
            val h = size.height * v
            drawRoundRect(GlassTokens.AccentBrush, Offset(i * 2 * bw, size.height - h), Size(bw, h), CornerRadius(bw / 2))
        }
    }
}

@Composable
fun SongRow(
    title: String,
    artist: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .fillMaxWidth()
            .then(if (active) Modifier.glass(GlassLayer.Base, shape) else Modifier.clip(shape))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))) { artwork() }
        Column(Modifier.weight(1f)) {
            GlassText(
                title, size = 16.sp, weight = FontWeight.Medium, maxLines = 1,
                color = if (active) GlassTokens.Lavender else GlassTokens.TextPrimary,
            )
            GlassText(artist, size = 13.sp, color = GlassTokens.TextSecondary, maxLines = 1)
        }
        if (active) EqualizerBars(active = true)
    }
}

// ───────────────────────── Slider & kontrol ─────────────────────────

/** progress/buffered berupa lambda → hanya canvas yang di-redraw saat posisi berubah. */
@Composable
fun GlassSlider(
    progress: () -> Float,
    buffered: () -> Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var width by remember { mutableIntStateOf(1) }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { width = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) { detectTapGestures { onSeek((it.x / width).coerceIn(0f, 1f)) } }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ -> onSeek((change.position.x / width).coerceIn(0f, 1f)) }
            }
    ) {
        val p = progress().coerceIn(0f, 1f)
        val b = buffered().coerceIn(0f, 1f)
        val h = 6.dp.toPx()
        val y = (size.height - h) / 2f
        val r = CornerRadius(h / 2f)
        drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(0f, y), Size(size.width, h), r)
        drawRoundRect(Color.White.copy(alpha = 0.30f), Offset(0f, y), Size(size.width * b, h), r)
        drawRoundRect(GlassTokens.AccentBrush, Offset(0f, y), Size((size.width * p).coerceAtLeast(h), h), r)
        drawCircle(Color.White, 8.dp.toPx(), Offset(size.width * p, size.height / 2f))
    }
}

@Composable
fun GlassControlCluster(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .glass(GlassLayer.Raised, RoundedCornerShape(40.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onShuffle) { Icon(Icons.Rounded.Shuffle, "Shuffle", tint = GlassTokens.TextSecondary) }
        IconButton(onPrev) { Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", tint = GlassTokens.TextPrimary, modifier = Modifier.size(32.dp)) }
        GradientPlayButton(isPlaying, 68.dp, onPlayPause)
        IconButton(onNext) { Icon(Icons.Rounded.SkipNext, "Berikutnya", tint = GlassTokens.TextPrimary, modifier = Modifier.size(32.dp)) }
        IconButton(onRepeat) { Icon(Icons.Rounded.Repeat, "Ulangi", tint = GlassTokens.TextSecondary) }
    }
}
