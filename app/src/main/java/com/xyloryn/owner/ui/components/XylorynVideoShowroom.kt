package com.xyloryn.owner.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.xyloryn.owner.R

@Composable
fun XylorynVideoShowroom(
    modifier: Modifier = Modifier,
    isLooping: Boolean,
    replayTrigger: Int,
    onPlaybackCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnComplete by rememberUpdatedState(onPlaybackCompleted)

    val playerHolder = remember { arrayOfNulls<MediaPlayer>(1) }
    val surfaceHolder = remember { arrayOfNulls<Surface>(1) }

    LaunchedEffect(isLooping) {
        val mp = playerHolder[0] ?: return@LaunchedEffect
        runCatching {
            mp.isLooping = isLooping
            if (isLooping && !mp.isPlaying) {
                mp.start()
            }
        }
    }

    LaunchedEffect(replayTrigger) {
        if (replayTrigger > 0) {
            val mp = playerHolder[0] ?: return@LaunchedEffect
            runCatching {
                mp.seekTo(0)
                mp.start()
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val mp = playerHolder[0] ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching { if (mp.isPlaying) mp.pause() }
                Lifecycle.Event.ON_RESUME -> runCatching { if (isLooping && !mp.isPlaying) mp.start() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching {
                playerHolder[0]?.release()
                playerHolder[0] = null
                surfaceHolder[0]?.release()
                surfaceHolder[0] = null
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                        val surface = Surface(st)
                        surfaceHolder[0] = surface
                        val mp = MediaPlayer()
                        playerHolder[0] = mp
                        runCatching {
                            val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.xyloryn_showroom}")
                            mp.setDataSource(ctx, uri)
                            mp.setSurface(surface)
                            mp.setVolume(0f, 0f)
                            mp.isLooping = isLooping
                            mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                if (vw > 0 && vh > 0 && width > 0 && height > 0) {
                                    applyCenterCropTransform(this@apply, width, height, vw, vh)
                                }
                            }
                            mp.setOnPreparedListener { player ->
                                player.start()
                            }
                            mp.setOnCompletionListener { player ->
                                if (!player.isLooping) {
                                    latestOnComplete()
                                }
                            }
                            mp.prepareAsync()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                        val mp = playerHolder[0] ?: return
                        runCatching {
                            if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                                applyCenterCropTransform(this@apply, width, height, mp.videoWidth, mp.videoHeight)
                            }
                        }
                    }

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        runCatching {
                            playerHolder[0]?.release()
                            playerHolder[0] = null
                            surfaceHolder[0]?.release()
                            surfaceHolder[0] = null
                        }
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
            }
        }
    )
}

private fun applyCenterCropTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    var scaleX = 1f
    var scaleY = 1f
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
    } else {
        scaleY = viewRatio / videoRatio
    }
    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}
