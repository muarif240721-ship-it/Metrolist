/*
 * Muvibe • Glassy V5 — PLAYER: Now Playing, Lirik, Queue
 *
 * Optimasi khusus file ini:
 * - Hanya BARIS LIRIK AKTIF yang recompose saat waktu berjalan (dikuantisasi 50 ms).
 *   Baris lain statis: hanya berubah saat indeks aktif berpindah.
 * - Blur progresif lirik memakai RenderEffect per-baris, dikuantisasi ke 4 level (0–3),
 *   dan HANYA di kualitas High. Di Balanced/Low diganti alpha + skala (gratis).
 * - Latar lirik/pemutar memakai orb dari palette artwork, bukan blur bitmap artwork.
 * - Label waktu dipisah ke composable sendiri agar slider dan layar tidak ikut recompose.
 */
package com.metrolist.shared.ui.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlin.math.abs

// ───────────────────────── Model ─────────────────────────

data class Track(val title: String, val artist: String, val durationMs: Long)

data class LyricWord(val text: String, val startMs: Long, val endMs: Long)

data class LyricLine(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val words: List<LyricWord> = emptyList(),   // kosong = sinkron per baris
    val romanization: String? = null,
    val translation: String? = null,
)

data class QueueItem(val id: String, val title: String, val artist: String)

fun formatTime(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

// ───────────────────────── Now Playing ─────────────────────────

class NowPlayingActions(
    val onBack: () -> Unit = {},
    val onToggle: () -> Unit = {},
    val onPrev: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onRepeat: () -> Unit = {},
    val onSeek: (Float) -> Unit = {},
    val onLike: () -> Unit = {},
    val onLyrics: () -> Unit = {},
    val onQueue: () -> Unit = {},
    val onSleep: () -> Unit = {},
    val onEq: () -> Unit = {},
    val onTogether: () -> Unit = {},
)

@Composable
private fun TimeLabels(positionMs: () -> Long, durationMs: Long) {
    // Hanya composable kecil ini yang recompose tiap detik.
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        GlassText(formatTime(positionMs()), size = 12.sp, color = GlassTokens.TextSecondary)
        GlassText(formatTime(durationMs), size = 12.sp, color = GlassTokens.TextSecondary)
    }
}

@Composable
fun NowPlayingScreen(
    track: Track,
    isPlaying: Boolean,
    liked: Boolean,
    positionMs: () -> Long,
    bufferedFraction: () -> Float,
    lyricPeek: String?,
    orbColors: List<Color>,
    actions: NowPlayingActions,
    overlay: @Composable BoxScope.() -> Unit = {},
    artwork: @Composable () -> Unit,
) {
    // Elemen kaca live (kluster kontrol) ditaruh di slot bottomBar, di LUAR sumber blur,
    // supaya tidak ada efek blur yang bersarang di dalam sumbernya sendiri.
    GlassScaffold(
        orbColors = orbColors,
        overlay = overlay,
        bottomBar = {
            Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassControlCluster(isPlaying, actions.onToggle, actions.onPrev, actions.onNext, actions.onShuffle, actions.onRepeat)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    GlassIconButton(Icons.Rounded.Subject, "Lirik", actions.onLyrics)
                    GlassIconButton(Icons.Rounded.QueueMusic, "Antrean", actions.onQueue)
                    GlassIconButton(Icons.Rounded.Bedtime, "Sleep timer", actions.onSleep)
                    GlassIconButton(Icons.Rounded.Equalizer, "Equalizer", actions.onEq)
                    GlassIconButton(Icons.Rounded.Group, "Listen Together", actions.onTogether)
                }
                if (lyricPeek != null) {
                    GlassCard(Modifier.fillMaxWidth().clickable(onClick = actions.onLyrics)) {
                        GlassText(lyricPeek, size = 16.sp, weight = FontWeight.SemiBold, maxLines = 2)
                    }
                }
            }
        },
    ) {
        val quality = LocalGlass.current.quality
        val artShape = RoundedCornerShape(32.dp)
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 250.dp),   // ruang untuk bottomBar
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Rounded.KeyboardArrowDown, "Tutup", actions.onBack)
                GlassText(
                    "Now playing", Modifier.weight(1f), size = 15.sp,
                    weight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                )
                GlassIconButton(Icons.Rounded.MoreVert, "Menu", {})
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    // Glow berwarna hanya di High (shadow besar relatif mahal).
                    .then(
                        if (quality == GlassQuality.High)
                            Modifier.shadow(48.dp, artShape, ambientColor = GlassTokens.Lavender.copy(0.6f), spotColor = GlassTokens.Lavender.copy(0.6f))
                        else Modifier
                    )
                    .clip(artShape)
            ) { artwork() }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    GlassText(track.title, size = 24.sp, weight = FontWeight.Bold, maxLines = 1)
                    GlassText(track.artist, size = 16.sp, color = GlassTokens.TextSecondary, maxLines = 1)
                }
                GlassIconButton(
                    if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    "Suka", actions.onLike, active = liked,
                )
            }
            Spacer(Modifier.height(8.dp))
            GlassSlider(
                progress = { positionMs().toFloat() / track.durationMs },
                buffered = bufferedFraction,
                onSeek = actions.onSeek,
            )
            TimeLabels(positionMs, track.durationMs)
        }
    }
}

// ───────────────────────── Lirik ─────────────────────────

@Composable
private fun ActiveLyricText(line: LyricLine, positionMs: () -> Long) {
    // Kuantisasi 50 ms: recomposition maksimal 20x/detik, hanya untuk baris ini.
    val pos by remember(line) { derivedStateOf { (positionMs() / 50L) * 50L } }
    val dim = Color.White.copy(alpha = 0.45f)
    val text = remember(line, pos) {
        buildAnnotatedString {
            if (line.words.isEmpty()) {
                val span = (line.endMs - line.startMs).coerceAtLeast(1)
                val f = ((pos - line.startMs).toFloat() / span).coerceIn(0f, 1f)
                val split = (line.text.length * f).toInt()
                withStyle(SpanStyle(color = Color.White)) { append(line.text.substring(0, split)) }
                withStyle(SpanStyle(color = dim)) { append(line.text.substring(split)) }
            } else {
                line.words.forEachIndexed { i, w ->
                    val span = (w.endMs - w.startMs).coerceAtLeast(1)
                    val f = ((pos - w.startMs).toFloat() / span).coerceIn(0f, 1f)
                    withStyle(SpanStyle(color = lerp(dim, Color.White, f))) {
                        append(w.text)
                        if (i < line.words.lastIndex) append(" ")
                    }
                }
            }
        }
    }
    Text(text, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
}

@Composable
private fun LyricLineItem(
    line: LyricLine,
    distance: Int,
    positionMs: () -> Long,
    showTranslation: Boolean,
    blurEnabled: Boolean,
    onClick: () -> Unit,
) {
    val active = distance == 0
    val alpha by animateFloatAsState(
        when (distance) { 0 -> 1f; 1 -> 0.55f; 2 -> 0.38f; else -> 0.25f }, tween(250), label = "lyricAlpha",
    )
    val scale by animateFloatAsState(if (active) 1f else 0.94f, tween(250), label = "lyricScale")
    // Blur dikuantisasi 0..3 (≈0–4.5dp) supaya RenderEffect hanya berubah di batas indeks.
    val blurPx = if (blurEnabled) with(LocalDensity.current) { (minOf(distance, 3) * 1.5f).dp.toPx() } else 0f

    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0.5f)
                renderEffect = if (blurPx > 0f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        if (active) ActiveLyricText(line, positionMs)
        else Text(line.text, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
        line.romanization?.let { GlassText(it, size = 15.sp, color = GlassTokens.TextSecondary) }
        if (showTranslation) line.translation?.let { GlassText(it, size = 15.sp, color = GlassTokens.Lavender) }
    }
}

@Composable
fun LyricsScreen(
    title: String,
    lines: List<LyricLine>,
    durationMs: Long,
    isPlaying: Boolean,
    positionMs: () -> Long,
    showTranslation: Boolean,
    offsetMs: Int,
    orbColors: List<Color>,
    onToggleTranslation: () -> Unit,
    onOffsetChange: (Int) -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onBack: () -> Unit,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    GlassScaffold(
        orbColors = orbColors,
        overlay = overlay,
        // Bar bawah = satu-satunya lapisan blur live di layar ini (di luar sumber blur).
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .glass(GlassLayer.Floating, RoundedCornerShape(36.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GradientPlayButton(isPlaying, 48.dp, onTogglePlay)
                GlassSlider(
                    progress = { positionMs().toFloat() / durationMs },
                    buffered = { 0f },
                    onSeek = { onSeekTo((it * durationMs).toLong()) },
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        val listState = rememberLazyListState()
        val blurEnabled = LocalGlass.current.quality == GlassQuality.High
        val activeIndex by remember(lines) {
            derivedStateOf { lines.indexOfLast { it.startMs <= positionMs() + offsetMs } }
        }

        LaunchedEffect(activeIndex) {
            if (activeIndex >= 0 && !listState.isScrollInProgress) {
                val centerOffset = (listState.layoutInfo.viewportSize.height * 0.30f).toInt()
                listState.animateScrollToItem(activeIndex, -centerOffset)
            }
        }

        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 140.dp, bottom = 260.dp),
            ) {
                itemsIndexed(lines, key = { i, l -> "${l.startMs}-$i" }) { i, line ->
                    LyricLineItem(
                        line = line,
                        distance = if (activeIndex < 0) 9 else abs(i - activeIndex),
                        positionMs = positionMs,
                        showTranslation = showTranslation,
                        blurEnabled = blurEnabled,
                        onClick = { onSeekTo(line.startMs) },
                    )
                }
            }

            // Bar atas: kaca Base (tanpa blur) agar scroll lirik tetap ringan.
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassIconButton(Icons.Rounded.KeyboardArrowDown, "Tutup", onBack)
                GlassText(title, Modifier.weight(1f), size = 15.sp, weight = FontWeight.SemiBold, maxLines = 1)
                Row(
                    Modifier.height(44.dp).glass(GlassLayer.Base, CircleShape).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { onOffsetChange(offsetMs - 500) }) { Icon(Icons.Rounded.Remove, "−0.5s", tint = GlassTokens.TextPrimary) }
                    GlassText(if (offsetMs == 0) "Sync" else "${offsetMs / 1000f}s", size = 12.sp, color = GlassTokens.TextSecondary)
                    IconButton(onClick = { onOffsetChange(offsetMs + 500) }) { Icon(Icons.Rounded.Add, "+0.5s", tint = GlassTokens.TextPrimary) }
                }
                GlassIconButton(Icons.Rounded.Translate, "Terjemahan", onToggleTranslation, active = showTranslation)
            }
        }
    }
}

// ───────────────────────── Queue ─────────────────────────

/**
 * Konten untuk GlassModalSheet. Drag-reorder: pasang library reorderable
 * (mis. sh.calvin.reorderable) pada ikon DragHandle di bawah.
 */
@Composable
fun ColumnScope.QueueSheetContent(
    items: List<QueueItem>,
    currentId: String,
    locked: Boolean,
    onLockToggle: () -> Unit,
    onItemClick: (QueueItem) -> Unit,
    onRemove: (QueueItem) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GlassText("Antrean", Modifier.weight(1f), size = 20.sp, weight = FontWeight.Bold)
        GlassText("${items.size} lagu", size = 13.sp, color = GlassTokens.TextSecondary)
        IconButton(onLockToggle) {
            Icon(
                if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, "Kunci antrean",
                tint = if (locked) GlassTokens.Lavender else GlassTokens.TextSecondary,
            )
        }
    }
    LazyColumn(Modifier.heightIn(max = 420.dp)) {
        items(items, key = { it.id }, contentType = { "queue-row" }) { item ->
            val current = item.id == currentId
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onItemClick(item) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.DragHandle, "Geser", tint = GlassTokens.TextSecondary.copy(alpha = if (locked) 0.25f else 0.6f))
                Column(Modifier.weight(1f)) {
                    GlassText(
                        item.title, size = 15.sp, weight = FontWeight.Medium, maxLines = 1,
                        color = if (current) GlassTokens.Lavender else GlassTokens.TextPrimary,
                    )
                    GlassText(item.artist, size = 12.sp, color = GlassTokens.TextSecondary, maxLines = 1)
                }
                if (current) EqualizerBars(active = true)
                else if (!locked) IconButton(onClick = { onRemove(item) }) {
                    Icon(Icons.Rounded.Close, "Hapus", tint = GlassTokens.TextSecondary)
                }
            }
        }
    }
}
