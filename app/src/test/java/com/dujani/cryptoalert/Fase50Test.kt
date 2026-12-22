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
