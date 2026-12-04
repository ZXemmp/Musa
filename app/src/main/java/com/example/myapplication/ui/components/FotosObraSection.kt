package com.example.myapplication.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import com.example.myapplication.camera.CameraPanel
import com.example.myapplication.data.local.FotoEntity
import java.io.File

// Cámara: pide permiso, toma la foto, la asocia a la obra y la muestra al volver a la ficha.
@Composable
fun FotosObraSection(
    obraId: Int,
    fotos: List<FotoEntity>,
    onAddPhoto: (String) -> Unit,
    onDeletePhoto: (FotoEntity) -> Unit
) {
    val context = LocalContext.current
    var mostrandoCamara by remember(obraId) { mutableStateOf(false) }
    var permisoDenegado by remember(obraId) { mutableStateOf(false) }
    var tienePermiso by remember(obraId) { mutableStateOf(tieneCamara(context)) }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermiso = concedido
        permisoDenegado = !concedido
        if (concedido) mostrandoCamara = true
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Mis fotos de esta obra",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = "Tus fotografías se guardan en el teléfono y siguen disponibles al reiniciar la app.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (mostrandoCamara) {
            CameraPanel(
                onPhotoSaved = { ruta ->
                    onAddPhoto(ruta)
                    mostrandoCamara = false
                }
            )
            OutlinedButton(
                onClick = { mostrandoCamara = false },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cerrar cámara") }
        } else {
            Button(
                onClick = {
                    if (tienePermiso) {
                        mostrandoCamara = true
                    } else {
                        pedirPermiso.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tomar foto de esta obra") }
        }

        if (permisoDenegado) {
            Text(
                text = "Sin permiso de cámara no podemos tomar fotos. Puedes concederlo en Ajustes > Aplicaciones > Musa.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (fotos.isEmpty()) {
            Text(
                text = "Aún no tienes fotos de esta obra.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fotos.forEach { foto ->
                    FotoMiniatura(foto = foto, onDelete = { onDeletePhoto(foto) })
                }
            }
        }
    }
}

@Composable
private fun FotoMiniatura(
    foto: FotoEntity,
    onDelete: () -> Unit
) {
    val imagen = remember(foto.rutaArchivo) { cargarMiniatura(foto.rutaArchivo) }

    Column(
        modifier = Modifier.width(150.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (imagen != null) {
                Image(
                    bitmap = imagen,
                    contentDescription = "Fotografía de la obra",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text("Foto no disponible", style = MaterialTheme.typography.labelSmall)
            }
        }
        OutlinedButton(onClick = onDelete) { Text("Eliminar") }
    }
}

private fun tieneCamara(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

// Carga una miniatura reducida y corrige la rotación indicada por EXIF.
private fun cargarMiniatura(ruta: String): ImageBitmap? {
    if (!File(ruta).exists()) return null
    return try {
        val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
        val bitmap = BitmapFactory.decodeFile(ruta, opciones) ?: return null
        val orientacion = ExifInterface(ruta).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        val grados = when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val final = if (grados == 0f) {
            bitmap
        } else {
            Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(grados) }, true
            )
        }
        final.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
