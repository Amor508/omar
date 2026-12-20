package com.example.ui.components

import android.net.Uri
import android.view.TextureView
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.R
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import kotlin.math.abs

/**
 * Displays the compressed bundled Ramadan Iftar Cannon intro video (R.raw.iftar_cannon_video)
 * synced with the alarm-stream audio playback from IslamicAudioEngine (muted ExoPlayer video layer
 * so background/lockscreen audio never echoes or breaks when transitioning into Maghrib Adhan).
 */
@OptIn(UnstableApi::class)
@Composable
fun IftarCannonVideoPlayer(
    isAudioPlaying: Boolean,
    playbackPositionMs: Long,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var attachedTextureView by remember { mutableStateOf<TextureView?>(null) }
    var videoError by remember { mutableStateOf(false) }

    val exoPlayer = remember(context, isInspection) {
        if (isInspection) {
            null
        } else {
            try {
                ExoPlayer.Builder(context).build().apply {
                    val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.iftar_cannon_video}")
                    setMediaItem(MediaItem.fromUri(uri))
                    // Audio is managed by IslamicAudioEngine (STREAM_ALARM) for seamless follow-up to Adhan
                    volume = 0f
                    repeatMode = Player.REPEAT_MODE_OFF
                    playWhenReady = isAudioPlaying
                    prepare()
                }
            } catch (_: Throwable) {
                videoError = true
                null
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val player = exoPlayer
        val listener = if (player != null) {
            object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    videoError = true
                }
            }.also { player.addListener(it) }
        } else {
            null
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        player?.pause()
                    } catch (_: Throwable) {}
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (isAudioPlaying) {
                        try {
                            player?.play()
                        } catch (_: Throwable) {}
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            if (player != null) {
                if (listener != null) {
                    try {
                        player.removeListener(listener)
                    } catch (_: Throwable) {}
                }
                try {
                    player.clearVideoTextureView(attachedTextureView)
                } catch (_: Throwable) {}
                try {
                    player.release()
                } catch (_: Throwable) {}
            }
        }
    }

    LaunchedEffect(exoPlayer, isAudioPlaying, playbackPositionMs) {
        val player = exoPlayer ?: return@LaunchedEffect
        try {
            if (isAudioPlaying) {
                if (playbackPositionMs in 0L..9_900L && abs(player.currentPosition - playbackPositionMs) > 480L) {
                    player.seekTo(playbackPositionMs)
                }
                if (!player.isPlaying) {
                    player.play()
                }
            } else {
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (_: Throwable) {}
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF07131E),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .testTag("iftar_cannon_video_player")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (exoPlayer != null && !videoError && !isInspection) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).also { tv ->
                            attachedTextureView = tv
                            try {
                                exoPlayer.setVideoTextureView(tv)
                            } catch (_: Throwable) {}
                        }
                    },
                    update = { tv ->
                        if (attachedTextureView !== tv) {
                            attachedTextureView = tv
                            try {
                                exoPlayer.setVideoTextureView(tv)
                            } catch (_: Throwable) {}
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A1124), Color(0xFF0C2233))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Default.GraphicEq else Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = GoldAccentLight,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (isArabic) "فيديو مدفع الإفطار • مؤذن عمر" else "Iftar Cannon Video • Muezzin Omar",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Crisp corner pill overlay
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA061524),
                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (isArabic) "🌙 مدفع الإفطار • مؤذن عمر" else "🌙 Iftar Cannon • Muezzin Omar",
                    color = GoldAccentLight,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
