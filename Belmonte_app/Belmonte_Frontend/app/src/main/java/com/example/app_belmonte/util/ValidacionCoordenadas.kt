package com.example.app_belmonte.util

/** Validación pura comprobable con pruebas unitarias sin dispositivo Android. */
fun coordenadasValidas(latitudOrigen: Double?, longitudOrigen: Double?,
                       latitudDestino: Double?, longitudDestino: Double?): Boolean =
    latitudOrigen != null && longitudOrigen != null && latitudDestino != null && longitudDestino != null &&
    latitudOrigen.isFinite() && longitudOrigen.isFinite() && latitudDestino.isFinite() && longitudDestino.isFinite() &&
    latitudOrigen in -90.0..90.0 && latitudDestino in -90.0..90.0 &&
    longitudOrigen in -180.0..180.0 && longitudDestino in -180.0..180.0
