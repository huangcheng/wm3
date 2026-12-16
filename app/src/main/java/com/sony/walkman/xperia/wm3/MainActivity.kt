package com.sony.walkman.xperia.wm3

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import androidx.media3.common.Player
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import kotlinx.coroutines.flow.first
import com.sony.walkman.xperia.wm3.core.data.scanner.MediaScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val db = remember { MediaDatabase.get(applicationContext) }
            var status by remember { mutableStateOf("idle") }
            val scope = rememberCoroutineScope()
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(status)
                    val pc = remember { PlayerController.get(applicationContext) }
                    val st by pc.state.collectAsState()
                    Text("now=" + (st.track?.title ?: "-") + " playing=" + st.isPlaying + " pos=" + st.positionMs + " dur=" + st.durationMs + " rep=" + st.repeatMode + " shuf=" + st.shuffleMode)
                    Button(onClick = { pc.playAll() }) { Text("play all") }
                    Button(onClick = { pc.togglePlayPause() }) { Text("toggleplay") }
                    Button(onClick = { pc.next() }) { Text("next") }
                    Button(onClick = { pc.cycleRepeat() }) { Text("repeat") }
                    Button(onClick = { pc.toggleShuffle() }) { Text("shuffle") }
                    Button(onClick = {
                        val perm = if (android.os.Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
                        if (ContextCompat.checkSelfPermission(this@MainActivity, perm) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(this@MainActivity, arrayOf(perm), 1)
                            status = "requested permission"
                        } else {
                            scope.launch {
                                status = withContext(Dispatchers.IO) {
                                    val res = MediaScanner(applicationContext, db).scan()
                                    val repo = ContentsRepository(db, AppPreferences(applicationContext))
                                    val tracks = repo.observeTracks().first().size
                                    val albums = repo.observeAlbums().first().size
                                    val artists = repo.observeArtists().first().size
                                    val genres = repo.observeGenres().first().size
                                    val search = repo.search("song").first().size
                                    val cjk = repo.search("夜").first().size
                                    val hires = repo.observeHiRes().first().size
                                    "t=${res.tracks} a=$albums ar=$artists g=$genres s=$search cjk=$cjk hr=$hires"
                                }
                            }
                        }
                    }) { Text("scan") }
                }
            }
        }
    }
}
