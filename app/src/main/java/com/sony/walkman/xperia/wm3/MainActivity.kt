package com.sony.walkman.xperia.wm3

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.scanner.MediaScanner
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.ui.AppNav
import com.sony.walkman.xperia.wm3.ui.WmImage
import com.sony.walkman.xperia.wm3.ui.theme.WmColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val permissionState = mutableStateOf<Boolean?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
            }
        }
        permissionState.value = hasAudioPermission(this)
        setContent {
            MaterialTheme(colorScheme = WmColors.darkScheme()) {
                AppRoot(
                    permissionGranted = permissionState.value,
                    onRequestPermission = { requestAudioPermission() },
                    onRequestAllFiles = { requestAllFilesAccess() },
                )
            }
        }
    }

    private fun requestAudioPermission() {
        val perms = if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_AUDIO) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        requestPermissions(perms, 11)
    }

    private fun requestAllFilesAccess() {
        try {
            val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.data = android.net.Uri.fromParts("package", packageName, null)
            startActivity(intent)
        } catch (t: Throwable) {
            try {
                startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            } catch (_: Throwable) {
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionState.value = hasAudioPermission(this)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 11) {
            permissionState.value = hasAudioPermission(this)
        }
    }

    private fun hasAudioPermission(context: android.content.Context): Boolean {
        val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
    }
}

private enum class Stage { PERMISSION, STARTUP, MAIN }

@Composable
private fun AppRoot(
    permissionGranted: Boolean?,
    onRequestPermission: () -> Unit,
    onRequestAllFiles: () -> Unit,
) {
    val context = LocalContext.current
    val db = remember { MediaDatabase.get(context.applicationContext) }
    val prefs = remember { AppPreferences(context.applicationContext) }
    val repo = remember { ContentsRepository(db, prefs) }
    val controller = remember { PlayerController.get(context.applicationContext) }

    var stage by remember(permissionGranted) {
        mutableStateOf(if (permissionGranted == true) Stage.STARTUP else Stage.PERMISSION)
    }
    var skipped by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(permissionGranted, skipped) {
        if (stage != Stage.STARTUP) return@LaunchedEffect
        scope.launch(Dispatchers.IO) {
            MediaScanner(context.applicationContext, db).scan()
        }
        delay(600)
        stage = Stage.MAIN
    }

    when (stage) {
        Stage.PERMISSION -> PermissionScreen(
            onRequest = onRequestPermission,
            onRequestAllFiles = onRequestAllFiles,
            onSkip = { skipped = true; stage = Stage.MAIN },
        )
        Stage.STARTUP -> StartupAnimationScreen()
        Stage.MAIN -> AppNav(prefs = prefs, repo = repo, controller = controller)
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit, onRequestAllFiles: () -> Unit, onSkip: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.Black).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        WmImage(
 resId = R.mipmap.ic_launcher_foreground,
 contentDescription = null,
 modifier = Modifier.size(96.dp
 )        )
        Spacer(Modifier.height(16.dp))
        Text("W. Music 4 Xperia", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Allow access to music files to build the library.",
            color = Color(0xFF99FFFFFF),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest) { Text("Allow access") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRequestAllFiles) { Text("Allow all files access") }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Continue without scanning",
            color = Color(0xFF99FFFFFF),
            fontSize = 14.sp,
            modifier = Modifier.clickable { onSkip() },
        )
    }
}

@Composable
private fun StartupAnimationScreen() {
    val alpha by animateFloatAsState(targetValue = 1f, animationSpec = tween(600), label = "startupAlpha")
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        WmImage(
 resId = R.mipmap.ic_launcher_foreground,
 contentDescription = null,
 modifier = Modifier.size(120.dp).graphicsLayer { this.alpha = alpha },
 )
    }
}
