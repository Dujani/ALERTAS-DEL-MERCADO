// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*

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
        // Fase 98: 048 borrado de Ajustes por orden de Dujani.
        assertEquals(56, numeros.size)
        assertEquals((1..57).map { "%03d".format(it) }.toSet() - "048",
            numeros.toSet())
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
