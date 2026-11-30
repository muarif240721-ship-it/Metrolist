@file:OptIn(ExperimentalLayoutApi::class)

/*
 * Muvibe • Glassy V5 — SHEETS: Sleep timer, Equalizer, Listen Together
 * Semua dipakai sebagai konten GlassModalSheet (lihat GlassyV5Core.kt).
 *
 * Optimasi: isi sheet hanya memakai lapisan Base (tanpa blur). Satu-satunya blur live
 * adalah permukaan sheet itu sendiri (Raised), jadi total blur di layar tetap rendah.
 */
package com.metrolist.shared.ui.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.min

// ───────────────────────── Kontrol kecil ─────────────────────────

@Composable
fun GlassSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val progress by animateFloatAsState(if (checked) 1f else 0f, tween(200), label = "switch")
    val track: Brush = if (checked) GlassTokens.AccentBrush else SolidColor(Color.White.copy(alpha = 0.18f))
    Box(
        Modifier
            .size(52.dp, 30.dp)
            .clip(CircleShape)
            .background(track)
            .clickable { onChange(!checked) },
    ) {
        Box(
            Modifier
                // dibaca di fase layout → tidak recompose saat animasi
                .offset { IntOffset((2.dp + 22.dp * progress).roundToPx(), 2.dp.roundToPx()) }
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** Slider vertikal untuk band equalizer; nilai tengah = 0 dB, isi digambar dari tengah. */
@Composable
fun GlassVerticalSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var h by remember { mutableIntStateOf(1) }
    fun toValue(y: Float): Float {
        val f = 1f - (y / h).coerceIn(0f, 1f)
        return range.start + f * (range.endInclusive - range.start)
    }
    Canvas(
        modifier
            .width(36.dp)
            .onSizeChanged { h = it.height.coerceAtLeast(1) }
            .pointerInput(Unit) { detectTapGestures { onChange(toValue(it.y)) } }
            .pointerInput(Unit) { detectVerticalDragGestures { change, _ -> onChange(toValue(change.position.y)) } }
    ) {
        val trackW = 6.dp.toPx()
        val x = size.width / 2f - trackW / 2f
        val f = (value - range.start) / (range.endInclusive - range.start)
        val y = size.height * (1f - f)
        val mid = size.height / 2f
        drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(x, 0f), Size(trackW, size.height), CornerRadius(trackW / 2f))
        drawRoundRect(GlassTokens.AccentBrush, Offset(x, min(y, mid)), Size(trackW, abs(y - mid).coerceAtLeast(trackW / 2f)), CornerRadius(trackW / 2f))
        drawCircle(Color.White, 9.dp.toPx(), Offset(size.width / 2f, y))
    }
}

@Composable
fun Avatar(name: String, size: androidx.compose.ui.unit.Dp = 44.dp, host: Boolean = false) {
    val palette = listOf(
        listOf(GlassTokens.Violet, GlassTokens.Rose),
        listOf(GlassTokens.Cyan, GlassTokens.Violet),
        listOf(GlassTokens.Rose, GlassTokens.Lavender),
    )
    val colors = palette[name.hashCode().mod(palette.size)]
    Box(
        Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center,
    ) {
        GlassText(name.take(1).uppercase(), size = (size.value * 0.4f).sp, weight = FontWeight.Bold, color = Color.White)
        if (host) {
            Box(Modifier.align(Alignment.BottomEnd).size(size * 0.32f).clip(CircleShape).background(GlassTokens.Ink)) {
                Icon(Icons.Rounded.Star, "Host", tint = GlassTokens.Lavender, modifier = Modifier.fillMaxSize().padding(2.dp))
            }
        }
    }
}

// ───────────────────────── Sleep timer ─────────────────────────

@Composable
fun ColumnScope.SleepTimerSheetContent(
    remainingLabel: String?,          // mis. "12:30", null jika timer tidak aktif
    fadeOut: Boolean,
    onFadeOutChange: (Boolean) -> Unit,
    onPickMinutes: (Int) -> Unit,
    onEndOfSong: () -> Unit,
    onCancel: () -> Unit,
) {
    GlassText("Sleep timer", Modifier.fillMaxWidth(), size = 20.sp, weight = FontWeight.Bold)
    if (remainingLabel != null) {
        Spacer(Modifier.height(4.dp))
        GlassText("Sisa: $remainingLabel", Modifier.fillMaxWidth(), size = 14.sp, color = GlassTokens.Lavender)
    }
    Spacer(Modifier.height(16.dp))
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(5, 10, 15, 30, 45, 60).forEach { m -> GlassChip("$m menit", false) { onPickMinutes(m) } }
        GlassChip("Akhir lagu", false, onEndOfSong)
    }
    Spacer(Modifier.height(20.dp))
    Row(
        Modifier.fillMaxWidth().glass(GlassLayer.Base, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            GlassText("Fade out di menit terakhir", size = 15.sp, weight = FontWeight.Medium)
            GlassText("Volume turun perlahan sebelum berhenti", size = 12.sp, color = GlassTokens.TextSecondary)
        }
        GlassSwitch(fadeOut, onFadeOutChange)
    }
    if (remainingLabel != null) {
        Spacer(Modifier.height(12.dp))
        GlassChip("Batalkan timer", false, onCancel)
    }
    Spacer(Modifier.height(12.dp))
}

// ───────────────────────── Equalizer ─────────────────────────

@Composable
fun ColumnScope.EqualizerSheetContent(
    bandLabels: List<String>,         // mis. ["60", "230", "910", "3.6k", "14k"]
    bands: List<Float>,               // dB, -12..12
    presets: List<String>,
    selectedPreset: String?,
    onPreset: (String) -> Unit,
    onBandChange: (Int, Float) -> Unit,
) {
    GlassText("Equalizer", Modifier.fillMaxWidth(), size = 20.sp, weight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(presets, key = { it }) { p -> GlassChip(p, p == selectedPreset) { onPreset(p) } }
    }
    Spacer(Modifier.height(20.dp))
    Row(
        Modifier.fillMaxWidth().glass(GlassLayer.Base, RoundedCornerShape(24.dp)).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        bandLabels.forEachIndexed { i, label ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GlassText(
                    "%+.0f".format(bands[i]), size = 12.sp, color = GlassTokens.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                GlassVerticalSlider(
                    value = bands[i], range = -12f..12f,
                    onChange = { onBandChange(i, it) },
                    modifier = Modifier.height(160.dp),
                )
                Spacer(Modifier.height(8.dp))
                GlassText("$label Hz", size = 11.sp, color = GlassTokens.TextSecondary)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
}

// ───────────────────────── Listen Together ─────────────────────────

data class Participant(val id: String, val name: String, val isHost: Boolean = false)

@Composable
fun ColumnScope.ListenTogetherSheetContent(
    roomCode: String,                       // 8 karakter
    nowPlaying: String,
    participants: List<Participant>,
    pending: List<Participant>,
    isHost: Boolean,
    onCopyCode: () -> Unit,
    onApprove: (Participant) -> Unit,
    onReject: (Participant) -> Unit,
    onEnd: () -> Unit,
) {
    GlassText("Listen Together", Modifier.fillMaxWidth(), size = 20.sp, weight = FontWeight.Bold)
    GlassText("Dengarkan musik bareng teman secara real-time.", Modifier.fillMaxWidth(), size = 13.sp, color = GlassTokens.TextSecondary)
    Spacer(Modifier.height(16.dp))

    // Kode ruangan: 2 blok × 4 karakter
    Row(
        Modifier.fillMaxWidth().glass(GlassLayer.Base, RoundedCornerShape(24.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            GlassText("Kode ruangan", size = 12.sp, color = GlassTokens.TextSecondary)
            GlassText(
                roomCode.chunked(4).joinToString("  "),
                size = 26.sp, weight = FontWeight.Bold,
            )
        }
        IconButton(onCopyCode) { Icon(Icons.Rounded.ContentCopy, "Salin kode", tint = GlassTokens.Lavender) }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        Modifier.fillMaxWidth().glass(GlassLayer.Base, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        EqualizerBars(active = true)
        Column {
            GlassText("Sedang diputar untuk semua", size = 12.sp, color = GlassTokens.TextSecondary)
            GlassText(nowPlaying, size = 15.sp, weight = FontWeight.SemiBold, maxLines = 1)
        }
    }

    Spacer(Modifier.height(16.dp))
    GlassText("Peserta (${participants.size})", Modifier.fillMaxWidth(), size = 14.sp, weight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(participants, key = { it.id }) { p ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(p.name, 48.dp, p.isHost)
                GlassText(p.name, size = 11.sp, color = GlassTokens.TextSecondary, maxLines = 1, modifier = Modifier.widthIn(max = 56.dp))
            }
        }
    }

    if (isHost && pending.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        GlassText("Menunggu persetujuan", Modifier.fillMaxWidth(), size = 14.sp, weight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        pending.forEach { p ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Avatar(p.name, 36.dp)
                GlassText(p.name, Modifier.weight(1f), size = 15.sp)
                GlassIconButton(Icons.Rounded.Close, "Tolak", { onReject(p) }, size = 40.dp)
                GlassIconButton(Icons.Rounded.Check, "Setujui", { onApprove(p) }, active = true, size = 40.dp)
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassTokens.Rose.copy(alpha = 0.18f))
            .clickable(onClick = onEnd)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassText(if (isHost) "Akhiri sesi" else "Keluar", size = 15.sp, weight = FontWeight.SemiBold, color = GlassTokens.Rose)
    }
    Spacer(Modifier.height(12.dp))
}
