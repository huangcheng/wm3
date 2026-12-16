package com.sony.walkman.xperia.wm3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sony.walkman.xperia.wm3.core.data.db.AlbumEntity
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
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
                    Button(onClick = {
                        scope.launch {
                            status = withContext(Dispatchers.IO) {
                                val albumId = db.albumDao().upsert(AlbumEntity(albumKey = "k1", album = "Test Album"))
                                db.trackDao().upsert(TrackEntity(data = "/music/a.mp3", title = "Test", albumId = albumId))
                                "tracks=" + db.trackDao().getAllTracks().size
                            }
                        }
                    }) { Text("insert") }
                }
            }
        }
    }
}
