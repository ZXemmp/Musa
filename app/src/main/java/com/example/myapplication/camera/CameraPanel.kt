package com.example.myapplication.camera

// Adaptado de SensorLab (edu.utp.sensorlab.camera.CameraPanel).
// Cambio principal: la foto se guarda en almacenamiento de la app y se devuelve su ruta,
// para asociarla a una obra y recuperarla después de reiniciar.

import android.content.Context
import android.os.Environment
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CameraPanel(
    onPhotoSaved: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    var isReady by remember { mutableStateOf(false) }
    var isInit by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Iniciando cámara...") }

    DisposableEffect(context, lifecycleOwner, previewView, imageCapture) {
        var disposed = false
        var cameraProvider: ProcessCameraProvider? = null

        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener({
            if (!disposed) {
                try {
                    val provider = providerFuture.get()
                    cameraProvider = provider

                    val preview = Preview.Builder().build()
                    preview.setSurfaceProvider(previewView.surfaceProvider)

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    if (provider.hasCamera(cameraSelector)) {
                        provider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
                        message = "Cámara lista. Encuadra la obra y toma la fotografía."
                        isReady = true
                    } else {
                        message = "Este dispositivo no tiene cámara trasera disponible."
                        isReady = false
                    }
                } catch (exception: SecurityException) {
                    message = "Permiso de cámara denegado."
                    isReady = false
                } catch (exception: Exception) {
                    message = "Error al iniciar la cámara: ${exception.message ?: "error desconocido"}"
                    isReady = false
                }
                isInit = false
            }
        }, executor)

        onDispose {
            disposed = true
            cameraProvider?.unbindAll()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .clip(RoundedCornerShape(20.dp))
        )

        if (isInit) {
            CircularProgressIndicator()
        }

        Text(text = message, style = MaterialTheme.typography.bodyMedium)

        Button(
            onClick = {
                isSaving = true
                message = "Capturando fotografía..."
                capturarFoto(
                    context = context,
                    imageCapture = imageCapture,
                    alExito = { archivo ->
                        isSaving = false
                        message = "Fotografía guardada."
                        onPhotoSaved(archivo.absolutePath)
                    },
                    alFallar = { error ->
                        isSaving = false
                        message = error
                    }
                )
            },
            enabled = isReady && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(if (isSaving) "Guardando..." else "Capturar fotografía")
        }
    }
}

private fun crearArchivoFoto(context: Context): File {
    val directorio = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        ?: File(context.filesDir, "Pictures")

    if (!directorio.exists() && !directorio.mkdirs()) {
        throw IllegalStateException("No se pudo crear el directorio de fotografías")
    }

    val marca = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
    return File(directorio, "Musa_$marca.jpg")
}

private fun capturarFoto(
    context: Context,
    imageCapture: ImageCapture,
    alExito: (File) -> Unit,
    alFallar: (String) -> Unit
) {
    val archivo = try {
        crearArchivoFoto(context)
    } catch (exception: Exception) {
        alFallar("No se pudo preparar el archivo: ${exception.message ?: "error desconocido"}")
        return
    }

    val opciones = ImageCapture.OutputFileOptions.Builder(archivo).build()

    imageCapture.takePicture(
        opciones,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                alExito(archivo)
            }

            override fun onError(exception: ImageCaptureException) {
                alFallar("Error al capturar: ${exception.message ?: "error desconocido"}")
            }
        }
    )
}
