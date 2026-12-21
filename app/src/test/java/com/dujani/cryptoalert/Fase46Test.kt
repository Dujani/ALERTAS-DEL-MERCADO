package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase46Test {
    @Test fun ochoApartadosTalCualImagen043() {
        assertEquals(listOf("Inicio", "Señales", "Mercado", "Ballenas",
            "Noticias", "Alertas", "Manual", "Ajustes"),
            Fase46Core.apartados.map { it.titulo })
        assertEquals(listOf("Resumen del mercado", "Oportunidades IA",
            "Precios en vivo", "Grandes movimientos", "Lo que mueve el precio",
            "Tus avisos activos", "Guía de uso", "Personaliza la app"),
            Fase46Core.apartados.map { it.subtitulo })
    }

    @Test fun cadaFuncionEnUnApartadoSinRejillaNumerada() {
        val numeros = Fase46Core.apartados.flatMap { a ->
            a.funciones.map { it.numero } }
        assertEquals(57, numeros.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet(), numeros.toSet())
        assertTrue(Fase46Core.salio.any { it.contains("rejilla numerada") })
    }

    @Test fun funcionesClaveEnSuApartado() {
        assertEquals("Ballenas", Fase46Core.apartadoDe("014")?.titulo)
        assertEquals("Alertas", Fase46Core.apartadoDe("007")?.titulo)
        assertEquals("Noticias", Fase46Core.apartadoDe("012")?.titulo)
        assertEquals("Mercado", Fase46Core.apartadoDe("045")?.titulo)
        assertEquals("Ajustes", Fase46Core.apartadoDe("036")?.titulo)
        assertEquals("Señales", Fase46Core.apartadoDe("029")?.titulo)
    }
}
