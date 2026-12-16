package com.sony.walkman.xperia.wm3.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryIcon
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar

@Composable
fun IconSettingScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
) {
    val order by prefs.iconOrder.collectAsState()
    val version by prefs.settingsVersion.collectAsState()
    var showLastDialog by remember { mutableStateOf(false) }
    val enabled = order.filter { prefs.isIconEnabled(it) }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = stringResource(R.string.ID520034), onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            items(order, key = { it.name }) { icon ->
                val checked = prefs.isIconEnabled(icon)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clickable {
                            if (checked && enabled.size <= 1) {
                                showLastDialog = true
                            } else {
                                prefs.setIconEnabled(icon, !checked)
                            }
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(icon.titleRes),
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Checkbox(checked = checked, onCheckedChange = null)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
            }
        }
    }
    if (showLastDialog) {
        AlertDialog(
            onDismissRequest = { showLastDialog = false },
            confirmButton = { TextButton(onClick = { showLastDialog = false }) { Text(stringResource(R.string.ID500000)) } },
            title = { Text(stringResource(R.string.ID520034)) },
            text = { Text(stringResource(R.string.ID520035)) },
        )
    }
}
