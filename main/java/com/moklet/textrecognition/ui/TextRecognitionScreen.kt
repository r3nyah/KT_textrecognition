package com.moklet.textrecognition.ui


import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.moklet.textrecognition.camera.CameraTextAnalyzer
import java.util.concurrent.Executors


@Composable
fun TextRecognitionScreen() {
    val context = LocalContext.current
    var recognizedText by remember { mutableStateOf("") }


    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }


    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}


    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Live Text Recognition",
            style = MaterialTheme.typography.headlineMedium
        )


        Spacer(modifier = Modifier.height(12.dp))


        AndroidView(
            modifier = Modifier.weight(1f),
            factory = { ctx ->
                val previewView = PreviewView(ctx)


                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    CameraTextAnalyzer.startCamera(
                        ctx,
                        previewView,
                        cameraProvider,
                        executor
                    ) { text -> recognizedText = text }
                }, ContextCompat.getMainExecutor(ctx))


                previewView
            }
        )


        Spacer(modifier = Modifier.height(12.dp))
    }
}