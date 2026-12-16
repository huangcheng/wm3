package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

@Composable
fun TrackRow(
    title: String,
    subtitle: String,
    durationText: String,
    onClick: () -> Unit,
    onContext: (() -> Unit)? = null,
    formatLabel: String = "",
    hiRes: Boolean = false,
) {
    val subtitleText = if (subtitle.isEmpty()) stringResource(R.string.ID500008) else subtitle
    Row(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable { onClick() }
            .padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitleText,
                color = Color(0xFF99FFFFFF),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatLabel,
                color = if (hiRes) Color(0xFFEDD18E) else Color.White,
                fontSize = 14.sp,
                maxLines = 1,
            )
            Text(
                text = durationText,
                color = Color(0xFF99FFFFFF),
                fontSize = 14.sp,
                maxLines = 1,
            )
        }
        if (onContext != null) {
            WmImage(
                resId = R.drawable.btn_launch_context_normal,
                contentDescription = stringResource(R.string.ID520040),
                modifier = Modifier.size(48.dp).clickable { onContext() }.padding(12.dp),
            )
        } else {
            Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
fun ArtworkRow(
    title: String,
    subtitle: String,
    bitmap: android.graphics.Bitmap?,
    artworkRes: Int?,
    onClick: () -> Unit,
) {
    val subtitleText = if (subtitle.isEmpty()) stringResource(R.string.ID500008) else subtitle
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).background(Color(0xFF262626))) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (artworkRes != null) {
                WmImage(
 resId = artworkRes,
 contentDescription = null,
 contentScale = ContentScale.Crop,
 modifier = Modifier.fillMaxSize()
 )
            } else {
                WmImage(
 resId = R.drawable.ic_audio_play_substitute_jacket_no_track_picture,
 contentDescription = null,
 contentScale = ContentScale.Crop,
 modifier = Modifier.fillMaxSize()
 )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitleText,
                    color = Color(0xFF99FFFFFF),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}
