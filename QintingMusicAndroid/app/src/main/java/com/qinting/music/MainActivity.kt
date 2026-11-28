package com.qinting.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private val Ink = Color(0xFF11131A)
private val Panel = Color(0xFF20232D)
private val Orange = Color(0xFFFF7A26)
private val Muted = Color(0xFF9BA3B4)

private data class Track(val title: String, val artist: String, val genre: String, val emoji: String, val streamUrl: String = "")
private val demoTracks = listOf(
    Track("晴天", "周杰伦", "流行", "🌤️"),
    Track("起风了", "买辣椒也用券", "流行", "🌅"),
    Track("夜曲", "周杰伦", "说唱", "🌙"),
    Track("稻香", "周杰伦", "流行", "🌾"),
    Track("River Flows in You", "Yiruma", "轻音乐", "🎹"),
    Track("青花瓷", "周杰伦", "古风", "🏮"),
    Track("Hotel California", "Eagles", "摇滚", "🎸"),
    Track("Shape of You", "Ed Sheeran", "流行", "🎧")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val player = ExoPlayer.Builder(this).build()
        setContent { QintingApp(player) }
    }
    override fun onDestroy() { super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QintingApp(player: ExoPlayer) {
    var english by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("home") }
    var query by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("全部") }
    var current by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }
    val favorites = remember { mutableStateListOf<String>() }
    val t = if (english) mapOf("home" to "Home", "discover" to "Discover", "charts" to "Charts", "likes" to "Favorites", "search" to "Search songs or artists", "recommend" to "Made for you", "genres" to "Music genres", "admin" to "Admin preview", "demo" to "Demo library · audio sources not connected", "empty" to "No matching tracks", "playing" to "Ready to play", "source" to "This track has no licensed stream URL configured yet.", "lang" to "中文") else mapOf("home" to "首页", "discover" to "发现", "charts" to "排行榜", "likes" to "收藏", "search" to "搜索歌曲或歌手", "recommend" to "为你推荐", "genres" to "音乐分类", "admin" to "管理后台预览", "demo" to "演示曲库 · 尚未接入音源", "empty" to "没有找到匹配的歌曲", "playing" to "准备播放", "source" to "这首歌还没有配置经过授权的在线播放地址。", "lang" to "EN")
    val categories = listOf("全部", "流行", "摇滚", "说唱", "古风", "民谣", "电子", "轻音乐", "纯音乐")
    val visibleTracks = demoTracks.filter { track ->
        (genre == "全部" || track.genre == genre) &&
            (page != "likes" || favorites.contains(track.title)) &&
            (track.title.contains(query, true) || track.artist.contains(query, true))
    }
    val activeTrack = demoTracks[current]

    MaterialTheme(colorScheme = darkColorScheme(primary = Orange, background = Ink, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Color(0xFF191C25), contentColor = Color.White) {
                val items = listOf("home" to Icons.Default.Home, "discover" to Icons.Default.Explore, "charts" to Icons.Default.Leaderboard, "likes" to Icons.Default.Favorite)
                items.forEach { (key, icon) ->
                    NavigationBarItem(selected = page == key, onClick = { page = key; showAdmin = false }, icon = { Icon(icon, null) }, label = { Text(t[key] ?: key) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Orange, selectedTextColor = Orange, indicatorColor = Color(0xFF3B2A23), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Orange, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Headphones, null, tint = Color.White) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Qinting Music", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("LISTEN TO YOUR WORLD", fontSize = 9.sp, color = Muted, letterSpacing = 1.2.sp)
                    }
                    TextButton(onClick = { english = !english }) { Text(t["lang"] ?: "EN", color = Orange, fontWeight = FontWeight.Bold) }
                    IconButton(onClick = { showAdmin = !showAdmin }) { Icon(Icons.Default.Settings, null, tint = Muted) }
                }
                if (showAdmin) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
                        Text(t["admin"] ?: "Admin", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(if (english) "Admin tools will be enabled after secure account and role setup." else "完成安全账号登录和管理员权限配置后，这里将开放歌曲、用户和歌单管理。", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(if (english) "Song management · User management · Playlist management" else "歌曲管理 · 用户管理 · 歌单管理", color = Color.White, fontSize = 13.sp)
                        TextButton(onClick = { showAdmin = false }) { Text(if (english) "Back" else "返回", color = Orange) }
                    }
                } else {
                    Column(Modifier.weight(1f)) {
                        Column(Modifier.padding(horizontal = 18.dp).fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF644239), Color(0xFF302B3B))), RoundedCornerShape(22.dp)).padding(18.dp)) {
                            Text(t["recommend"] ?: "推荐", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(if (english) "Find the music you love" else "在这里，遇见喜欢的旋律", color = Color(0xFFE8D4CB), fontSize = 12.sp)
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text(t["search"] ?: "Search", color = Muted) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Orange, unfocusedBorderColor = Color.Transparent, focusedContainerColor = Color(0x5530303A), unfocusedContainerColor = Color(0x5530303A), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(t["genres"] ?: "分类", Modifier.padding(horizontal = 18.dp), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(9.dp))
                        androidx.compose.foundation.lazy.LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { item -> FilterChip(selected = genre == item, onClick = { genre = item }, label = { Text(if (english) when(item) { "全部" -> "All"; "流行" -> "Pop"; "摇滚" -> "Rock"; "说唱" -> "Rap"; "古风" -> "Traditional"; "民谣" -> "Folk"; "电子" -> "Electronic"; "轻音乐" -> "Easy listening"; else -> "Instrumental" } else item) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Orange, selectedLabelColor = Color.White, labelColor = Muted)) }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (page == "likes") t["likes"] ?: "收藏" else if (page == "charts") t["charts"] ?: "排行榜" else t["recommend"] ?: "推荐", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f)); Text(t["demo"] ?: "Demo", color = Muted, fontSize = 10.sp)
                        }
                        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(visibleTracks) { track ->
                                val index = demoTracks.indexOf(track)
                                Row(Modifier.fillMaxWidth().background(if (index == current) Color(0xFF292D39) else Panel, RoundedCornerShape(14.dp)).clickable {
                                    current = index
                                    isPlaying = false
                                    if (track.streamUrl.isNotBlank()) { player.setMediaItem(MediaItem.fromUri(track.streamUrl)); player.prepare(); player.play(); isPlaying = true }
                                }.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(48.dp).background(listOf(Color(0xFF75524A), Color(0xFF8B6046), Color(0xFF394D73), Color(0xFF687B4A), Color(0xFF426B7C))[index % 5], RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(track.emoji, fontSize = 24.sp) }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) { Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("${track.artist} · ${if (english) track.genre else track.genre}", color = Muted, fontSize = 11.sp) }
                                    IconButton(onClick = { if (favorites.contains(track.title)) favorites.remove(track.title) else favorites.add(track.title) }) { Icon(Icons.Default.Favorite, null, tint = if (favorites.contains(track.title)) Orange else Muted) }
                                    IconButton(onClick = { current = index; if (track.streamUrl.isNotBlank()) { player.setMediaItem(MediaItem.fromUri(track.streamUrl)); player.prepare(); player.play(); isPlaying = true } else isPlaying = false }) { Icon(Icons.Default.PlayArrow, null, tint = Color.White) }
                                }
                            }
                            if (visibleTracks.isEmpty()) item { Text(t["empty"] ?: "No tracks", Modifier.padding(24.dp), color = Muted) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF191C25)).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Color(0xFF4D4140), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Text(activeTrack.emoji, fontSize = 22.sp) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) { Text(activeTrack.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(if (isPlaying) "${activeTrack.artist}" else t["playing"] ?: "Ready", color = Muted, fontSize = 10.sp) }
                    IconButton(onClick = { current = (current - 1 + demoTracks.size) % demoTracks.size; isPlaying = false }) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White) }
                    IconButton(onClick = {
                        val track = demoTracks[current]
                        if (isPlaying) { player.pause(); isPlaying = false }
                        else if (track.streamUrl.isNotBlank()) { if (player.mediaItemCount == 0) player.setMediaItem(MediaItem.fromUri(track.streamUrl)); player.prepare(); player.play(); isPlaying = true }
                    }) { Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Orange) }
                    IconButton(onClick = { current = (current + 1) % demoTracks.size; isPlaying = false }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
                }
            }
        }
    }
}
