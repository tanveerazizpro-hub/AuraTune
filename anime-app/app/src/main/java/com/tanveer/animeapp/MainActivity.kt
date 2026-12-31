package com.tanveer.animeapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AnimeApp() }
    }
}

private val Night = Color(0xFF090B12)
private val Panel = Color(0xFF151925)
private val Accent = Color(0xFF9B8CFF)
private val Muted = Color(0xFF9AA2B5)

@Composable
private fun AnimeApp() {
    var tab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Anime>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Anime?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    val scope = rememberCoroutineScope()
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) videoUri = uri
    }

    fun load(term: String? = null) {
        scope.launch {
            loading = true
            error = null
            try {
                results = AniListRepository.getAnime(term)
            } catch (e: Exception) {
                error = e.message ?: "Could not load anime. Check your connection."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    Surface(Modifier.fillMaxSize(), color = Night) {
        when {
            videoUri != null -> LocalVideoPlayer(videoUri!!, onBack = { videoUri = null })
            selected != null -> Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("‹  BACK", color = Accent, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { selected = null }.padding(vertical = 8.dp))
                AsyncImage(selected!!.image, selected!!.title,
                    Modifier.fillMaxWidth().height(280.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                Spacer(Modifier.height(16.dp))
                Text(selected!!.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("★ ${selected!!.score ?: "N/A"}  •  ${selected!!.episodes?.let { "$it episodes" } ?: "Episode count unknown"}", color = Accent)
                Spacer(Modifier.height(12.dp))
                Text(selected!!.description.replace(Regex("<[^>]*>"), ""),
                    color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { videoPicker.launch(arrayOf("video/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Choose an episode video", color = Night, fontWeight = FontWeight.Bold) }
                Text("Select a video file stored on your device or one you have permission to play.",
                    color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
            else -> Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxWidth()) {
                    if (tab == 2) {
                        Column(Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Bookmark, null, tint = Accent, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Your watchlist is coming next", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Saving titles and episode progress are our next milestone.", color = Muted)
                        }
                    } else {
                        Column(Modifier.padding(horizontal = 20.dp).padding(top = 28.dp)) {
                            Text("ANIME UNIVERSE", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (tab == 0) "Find your next\nfavorite story." else "Discover anime.",
                                color = Color.White, fontSize = 30.sp, lineHeight = 36.sp,
                                fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                            Spacer(Modifier.height(18.dp))
                            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(start = 14.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                BasicTextField(
                                    value = search, onValueChange = { search = it },
                                    modifier = Modifier.weight(1f).padding(vertical = 15.dp),
                                    singleLine = true,
                                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { load(search.trim().ifBlank { null }) }),
                                    decorationBox = { inner ->
                                        Box {
                                            if (search.isEmpty()) Text("Search anime titles...", color = Muted, fontSize = 14.sp)
                                            inner()
                                        }
                                    }
                                )
                                IconButton(onClick = { load(search.trim().ifBlank { null }) }) {
                                    Icon(Icons.Default.Search, "Search", tint = Accent)
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text(if (search.isBlank()) "POPULAR RIGHT NOW" else "SEARCH RESULTS",
                                color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                        }
                        when {
                            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Accent)
                            }
                            error != null -> Column(Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(error ?: "Something went wrong", color = Color.White)
                                Text("Tap to retry", color = Accent,
                                    modifier = Modifier.clickable { load(search.trim().ifBlank { null }) }.padding(12.dp))
                            }
                            results.isEmpty() -> Text("No results found. Try another title.", color = Muted, modifier = Modifier.padding(20.dp))
                            else -> LazyColumn(
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(results, key = { it.id }) { item -> AnimeRow(item) { selected = item } }
                            }
                        }
                    }
                }
                NavigationBar(containerColor = Panel) {
                    listOf("Home", "Discover", "Watchlist").forEachIndexed { index, label ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index; selected = null },
                            icon = {
                                when (index) {
                                    0 -> Icon(Icons.Default.Home, null)
                                    1 -> Icon(Icons.Default.Search, null)
                                    else -> Icon(Icons.Default.Bookmark, null)
                                }
                            }, label = { Text(label) })
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalVideoPlayer(uri: Uri, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Text("‹  BACK TO ANIME", color = Accent, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onBack).padding(18.dp))
        AndroidView(
            factory = { viewContext -> PlayerView(viewContext).apply { this.player = player } },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
        Text("Local video playback", color = Color.White, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(18.dp))
        Text("Playback uses Android Media3. Select a video you own or are authorised to watch.",
            color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp))
    }
}

@Composable
private fun AnimeRow(anime: Anime, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp))
        .clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(anime.image, anime.title, Modifier.size(88.dp, 116.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(anime.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            Text("★ ${anime.score ?: "N/A"}  •  ${anime.episodes?.let { "$it eps" } ?: "Episode count unknown"}", color = Accent, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            val summary = anime.description.replace(Regex("<[^>]*>"), "").take(105)
            Text(if (summary.length == 105) "$summary…" else summary,
                color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}
