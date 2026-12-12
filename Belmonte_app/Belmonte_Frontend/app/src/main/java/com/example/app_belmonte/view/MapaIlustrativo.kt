package com.example.app_belmonte.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.app_belmonte.ui.theme.BelmonteBlue
import com.example.app_belmonte.ui.theme.BelmonteGreen

@Composable
fun MapaIlustrativo(origen: String, destino: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Mapa ilustrativo del traslado", style = MaterialTheme.typography.titleMedium)
            Text("Dibujo de ejemplo; no representa una ubicación o ruta real.")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFFE6EEE8), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Calles rectas simuladas en segundo plano.
                    for (i in 1..5) {
                        val y = size.height * i / 6
                        drawLine(
                            color = Color(0xFFBFCEC4),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                    for (i in 1..5) {
                        val x = size.width * i / 6
                        drawLine(
                            color = Color(0xFFBFCEC4),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Trayecto ficticio en forma de L, sin GPS ni Google Maps.
                    val a = Offset(size.width * 0.17f, size.height * 0.73f)
                    val b = Offset(size.width * 0.42f, size.height * 0.73f)
                    val c = Offset(size.width * 0.42f, size.height * 0.32f)
                    val d = Offset(size.width * 0.82f, size.height * 0.32f)
                    val ruta = listOf(a, b, c, d)
                    for (i in 0 until ruta.size - 1) {
                        drawLine(
                            color = BelmonteBlue,
                            start = ruta[i],
                            end = ruta[i + 1],
                            strokeWidth = 8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(color = BelmonteGreen, radius = 12.dp.toPx(), center = a)
                    drawCircle(color = BelmonteBlue, radius = 12.dp.toPx(), center = d)
                    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = a)
                    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = d)
                }
            }
            Text("● Punto de inicio: $origen")
            Text("● Punto de llegada: $destino")
            Text(
                "Este esquema es fijo: no calcula distancias, ubicación ni indicaciones.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}