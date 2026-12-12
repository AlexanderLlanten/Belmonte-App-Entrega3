package com.example.app_belmonte.view

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

/** Genera la imagen del pase a partir del código emitido por el servicio de traslados. */
@Composable
fun QrTraslado(codigo: String) {
    val lado = 400
    val imagen = remember(codigo) {
        try {
            val matriz = QRCodeWriter().encode(
                codigo,
                BarcodeFormat.QR_CODE,
                lado,
                lado
            )
            val pixeles = IntArray(lado * lado) { posicion ->
                val x = posicion % lado
                val y = posicion / lado
                if (matriz.get(x, y)) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            }
            Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixeles, 0, lado, 0, 0, lado, lado)
            }.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    if (imagen == null) {
        Text("No se pudo generar el código QR")
    } else {
        Box(
            modifier = Modifier
                .background(Color.White)
                .padding(12.dp)
        ) {
            Image(
                bitmap = imagen,
                contentDescription = "Código QR del pase del traslado",
                modifier = Modifier.size(220.dp)
            )
        }
    }
}

/** Abre la cámara con el lector QR de Google Play Services. */
@Composable
fun BotonEscanearQr(
    onCodigoLeido: (String) -> Unit,
    habilitado: Boolean = true
) {
    val context = LocalContext.current
    val lector = remember(context) {
        val opciones = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        GmsBarcodeScanning.getClient(context, opciones)
    }

    Button(
        onClick = {
            lector.startScan()
                .addOnSuccessListener { resultado ->
                    val codigo = resultado.rawValue?.trim().orEmpty()
                    if (codigo.isNotBlank()) {
                        onCodigoLeido(codigo)
                    } else {
                        Toast.makeText(
                            context,
                            "El QR leído está vacío",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnCanceledListener {
                    // Si el conductor cancela, no se modifica el viaje.
                }
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        "No se pudo abrir el lector. Puedes ingresar el código manualmente.",
                        Toast.LENGTH_LONG
                    ).show()
                }
        },
        enabled = habilitado
    ) {
        Text("Escanear QR con cámara")
    }
}