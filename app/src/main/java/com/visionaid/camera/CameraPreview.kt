package com.visionaid.camera

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

private const val TAG = "CameraPreview"
private const val FPS_REPORT_INTERVAL_NANOS = 500_000_000L

/**
 * Back camera preview plus a frame-analysis stream.
 *
 * The camera runs only while this composable is on screen. Removing it from the UI unbinds
 * the camera, so the camera can never keep running unnoticed.
 *
 * Phase 1: the analyzer only measures frame rate. Phase 2 plugs the object detector into the
 * same analyzer (see ARCHITECTURE.md, Pipeline 1).
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onFrameRate: (Double) -> Unit,
    onError: (Throwable) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnFrameRate by rememberUpdatedState(onFrameRate)
    val currentOnError by rememberUpdatedState(onError)

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // The picture itself carries no information for a screen-reader user.
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }

    DisposableEffect(lifecycleOwner) {
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        var disposed = false

        providerFuture.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = providerFuture.get().also { provider = it }
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val meter = FrameRateMeter()
                var lastReport = 0L
                val analysis = ImageAnalysis.Builder()
                    // Always analyse the newest frame; never build up a backlog (stale frames
                    // would make later obstacle warnings late).
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(analysisExecutor) { image ->
                            val now = System.nanoTime()
                            val fps = meter.onFrame(now)
                            image.close()
                            if (now - lastReport > FPS_REPORT_INTERVAL_NANOS) {
                                lastReport = now
                                currentOnFrameRate(fps)
                            }
                        }
                    }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis,
                )
            } catch (e: Exception) {
                Log.e(TAG, "Camera bind failed", e)
                currentOnError(e)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            provider?.unbindAll()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
