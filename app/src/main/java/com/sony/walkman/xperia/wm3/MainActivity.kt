package com.sony.walkman.xperia.wm3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = remember { AppPreferences(applicationContext) }
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("cassette=" + prefs.cassetteMode)
                    Button(onClick = { prefs.cassetteMode = !prefs.cassetteMode }) { Text("toggle") }
                }
            }
        }
    }
}
