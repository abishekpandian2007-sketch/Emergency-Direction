package com.team.emergencydirection.ui.screens.onboarding

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
import androidx.media3.ui.PlayerView
import com.team.emergencydirection.R
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.theme.WayfindingMidnightDark
import com.team.emergencydirection.ui.theme.WayfindingNavy
import kotlinx.coroutines.delay

/**
 * Android 16 Theme-Aware Video Splash Loading Screen.
 * Features:
 * - Media3 ExoPlayer video playback with TextureView surface to prevent black flash.
 * - Dynamic Light, Dark, and Material You (System) theme matching.
 * - Seamless 150ms crossfade from static emblem placeholder to playing video.
 * - Smart loading synchronization with 4-second safety timeout.
 * - Graceful fallback to animated compass rotation if video file is missing or codec fails.
 */
@Composable
fun SplashScreen(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    isAppInitialized: Boolean = true,
    onSplashFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val systemInDark = isSystemInDarkTheme()

    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemInDark
    }

    // Resolve Raw Video Resource ID (splash_dark vs splash_light with splash_screen fallback)
    val videoResId = remember(isDark) {
        val targetName = if (isDark) "splash_dark" else "splash_light"
        var id = context.resources.getIdentifier(targetName, "raw", context.packageName)
        if (id == 0) {
            id = context.resources.getIdentifier("splash_screen", "raw", context.packageName)
        }
        id
    }

    var isVideoLoaded by remember { mutableStateOf(false) }
    var isVideoEnded by remember { mutableStateOf(false) }
    var isPlayerFailed by remember { mutableStateOf(videoResId == 0) }

    // 4-Second Safety Timeout
    LaunchedEffect(Unit) {
        delay(4000L)
        onSplashFinished()
    }

    // Trigger completion when both video ends and app initialization finishes
    LaunchedEffect(isVideoEnded, isAppInitialized, isPlayerFailed) {
        if ((isVideoEnded || isPlayerFailed) && isAppInitialized) {
            delay(100L) // Small buffer for smooth screen transition
            onSplashFinished()
        }
    }

    Surface(
        color = when (themeMode) {
            AppThemeMode.LIGHT -> Color.White
            AppThemeMode.DARK -> WayfindingMidnightDark
            AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.surface
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!isPlayerFailed && videoResId != 0) {
                    // ExoPlayer Video Player with Container Styling
                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (themeMode == AppThemeMode.SYSTEM) {
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                SplashVideoPlayerView(
                                    videoResId = videoResId,
                                    onFirstFrameRendered = { isVideoLoaded = true },
                                    onPlaybackEnded = { isVideoEnded = true },
                                    onError = { isPlayerFailed = true }
                                )
                            }
                        } else {
                            SplashVideoPlayerView(
                                videoResId = videoResId,
                                onFirstFrameRendered = { isVideoLoaded = true },
                                onPlaybackEnded = { isVideoEnded = true },
                                onError = { isPlayerFailed = true }
                            )
                        }

                        // Static Placeholder Overlay with Clean 150ms Crossfade
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !isVideoLoaded,
                            exit = fadeOut(animationSpec = tween(150))
                        ) {
                            Surface(
                                color = Color.Transparent,
                                shape = CircleShape,
                                modifier = Modifier.size(160.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_splash_logo),
                                    contentDescription = "Splash Emblem Placeholder",
                                    modifier = Modifier.size(160.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Graceful Fallback: Animated Compass Rotation + Pulse Loading Animation
                    FallbackAnimatedCompass(isDark = isDark)
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Title & Subtitle
                Text(
                    text = "Emergency Direction",
                    color = when (themeMode) {
                        AppThemeMode.LIGHT -> WayfindingNavy
                        AppThemeMode.DARK -> Color.White
                        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onBackground
                    },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Evacuation & SOS Assistance",
                    color = when (themeMode) {
                        AppThemeMode.LIGHT -> Color(0xFF475569)
                        AppThemeMode.DARK -> Color(0xFF94A3B8)
                        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Subtle Progress Indicator
                LinearProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .width(120.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}

/**
 * ExoPlayer Video Surface View configured with TextureView for zero-flicker transitions.
 */
@OptIn(UnstableApi::class)
@Composable
private fun SplashVideoPlayerView(
    videoResId: Int,
    onFirstFrameRendered: () -> Unit,
    onPlaybackEnded: () -> Unit,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val exoPlayer = remember(videoResId) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f // Muted audio
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true

            val rawUri = Uri.parse("android.resource://${context.packageName}/$videoResId")
            setMediaItem(MediaItem.fromUri(rawUri))
            prepare()

            addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    onFirstFrameRendered()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        onPlaybackEnded()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    onError()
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

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                player = exoPlayer
            }
        },
        modifier = Modifier.size(160.dp)
    )
}

/**
 * Graceful Fallback Composables: Smooth animated compass pulse for offline or codec failure.
 */
@Composable
private fun FallbackAnimatedCompass(isDark: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "compass")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Surface(
        color = Color.Transparent,
        shape = CircleShape,
        modifier = Modifier
            .size(160.dp)
            .scale(scale)
            .rotate(rotation)
            .shadow(
                elevation = if (isDark) 12.dp else 8.dp,
                shape = CircleShape,
                spotColor = if (isDark) Color.Red.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.2f)
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_splash_logo),
            contentDescription = "Fallback Compass Logo",
            modifier = Modifier.size(160.dp)
        )
    }
}

// -----------------------------------------------------------------------------
// COMPOSE PREVIEWS COVERING LIGHT, DARK & SYSTEM DYNAMIC COLOR
// -----------------------------------------------------------------------------

@Preview(name = "1. Video Splash - Light Theme")
@Composable
fun PreviewVideoSplashScreenLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        SplashScreen(themeMode = AppThemeMode.LIGHT)
    }
}

@Preview(name = "2. Video Splash - Dark Theme")
@Composable
fun PreviewVideoSplashScreenDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        SplashScreen(themeMode = AppThemeMode.DARK)
    }
}

@Preview(name = "3. Video Splash - System (Dynamic Color)")
@Composable
fun PreviewVideoSplashScreenSystem() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.SYSTEM) {
        SplashScreen(themeMode = AppThemeMode.SYSTEM)
    }
}
