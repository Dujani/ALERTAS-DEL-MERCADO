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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase50Test {
    @Test fun formatoSensibilidadNoCierraAjustes() {
        // Regresion del registro real: %.1F lanzaba
        // UnknownFormatConversionException al entrar a AJUSTES.
        assertEquals("2.5", MarcasOficialesCore.sensibilidadTexto50(2.5f))
        assertEquals("+0.42", MarcasOficialesCore.coeficienteTexto50(0.42))
        assertTrue(MarcasOficialesCore.formatosAuditados.none { "%F" in it })
    }

    @Test fun marcasOficialesUniverso() {
        val simbolos = ACTIVOS.map { it.simbolo } + "SOL"
        simbolos.forEach { simbolo ->
            assertTrue("$simbolo sin marca oficial",
                marcaOficial50(simbolo).oficial)
        }
        assertEquals(TipoMarca50.NASDAQ, marcaOficial50("NASDAQ").tipo)
        assertEquals(TipoMarca50.SP500, marcaOficial50("S&P 500").tipo)
        assertEquals(TipoMarca50.NVIDIA, marcaOficial50("NVIDIA").tipo)
        assertEquals("BTC", marcaOficial50("BTC/USDT").clave)
        assertEquals("SP500", marcaOficial50("^GSPC").clave)
        assertEquals("USD/MXN", marcaOficial50("MXN=X").clave)
    }

    @Test fun radarRojoBajistaVerdeAlcista() {
        assertEquals(0xFF36D17A, colorPuntoRadar50(1.25))
        assertEquals(0xFFF05B61, colorPuntoRadar50(-1.25))
    }

    @Test fun activoNuevoNoFingeOficial() {
        assertFalse(marcaOficial50("ZZZZ").oficial)
        assertEquals(6, MarcasOficialesCore.puntos.size)
    }
}
