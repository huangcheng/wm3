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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

@Composable
fun LibraryHelpGuideOverlay(onClose: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
            .clickable(enabled = false) {},
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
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
                WmImage(
                    resId = R.drawable.ic_music_library_helpguide_db_update_icx1302,
                    contentDescription = null,
                    modifier = Modifier.size(256.dp, 80.dp),
                )
                Text(
                    text = stringResource(R.string.ID520511),
                    color = Color(0xFFEDD18E),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.width(256.dp),
                )
                Spacer(Modifier.height(48.dp))
                WmImage(
                    resId = R.drawable.ic_music_library_helpguide_filter_icon_icx1302,
                    contentDescription = null,
                    modifier = Modifier.size(256.dp, 112.dp),
                )
                Text(
                    text = stringResource(R.string.ID520560),
                    color = Color(0xFFEDD18E),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.width(256.dp),
                )
            }
            Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(120.dp, 36.dp)
                        .background(Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                        .then(Modifier)
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.ID500018),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
