package com.example.app_belmonte.view

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BotonVolver(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Text(
            text = "←",
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun EtiquetaEstado(estado: String) {
    val fondo: Color
    val texto: Color
    when (estado) {
        "PENDIENTE" -> {
            fondo = Color(0xFFFFF0D6)
            texto = Color(0xFF885600)
        }
        "ASIGNADO" -> {
            fondo = Color(0xFFDDECF6)
            texto = Color(0xFF234D62)
        }
        "EN_CURSO" -> {
            fondo = Color(0xFFE5EEE2)
            texto = Color(0xFF344B37)
        }
        "FINALIZADO" -> {
            fondo = Color(0xFFDDF3E4)
            texto = Color(0xFF176B39)
        }
        else -> {
            fondo = Color(0xFFE7E7E7)
            texto = Color(0xFF343434)
        }
    }
    Surface(color = fondo, shape = RoundedCornerShape(50.dp)) {
        Text(
            text = estado.replace("_", " "),
            color = texto,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}