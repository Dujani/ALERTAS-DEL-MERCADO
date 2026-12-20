package com.dujani.cryptoalert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class Fase42Test {
    @Test fun inventario48Detalle() {
        assertEquals(48, Fase42Core.pantallas.size)
        assertEquals("001", Fase42Core.pantallas.first().numero)
        assertEquals("048", Fase42Core.pantallas.last().numero)
        assertEquals("INICIO", Fase42Core.porNumero("001").titulo)
        assertEquals("BALLENAS", Fase42Core.porNumero("013").titulo)
        assertTrue(Fase42Core.pantallas.all { it.titulo.isNotBlank() && it.subtitulo.isNotBlank() })
        assertEquals(48, Fase42Core.pantallas.map { it.numero }.distinct().size)
    }
}
