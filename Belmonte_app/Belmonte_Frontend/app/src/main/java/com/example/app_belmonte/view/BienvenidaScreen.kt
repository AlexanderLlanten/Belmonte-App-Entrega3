package com.example.app_belmonte.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun BienvenidaScreen(onFinalizar: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1600)
        onFinalizar()
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF1B4032)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(100.dp).background(Color.White, RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("B", fontSize = 62.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B4032))
        }
        Spacer(Modifier.height(22.dp))
        Text("BELMONTE", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp, color = Color.White)
        Spacer(Modifier.height(7.dp))
        Text("MOVILIDAD CORPORATIVA", color = Color(0xFFE2C693),
            letterSpacing = 2.sp, fontSize = 11.sp)
    }
}
