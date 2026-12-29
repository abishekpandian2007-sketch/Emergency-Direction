package com.team.emergencydirection.ui.screens.onboarding

import android.net.Uri
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.team.emergencydirection.R
import kotlinx.coroutines.delay

/**
 * Android 16 Video Splash Loading Screen.
 * Features:
 * - Media3 ExoPlayer video playback with TextureView surface to prevent black flash.
 * - Single `#0E1118` theme matching the 7.3s landscape animation.
 * - Smooth 120ms fade-in once `onRenderedFirstFrame` fires.
 * - Smart loading synchronization with 8-second safety timeout.
 */
@OptIn(UnstableApi::class)
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isFirstFrameRendered by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    // 8-second safety timeout
    LaunchedEffect(Unit) {
        delay(8000L)
        if (!isFinished) {
            isFinished = true
            onSplashFinished()
        }
    }

    // Resolve resource ID for video safely
    val videoResId = remember {
        val id = context.resources.getIdentifier("splash_animation", "raw", context.packageName)
        if (id == 0) context.resources.getIdentifier("splash_screen", "raw", context.packageName) else id
    }

    val exoPlayer = remember(videoResId) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f // Muted by default
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true

            if (videoResId != 0) {
                val rawUri = Uri.parse("android.resource://${context.packageName}/$videoResId")
                setMediaItem(MediaItem.fromUri(rawUri))
                prepare()
            }

            addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    isFirstFrameRendered = true
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED && !isFinished) {
                        isFinished = true
                        onSplashFinished()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    if (!isFinished) {
                        isFinished = true
                        onSplashFinished()
                    }
                }
            })
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> exoPlayer.play()
                Lifecycle.Event.ON_STOP -> exoPlayer.pause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    // Full-Screen #0E1118 Container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1118))
            .clickable {
                if (!isFinished) {
                    isFinished = true
                    onSplashFinished()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (videoResId != 0) {
            val alpha by animateFloatAsState(
                targetValue = if (isFirstFrameRendered) 1f else 0f,
                animationSpec = tween(120),
                label = "VideoFade"
            )

            AndroidView(
                factory = { ctx ->
                    val view = LayoutInflater.from(ctx).inflate(R.layout.view_splash_player, null) as PlayerView
                    view.player = exoPlayer
                    view
                },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(alpha)
            )
        } else {
            // Instant fallback if video is completely missing
            LaunchedEffect(Unit) {
                if (!isFinished) {
                    isFinished = true
                    onSplashFinished()
                }
            }
        }
    }
}
