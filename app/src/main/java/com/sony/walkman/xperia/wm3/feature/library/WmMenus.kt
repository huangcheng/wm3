package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sony.walkman.xperia.wm3.R

/**
 * Original header options menu: android.widget.PopupMenu anchored to the options button
 * (AppCompat dark popup): surface #2B2B2B (rounded 4dp), items 48dp tall, 16dp horizontal inset,
 * text 16sp white, right-aligned to the anchor, no dim scrim.
 */
@Composable
fun WmDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<Pair<Int, () -> Unit>>,
) {
    if (!expanded) return
    // Anchored under the options button (top = status bar + 24dp + 56dp header; end inset 32px like PopupMenu)
    val density = androidx.compose.ui.platform.LocalDensity.current
    Popup(
        alignment = Alignment.TopEnd,
        offset = with(density) { IntOffset(x = (-29).dp.roundToPx(), y = 112.dp.roundToPx()) },
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Surface(
            color = Color(0xFF2B2B2B),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.width(191.dp),
        ) {
            Column(Modifier.padding(vertical = 8.dp)) {
                items.forEach { (titleRes, onClick) ->
                    Text(
                        text = androidx.compose.ui.res.stringResource(titleRes),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                onDismiss()
                                onClick()
                            }
                            .padding(horizontal = 16.dp)
                            .wrapContentHeight(Alignment.CenterVertically),
                    )
                }
            }
        }
    }
}

/** Dialog-style menu (Material dark dialog, used by context menus and the player's option list). */
@Composable
fun WmDialogPanel(
    title: String?,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        // Original ContextMenuDialogFragment (Material dark dialog): 16dp side margins, 4dp radius,
        // title 20sp Medium at 24dp inset, 48dp list rows at 24dp inset.
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color(0xFF2B2B2B),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            Column(Modifier.padding(top = 16.dp, bottom = 8.dp)) {
                if (title != null) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                    )
                }
                content()
            }
        }
    }
}

@Composable
fun WmMenuRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() }
            .padding(horizontal = 24.dp)
            .wrapContentHeight(),
    )
}

@Composable
fun WmMenuRowWithIcon(text: String, iconRes: Int?, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconRes != null) {
            com.sony.walkman.xperia.wm3.ui.WmImage(resId = iconRes, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
        }
        Text(text = text, color = Color.White, fontSize = 16.sp)
    }
}
