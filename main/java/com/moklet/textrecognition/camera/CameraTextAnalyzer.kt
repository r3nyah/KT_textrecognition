package com.moklet.textrecognition.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.moklet.textrecognition.ml.TextRecognizerClient
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executor

object CameraTextAnalyzer {

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    fun startCamera(
        context: Context,
        previewView: PreviewView,
        cameraProvider: ProcessCameraProvider,
        executor: Executor,
        onTextDetected: (String) -> Unit
    ) {
        val preview = Preview.Builder().build().apply {
            setSurfaceProvider(previewView.surfaceProvider)
        }

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { analyzer ->

                analyzer.setAnalyzer(executor,
                    @OptIn(ExperimentalGetImage::class)
                    { imageProxy ->

                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            TextRecognizerClient.recognizeText(image) { result ->
                                onTextDetected(result)
                            }
                        }
                        imageProxy.close()
                    }
                )
            }

        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(
            context as androidx.lifecycle.LifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            analysis
        )
    }
}
