package com.sony.walkman.xperia.wm3.feature.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.sony.walkman.xperia.wm3.MainActivity
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.core.ui.art.CoverArtLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val ACTION_WIDGET_TOGGLE = "com.sony.walkman.xperia.wm3.action.WIDGET_TOGGLE"
const val ACTION_WIDGET_NEXT = "com.sony.walkman.xperia.wm3.action.WIDGET_NEXT"
const val ACTION_WIDGET_PREV = "com.sony.walkman.xperia.wm3.action.WIDGET_PREV"
const val ACTION_WIDGET_UPDATE = "com.sony.walkman.xperia.wm3.action.WIDGET_UPDATE"

abstract class PlayerWidgetProviderBase(private val layoutRes: Int, private val large: Boolean) : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_WIDGET_TOGGLE, ACTION_WIDGET_NEXT, ACTION_WIDGET_PREV -> {
                val controller = PlayerController.get(context.applicationContext)
                when (intent.action) {
                    ACTION_WIDGET_TOGGLE -> controller.togglePlayPause()
                    ACTION_WIDGET_NEXT -> controller.next()
                    ACTION_WIDGET_PREV -> controller.previous()
                }
                refreshAll(context)
            }
            ACTION_WIDGET_UPDATE -> refreshAll(context)
        }
    }

    private fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, this::class.java))
        ids.forEach { id -> updateWidget(context, manager, id) }
    }

    private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val views = RemoteViews(context.packageName, layoutRes)
        val controller = PlayerController.get(context.applicationContext)
        val state = controller.state.value
        val track = state.track

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        views.setOnClickPendingIntent(R.id.widget_cover_art, openPending)
        views.setOnClickPendingIntent(if (large) R.id.widget_play_pause_button else R.id.widget_play_pause_button, pendingAction(context, ACTION_WIDGET_TOGGLE, 1))
        views.setOnClickPendingIntent(R.id.widget_previous_button, pendingAction(context, ACTION_WIDGET_PREV, 2))
        views.setOnClickPendingIntent(R.id.widget_next_button, pendingAction(context, ACTION_WIDGET_NEXT, 3))

        if (track == null) {
            views.setViewVisibility(R.id.widget_no_contents, View.VISIBLE)
            views.setViewVisibility(R.id.widget_existence_contents, View.GONE)
            views.setImageViewResource(R.id.widget_play_pause_button, R.drawable.btn_widget_audio_play_disabled)
            views.setImageViewResource(R.id.widget_previous_button, R.drawable.btn_widget_audio_previous_track_disabled)
            views.setImageViewResource(R.id.widget_next_button, R.drawable.btn_widget_audio_next_track_disabled)
        } else {
            views.setViewVisibility(R.id.widget_no_contents, View.GONE)
            views.setViewVisibility(R.id.widget_existence_contents, View.VISIBLE)
            views.setTextViewText(R.id.widget_track_name, track.title ?: track.displayName)
            if (large) {
                views.setTextViewText(R.id.widget_artist_name, track.artist.orEmpty())
                
            }
            views.setImageViewResource(
                R.id.widget_play_pause_button,
                if (state.isPlaying) R.drawable.btn_widget_audio_pause_normal else R.drawable.btn_widget_audio_play_normal
            )
            views.setImageViewResource(R.id.widget_previous_button, R.drawable.btn_widget_audio_previous_track_normal)
            views.setImageViewResource(R.id.widget_next_button, R.drawable.btn_widget_audio_next_track_normal)
        }
        manager.updateAppWidget(widgetId, views)
        if (track != null) {
            CoroutineScope(Dispatchers.IO).launch {
                val bmp = CoverArtLoader.load(track)
                if (bmp != null) {
                    val updated = RemoteViews(context.packageName, layoutRes)
                    updated.setImageViewBitmap(R.id.widget_cover_art, bmp)
                    updated.setOnClickPendingIntent(R.id.widget_cover_art, openPending)
                    updated.setOnClickPendingIntent(R.id.widget_play_pause_button, pendingAction(context, ACTION_WIDGET_TOGGLE, 1))
                    updated.setOnClickPendingIntent(R.id.widget_previous_button, pendingAction(context, ACTION_WIDGET_PREV, 2))
                    updated.setOnClickPendingIntent(R.id.widget_next_button, pendingAction(context, ACTION_WIDGET_NEXT, 3))
                    updated.setViewVisibility(R.id.widget_no_contents, View.GONE)
                    updated.setViewVisibility(R.id.widget_existence_contents, View.VISIBLE)
                    updated.setTextViewText(R.id.widget_track_name, track.title ?: track.displayName)
                    if (large) {
                        updated.setTextViewText(R.id.widget_artist_name, track.artist.orEmpty())
                        
                    }
                    updated.setImageViewResource(
                        R.id.widget_play_pause_button,
                        if (state.isPlaying) R.drawable.btn_widget_audio_pause_normal else R.drawable.btn_widget_audio_play_normal
                    )
                    updated.setImageViewResource(R.id.widget_previous_button, R.drawable.btn_widget_audio_previous_track_normal)
                    updated.setImageViewResource(R.id.widget_next_button, R.drawable.btn_widget_audio_next_track_normal)
                    manager.updateAppWidget(widgetId, updated)
                }
            }
        }
    }

    private fun pendingAction(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, PlayerWidgetUpdateReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

class PlayerAppWidgetSmall : PlayerWidgetProviderBase(R.layout.player_app_widget_small, false)

class PlayerAppWidgetLarge : PlayerWidgetProviderBase(R.layout.player_app_widget_large, true)

class PlayerWidgetUpdateReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val update = Intent(context, PlayerAppWidgetSmall::class.java).setAction(ACTION_WIDGET_UPDATE)
        context.sendBroadcast(update)
        context.sendBroadcast(Intent(context, PlayerAppWidgetLarge::class.java).setAction(ACTION_WIDGET_UPDATE))
    }
}
