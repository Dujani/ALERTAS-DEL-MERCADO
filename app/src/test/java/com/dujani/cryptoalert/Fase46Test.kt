package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase46Test {
    @Test fun ochoApartadosTalCualImagen043() {
        assertEquals(listOf("Inicio", "Señales", "Mercado", "Ballenas",
            "Noticias", "Alertas", "Manual", "Ajustes"),
            ApartadosCore.apartados.map { it.titulo })
        assertEquals(listOf("Resumen del mercado", "Oportunidades IA",
            "Precios en vivo", "Grandes movimientos", "Lo que mueve el precio",
            "Tus avisos activos", "Guía de uso", "Personaliza la app"),
            ApartadosCore.apartados.map { it.subtitulo })
    }

    @Test fun cadaFuncionEnUnApartadoSinRejillaNumerada() {
        val numeros = ApartadosCore.apartados.flatMap { a ->
            a.funciones.map { it.numero } }
        assertEquals(57, numeros.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet(), numeros.toSet())
        assertTrue(ApartadosCore.salio.any { it.contains("rejilla numerada") })
    }

    @Test fun funcionesClaveEnSuApartado() {
        assertEquals("Ballenas", ApartadosCore.apartadoDe("014")?.titulo)
        assertEquals("Alertas", ApartadosCore.apartadoDe("007")?.titulo)
        assertEquals("Noticias", ApartadosCore.apartadoDe("012")?.titulo)
        assertEquals("Mercado", ApartadosCore.apartadoDe("045")?.titulo)
        assertEquals("Ajustes", ApartadosCore.apartadoDe("036")?.titulo)
        assertEquals("Señales", ApartadosCore.apartadoDe("029")?.titulo)
    }
}
