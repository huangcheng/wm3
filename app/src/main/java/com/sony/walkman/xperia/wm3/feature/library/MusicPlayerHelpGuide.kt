package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

/** Port of music_player_help_guide.xml: overlay #E6000000, title, cross layout + controls hint, Close. */
@Composable
fun MusicPlayerHelpGuideOverlay(onClose: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
            .clickable(enabled = false) {},
    ) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            Box(Modifier.fillMaxWidth().height(80.dp).padding(top = 24.dp)) {
                Text(
                    text = stringResource(R.string.ID500060),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = 16.dp),
                )
            }
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(288.dp, 220.dp)) {
                    WmImage(
                        resId = R.drawable.ic_audio_play_helpguide_icx1302,
                        contentDescription = null,
                        modifier = Modifier.size(288.dp, 220.dp),
                    )
                    Text(
                        text = stringResource(R.string.ID520008),
                        color = Color(0xFFEDD18E),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.align(Alignment.TopCenter).width(256.dp).padding(top = 18.dp),
                    )
                    Text(
                        text = stringResource(R.string.ID510002),
                        color = Color(0xFFEDD18E),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.align(Alignment.TopCenter).width(256.dp).padding(top = 57.dp),
                    )
                    Row(Modifier.align(Alignment.TopCenter).width(288.dp).padding(top = 85.dp)) {
                        Text(
                            text = stringResource(R.string.ID520010),
                            color = Color(0xFFEDD18E),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            modifier = Modifier.width(96.dp).padding(start = 4.dp),
                        )
                        Spacer(Modifier.width(96.dp))
                        Text(
                            text = stringResource(R.string.ID520048),
                            color = Color(0xFFEDD18E),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                            modifier = Modifier.width(96.dp).padding(end = 4.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.ID550001),
                        color = Color(0xFFEDD18E),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.align(Alignment.TopCenter).width(256.dp).padding(top = 174.dp),
                    )
                }
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    WmImage(
                        resId = R.drawable.ic_audio_play_helpguide_play_control_icx1302,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp, 80.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.ID510531),
                        color = Color(0xFFEDD18E),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.width(128.dp).height(80.dp),
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(120.dp, 36.dp).clickable { onClose() }, contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.ID500018),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
