package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

/**
 * Track row matching original track_row.xml (sw360dp):
 * height 60dp, title text_size_M (16sp) primary, artist text_size_S (14sp) secondary,
 * right column format label (text_size_S) + duration (text_size_S secondary),
 * context button 48dp in 56dp column with btn_launch_context_normal.
 */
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
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                modifier = Modifier.width(40.dp),
            )
            Text(
                text = durationText,
                color = Color(0xFF99FFFFFF),
                fontSize = 14.sp,
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                modifier = Modifier.width(48.dp),
            )
        }
        if (onContext != null) {
            Box(Modifier.width(56.dp).height(60.dp), contentAlignment = Alignment.Center) {
                WmImage(
                    resId = R.drawable.btn_launch_context_normal,
                    contentDescription = stringResource(R.string.ID520040),
                    modifier = Modifier.size(48.dp).clickable { onContext() },
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
    }
}

/**
 * Artwork row matching original album_row/artist_row/folder_row/playlist_row/favorite_top_row:
 * height 72dp; 64x64 artwork at 8dp start, 4dp top; text block 16dp from artwork;
 * two text lines (title 16sp primary height 28dp, subtitle 14sp secondary);
 * context button 48dp in 56dp column at end.
 */
@Composable
fun ArtworkRow(
    title: String,
    subtitle: String,
    bitmap: android.graphics.Bitmap?,
    artworkRes: Int?,
    onClick: () -> Unit,
    fallbackRes: Int = R.mipmap.ic_music_library_list_substitute_jacket_picture,
    defaultArtworkRes: Int = fallbackRes,
    onContext: (() -> Unit)? = null,
    rightText: String = "",
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.padding(start = 8.dp, top = 4.dp).size(64.dp)) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                WmImage(
                    resId = artworkRes ?: defaultArtworkRes,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 16.dp),
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
            if (subtitle.isNotEmpty()) {
                // album_left_bottom_text (to x=807) + album_right_bottom_text (828..933 track count)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF99FFFFFF),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (rightText.isNotEmpty()) {
                        Spacer(Modifier.width(21.dp))
                        Text(
                            text = rightText,
                            color = Color(0xFF99FFFFFF),
                            fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            modifier = Modifier.width(40.dp),
                        )
                    }
                }
            }
        }
        if (onContext != null) {
            Box(Modifier.width(56.dp).height(72.dp), contentAlignment = Alignment.Center) {
                WmImage(
                    resId = R.drawable.btn_launch_context_normal,
                    contentDescription = stringResource(R.string.ID520040),
                    modifier = Modifier.size(48.dp).clickable { onContext() },
                )
            }
        } else {
            Spacer(Modifier.width(16.dp))
        }
    }
}

/** Original duration format: mm:ss zero-padded (e.g. 00:04, 06:37). */
fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(totalSec / 60, totalSec % 60)
}
