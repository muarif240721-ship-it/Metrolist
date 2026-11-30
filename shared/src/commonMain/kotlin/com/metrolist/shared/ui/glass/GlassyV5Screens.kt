@file:OptIn(ExperimentalLayoutApi::class)

/*
 * Muvibe • Glassy V5 — SCREENS: Home, Search, Library, Profile + demo penyambung semua layar.
 *
 * Optimasi khusus file ini:
 * - Semua kartu/baris/ubin di dalam list memakai lapisan Base (tanpa blur) → scroll tetap mulus.
 * - Blur live hanya di mini player, nav bawah, kluster kontrol, dan sheet (di luar sumber blur).
 * - Semua item lazy punya `key` dan `contentType` supaya recomposition & reuse efisien.
 * - Cover memakai brush statis yang dibuat sekali (top-level), bukan dibuat ulang tiap item.
 * - Ganti CoverArt dengan AsyncImage (Coil) + ukuran thumbnail kecil (mis. 256px) untuk list.
 */
package com.metrolist.shared.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ───────────────────────── Util ─────────────────────────

/** Ruang di bawah list agar konten tidak tertutup mini player + nav melayang. */
val FloatingBottomPadding = 220.dp

@Composable
private fun topInset(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

private val coverBrushes = listOf(
    Brush.linearGradient(listOf(GlassTokens.Violet, GlassTokens.Rose)),
    Brush.linearGradient(listOf(GlassTokens.Cyan, GlassTokens.Violet)),
    Brush.linearGradient(listOf(GlassTokens.Rose, GlassTokens.Lavender)),
    Brush.linearGradient(listOf(GlassTokens.Lavender, GlassTokens.Cyan)),
)

/** Placeholder cover. Ganti dengan AsyncImage(model = url, ...) milik Anda. */
@Composable
fun CoverArt(seed: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier.background(coverBrushes[seed.mod(coverBrushes.size)]))
}

@Composable
private fun SectionTitle(text: String) {
    GlassText(text, Modifier.padding(horizontal = 20.dp), size = 20.sp, weight = FontWeight.Bold)
}

@Composable
private fun CoverCard(seed: Int, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(shape).border(1.dp, GlassTokens.EdgeBrush, shape)) {
            CoverArt(seed)
        }
        Spacer(Modifier.height(8.dp))
        GlassText(title, size = 15.sp, weight = FontWeight.Medium, maxLines = 1)
        GlassText(subtitle, size = 12.sp, color = GlassTokens.TextSecondary, maxLines = 1)
    }
}

// ───────────────────────── Home ─────────────────────────

@Composable
fun HomeScreen(activeSong: Int, onPlay: (Int) -> Unit, onOpenWrapped: () -> Unit = {}) {
    val moods = remember { listOf("Energize", "Relax", "Focus", "Party", "Workout") }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topInset() + 16.dp, bottom = FloatingBottomPadding),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "hello", contentType = "header") {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    GlassText("Selamat malam", size = 30.sp, weight = FontWeight.Bold)
                    GlassText("All Your Music. One Vibe.", size = 14.sp, color = GlassTokens.TextSecondary)
                }
                Avatar("M", 44.dp)
            }
        }
        item(key = "chips", contentType = "chips") {
            var sel by remember { mutableIntStateOf(0) }
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(moods.size, key = { it }) { i -> GlassChip(moods[i], sel == i) { sel = i } }
            }
        }
        item(key = "wrapped", contentType = "hero") {
            val shape = RoundedCornerShape(28.dp)
            Column(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(GlassTokens.Violet.copy(0.55f), GlassTokens.Rose.copy(0.35f))))
                    .border(1.dp, GlassTokens.EdgeBrush, shape)
                    .clickable(onClick = onOpenWrapped)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GlassText("Muvibe Wrapped", size = 13.sp, color = GlassTokens.TextSecondary)
                GlassText("Tahun musikmu sudah siap", size = 22.sp, weight = FontWeight.Bold)
                GlassText("Lihat dan bagikan ringkasannya.", size = 14.sp, color = GlassTokens.TextSecondary)
            }
        }
        item(key = "quick-t", contentType = "title") { SectionTitle("Pilihan cepat") }
        item(key = "quick", contentType = "row") {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(6, key = { it }) { i -> CoverCard(i, "Mix ${i + 1}", "Untukmu", Modifier.width(150.dp)) { onPlay(i) } }
            }
        }
        item(key = "charts-t", contentType = "title") { SectionTitle("Tangga lagu") }
        items(6, key = { "song$it" }, contentType = { "song" }) { i ->
            SongRow(
                title = "Judul Lagu ${i + 1}", artist = "Nama Artis", active = i == activeSong,
                onClick = { onPlay(i) }, modifier = Modifier.padding(horizontal = 12.dp),
            ) { CoverArt(i) }
        }
    }
}

// ───────────────────────── Search ─────────────────────────

@Composable
fun GlassSearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(52.dp).glass(GlassLayer.Base, CircleShape).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Rounded.Search, "Cari", tint = GlassTokens.TextSecondary)
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = GlassTokens.TextPrimary, fontSize = 16.sp),
            cursorBrush = SolidColor(GlassTokens.Lavender),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                if (query.isEmpty()) GlassText("Cari lagu, artis, podcast", size = 16.sp, color = GlassTokens.TextSecondary)
                inner()
            },
        )
        Icon(Icons.Rounded.Mic, "Pencarian suara", tint = GlassTokens.Lavender)
    }
}

@Composable
private fun MoodTile(label: String, seed: Int) {
    val shape = RoundedCornerShape(24.dp)
    val palette = listOf(GlassTokens.Violet, GlassTokens.Rose, GlassTokens.Cyan, GlassTokens.Lavender)
    val c = palette[seed.mod(palette.size)]
    Box(
        Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(c.copy(alpha = 0.55f), c.copy(alpha = 0.15f))))
            .border(1.dp, GlassTokens.EdgeBrush, shape)
            .padding(16.dp),
        contentAlignment = Alignment.BottomStart,
    ) { GlassText(label, size = 16.sp, weight = FontWeight.SemiBold) }
}

@Composable
fun SearchScreen(onPlay: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    val tiles = remember { listOf("Pop", "Hip-hop", "Rock", "Jazz", "Lo-fi", "Dangdut", "K-pop", "Indie", "EDM", "Akustik") }
    val recent = remember { listOf("lo-fi malam", "indie lokal", "podcast musik") }
    Column(Modifier.fillMaxSize().padding(top = topInset() + 12.dp)) {
        GlassSearchBar(query, { query = it }, Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))
        if (query.isBlank()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = FloatingBottomPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "recent-t") {
                    GlassText("Pencarian terakhir", size = 18.sp, weight = FontWeight.Bold)
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "recent") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recent.forEach { r -> GlassChip(r, false) { query = r } }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "mood-t") {
                    GlassText("Mood & genre", size = 18.sp, weight = FontWeight.Bold)
                }
                items(tiles.size, key = { "tile$it" }) { i -> MoodTile(tiles[i], i) }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = FloatingBottomPadding)) {
                items(5, key = { "res$it" }, contentType = { "song" }) { i ->
                    SongRow("$query ${i + 1}", "Nama Artis", active = false, onClick = { onPlay(i) }) { CoverArt(i + 1) }
                }
            }
        }
    }
}

// ───────────────────────── Library ─────────────────────────

@Composable
fun LibraryScreen(onOpen: (Int) -> Unit) {
    val filters = remember { listOf("Playlist", "Lagu", "Album", "Artis", "Podcast") }
    val entries = remember {
        listOf(
            "Disukai" to "128 lagu", "Diunduh" to "42 lagu", "Cache" to "310 lagu", "Unggahan" to "7 lagu",
            "Top 100" to "100 lagu", "Santai Malam" to "24 lagu", "Fokus" to "56 lagu", "Road Trip" to "38 lagu",
        )
    }
    var sel by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().padding(top = topInset() + 12.dp)) {
        GlassText("Pustaka", Modifier.padding(horizontal = 20.dp), size = 30.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters.size, key = { it }) { i -> GlassChip(filters[i], sel == i) { sel = i } }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Sort, "Urutkan", tint = GlassTokens.TextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            GlassText("Terakhir diperbarui", size = 13.sp, color = GlassTokens.TextSecondary)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = FloatingBottomPadding),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(entries.size, key = { entries[it].first }) { i ->
                CoverCard(i, entries[i].first, entries[i].second) { onOpen(i) }
            }
        }
    }
}

// ───────────────────────── Profile ─────────────────────────

@Composable
private fun WeeklyBars(values: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val gap = 10.dp.toPx()
        val bw = (size.width - gap * (values.size - 1)) / values.size
        values.forEachIndexed { i, v ->
            val h = (size.height * v).coerceAtLeast(bw / 2f)
            drawRoundRect(
                GlassTokens.AccentBrush,
                Offset(i * (bw + gap), size.height - h),
                Size(bw, h),
                CornerRadius(bw / 2f),
            )
        }
    }
}

@Composable
fun ProfileScreen() {
    val week = remember { listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 1f, 0.3f) }
    val menu = remember {
        listOf(
            Icons.Rounded.History to "Riwayat",
            Icons.Rounded.Download to "Unduhan",
            Icons.Rounded.BarChart to "Statistik",
            Icons.Rounded.Settings to "Pengaturan",
        )
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topInset() + 16.dp, bottom = FloatingBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Avatar("M", 64.dp)
                    Column {
                        GlassText("Pengguna Muvibe", size = 20.sp, weight = FontWeight.Bold)
                        GlassText("Muvibe beta", size = 13.sp, color = GlassTokens.TextSecondary)
                    }
                }
            }
        }
        item(key = "stats") {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassText("Kebiasaan mendengar", size = 16.sp, weight = FontWeight.SemiBold)
                    WeeklyBars(week, Modifier.fillMaxWidth().height(96.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("S", "S", "R", "K", "J", "S", "M").forEach {
                            GlassText(it, size = 11.sp, color = GlassTokens.TextSecondary)
                        }
                    }
                }
            }
        }
        items(menu, key = { it.second }) { (icon, label) ->
            GlassCard(Modifier.fillMaxWidth().clickable { }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(icon, label, tint = GlassTokens.Lavender)
                    GlassText(label, Modifier.weight(1f), size = 16.sp, weight = FontWeight.Medium)
                    Icon(Icons.Rounded.ChevronRight, null, tint = GlassTokens.TextSecondary)
                }
            }
        }
    }
}

// ───────────────────────── Demo: semua layar tersambung ─────────────────────────

private enum class Screen { Tabs, Player, Lyrics }
private enum class Sheet { None, Queue, Sleep, Eq, Together }

private fun lyricLine(text: String, start: Long, dur: Long, translation: String?): LyricLine {
    val ws = text.split(" ")
    val per = dur / ws.size
    return LyricLine(
        text, start, start + dur,
        words = ws.mapIndexed { i, w -> LyricWord(w, start + i * per, start + (i + 1) * per) },
        translation = translation,
    )
}

private fun sampleLyrics() = (0 until 14).map { i ->
    lyricLine("Baris lirik contoh nomor ${i + 1} di sini", 38_000L + i * 4_000L, 3_800L, "Terjemahan baris ${i + 1}")
}

private fun presetBands(name: String): List<Float> = when (name) {
    "Bass" -> listOf(6f, 4f, 0f, -1f, -2f)
    "Vocal" -> listOf(-2f, 0f, 4f, 3f, 0f)
    "Treble" -> listOf(-2f, -1f, 0f, 4f, 6f)
    else -> listOf(0f, 0f, 0f, 0f, 0f)
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
fun GlassyV5Demo() {
    var tab by remember { mutableIntStateOf(0) }
    var screen by remember { mutableStateOf(Screen.Tabs) }
    var sheet by remember { mutableStateOf(Sheet.None) }
    var playing by remember { mutableStateOf(true) }
    var liked by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(42_000L) }
    var showTranslation by remember { mutableStateOf(true) }
    var lyricOffset by remember { mutableIntStateOf(0) }
    var queueLocked by remember { mutableStateOf(false) }
    var currentId by remember { mutableStateOf("q0") }
    var fadeOut by remember { mutableStateOf(true) }
    var preset by remember { mutableStateOf<String?>("Flat") }
    val bands = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f) }
    val queue = remember { mutableStateListOf<QueueItem>().apply { repeat(6) { add(QueueItem("q$it", "Judul Lagu ${it + 1}", "Nama Artis")) } } }
    val participants = remember { mutableStateListOf(Participant("me", "Kamu", isHost = true), Participant("p0", "Sinta")) }
    val pending = remember { mutableStateListOf(Participant("p1", "Rani"), Participant("p2", "Dimas")) }
    val track = remember { Track("Midnight Drive", "Nama Artis", 215_000L) }
    val orbs = remember { listOf(GlassTokens.Violet, GlassTokens.Rose, GlassTokens.Cyan) }
    val lyrics = remember { sampleLyrics() }
    val nav = remember {
        listOf(
            NavItem("Home", Icons.Rounded.Home), NavItem("Search", Icons.Rounded.Search),
            NavItem("Library", Icons.Rounded.LibraryMusic), NavItem("Profile", Icons.Rounded.Person),
        )
    }

    LaunchedEffect(playing) {
        while (playing) { delay(100); position = (position + 100) % track.durationMs }
    }

    val actions = NowPlayingActions(
        onBack = { screen = Screen.Tabs },
        onToggle = { playing = !playing },
        onSeek = { position = (it * track.durationMs).toLong() },
        onLike = { liked = !liked },
        onLyrics = { screen = Screen.Lyrics },
        onQueue = { sheet = Sheet.Queue },
        onSleep = { sheet = Sheet.Sleep },
        onEq = { sheet = Sheet.Eq },
        onTogether = { sheet = Sheet.Together },
    )

    // Satu definisi sheet dipakai di semua scaffold lewat slot overlay.
    val sheets: @Composable BoxScope.() -> Unit = {
        val close = { sheet = Sheet.None }
        GlassModalSheet(sheet == Sheet.Queue, close) {
            QueueSheetContent(
                queue, currentId, queueLocked,
                onLockToggle = { queueLocked = !queueLocked },
                onItemClick = { currentId = it.id },
                onRemove = { queue.remove(it) },
            )
        }
        GlassModalSheet(sheet == Sheet.Sleep, close) {
            SleepTimerSheetContent(
                remainingLabel = null, fadeOut = fadeOut, onFadeOutChange = { fadeOut = it },
                onPickMinutes = { close() }, onEndOfSong = { close() }, onCancel = { close() },
            )
        }
        GlassModalSheet(sheet == Sheet.Eq, close) {
            EqualizerSheetContent(
                bandLabels = listOf("60", "230", "910", "3.6k", "14k"),
                bands = bands,
                presets = listOf("Flat", "Bass", "Vocal", "Treble"),
                selectedPreset = preset,
                onPreset = { p -> preset = p; presetBands(p).forEachIndexed { i, v -> bands[i] = v } },
                onBandChange = { i, v -> bands[i] = v; preset = null },
            )
        }
        GlassModalSheet(sheet == Sheet.Together, close) {
            ListenTogetherSheetContent(
                roomCode = "K7M2Q9XP", nowPlaying = track.title,
                participants = participants, pending = pending, isHost = true,
                onCopyCode = {},
                onApprove = { pending.remove(it); participants.add(it) },
                onReject = { pending.remove(it) },
                onEnd = close,
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        GlassScaffold(
            orbColors = orbs,
            miniPlayer = {
                GlassMiniPlayer(
                    title = track.title, artist = track.artist,
                    progress = { position.toFloat() / track.durationMs },
                    isPlaying = playing, onToggle = { playing = !playing },
                    onClick = { screen = Screen.Player },
                ) { CoverArt(0) }
            },
            bottomBar = { GlassBottomNav(nav, tab, { tab = it }) },
            overlay = { if (screen == Screen.Tabs) sheets() },
        ) {
            when (tab) {
                0 -> HomeScreen(activeSong = 1, onPlay = { screen = Screen.Player })
                1 -> SearchScreen(onPlay = { screen = Screen.Player })
                2 -> LibraryScreen(onOpen = {})
                else -> ProfileScreen()
            }
        }

        AnimatedVisibility(
            screen == Screen.Player,
            enter = slideInVertically { it }, exit = slideOutVertically { it },
        ) {
            NowPlayingScreen(
                track = track, isPlaying = playing, liked = liked,
                positionMs = { position }, bufferedFraction = { 0.6f },
                lyricPeek = "Baris lirik contoh nomor 2 di sini",
                orbColors = orbs, actions = actions, overlay = sheets,
            ) { CoverArt(0) }
        }

        AnimatedVisibility(
            screen == Screen.Lyrics,
            enter = slideInVertically { it }, exit = slideOutVertically { it },
        ) {
            LyricsScreen(
                title = track.title, lines = lyrics, durationMs = track.durationMs,
                isPlaying = playing, positionMs = { position },
                showTranslation = showTranslation, offsetMs = lyricOffset, orbColors = orbs,
                onToggleTranslation = { showTranslation = !showTranslation },
                onOffsetChange = { lyricOffset = it },
                onSeekTo = { position = it },
                onTogglePlay = { playing = !playing },
                onBack = { screen = Screen.Player },
                overlay = sheets,
            )
        }
    }
}
