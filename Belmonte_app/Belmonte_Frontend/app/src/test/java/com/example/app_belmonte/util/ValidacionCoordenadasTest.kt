package com.example.app_belmonte.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionCoordenadasTest {
    @Test fun coordenadasDePruebaSonValidas() {
        assertTrue(coordenadasValidas(-33.4489, -70.6693, -33.3930, -70.7858))
    }
    @Test fun latitudFueraDeRangoNoEsValida() {
        assertFalse(coordenadasValidas(-91.0, -70.6693, -33.3930, -70.7858))
    }
    @Test fun longitudFueraDeRangoNoEsValida() {
        assertFalse(coordenadasValidas(-33.4489, -181.0, -33.3930, -70.7858))
    }
    @Test fun noAceptaNulosNiValoresNoFinitos() {
        assertFalse(coordenadasValidas(null, -70.6693, -33.3930, -70.7858))
        assertFalse(coordenadasValidas(Double.NaN, -70.6693, -33.3930, -70.7858))
    }
}
