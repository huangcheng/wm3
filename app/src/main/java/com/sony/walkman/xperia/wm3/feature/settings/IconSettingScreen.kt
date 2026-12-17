package com.sony.walkman.xperia.wm3.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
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
import com.sony.walkman.xperia.wm3.feature.library.WmDialogPanel
import com.sony.walkman.xperia.wm3.feature.library.WmMenuRow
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
        WmTopAppBar(title = stringResource(R.string.ID520034), showVolume = false)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x99FFFFFF)))
        LazyColumn(Modifier.fillMaxSize()) {
            items(order.size) { index ->
                val icon = order[index]
                val checked = prefs.isIconEnabled(icon)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable {
                            if (checked && enabled.size <= 1) {
                                showLastDialog = true
                            } else {
                                prefs.setIconEnabled(icon, !checked)
                            }
                        }
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // icon_setting_text: end margin 56dp (to start of the 32dp checkbox at 12dp end margin)
                    Text(
                        text = stringResource(icon.titleRes),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 24.dp),
                    )
                    Box(Modifier.width(56.dp), contentAlignment = Alignment.CenterEnd) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                        modifier = Modifier.size(32.dp),
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFFEDD18E),
                            uncheckedColor = Color(0xFF99FFFFFF),
                            checkmarkColor = Color.Black,
                        ),
                    )
                    }
                }
            }
        }
    }
    if (showLastDialog) {
        WmDialogPanel(title = stringResource(R.string.ID520034), onDismiss = { showLastDialog = false }) {
            Text(
                text = stringResource(R.string.ID520034),
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                Text(
                    stringResource(R.string.ID500000),
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { showLastDialog = false }.padding(8.dp),
                )
            }
        }
    }
}
