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

import org.junit.Assert.*
import org.junit.Test

class Fase54Test {
    @Test fun radar30PorCientoMenos() {
        assertEquals(1.0f, RadarAjustesCore.escalaRadar, 0.001f)
        assertEquals(5000, RadarAjustesCore.rotacionRadarMs)
        assertEquals(259, RadarAjustesCore.altoRadarDp)
        assertEquals(370 * 70 / 100, RadarAjustesCore.altoRadarDp)
        assertEquals(231, RadarAjustesCore.altoRadarMinDp)
    }

    @Test fun ajustesSeAplicanConLimites() {
        assertEquals(1, RadarAjustesCore.intervalo54(0))
        assertEquals(60, RadarAjustesCore.intervalo54(999))
        assertEquals(5, RadarAjustesCore.intervalo54(5))
        assertEquals(1.5, RadarAjustesCore.sensibilidad54(0.5), 0.001)
        assertEquals(4.0, RadarAjustesCore.sensibilidad54(9.0), 0.001)
        assertEquals(0, RadarAjustesCore.contorno54(-5))
        assertEquals(100, RadarAjustesCore.ancho54(500))
        // Contorno y ancho mueven de verdad borde y escala.
        assertTrue(TemaAjustesCore.bordeDp(100).value >
            TemaAjustesCore.bordeDp(0).value)
        assertTrue(TemaAjustesCore.escalaControles(100) >
            TemaAjustesCore.escalaControles(0))
    }

    @Test fun fuentesDescargarSubirZip() {
        assertTrue(RadarAjustesCore.catalogo.isNotEmpty())
        assertEquals("https://fonts.googleapis.com/css?family=Exo+2",
            RadarAjustesCore.urlCss54("Exo 2"))
        val css = "@font-face{src:url(https://fonts.gstatic.com/x.ttf)}"
        assertEquals("https://fonts.gstatic.com/x.ttf",
            RadarAjustesCore.urlFuente54(css))
        assertTrue(RadarAjustesCore.esFuente54("a/b/Fuente.TTF"))
        assertTrue(RadarAjustesCore.esFuente54("fuente.otf"))
        assertFalse(RadarAjustesCore.esFuente54("fuente.zip"))
        assertTrue(RadarAjustesCore.esZip54("fuentes.zip", byteArrayOf(1, 2)))
        assertTrue(RadarAjustesCore.esZip54("sin-ext",
            byteArrayOf('P'.code.toByte(), 'K'.code.toByte(), 3)))
        assertTrue(RadarAjustesCore.cabeceraFuente54(
            byteArrayOf(0, 1, 0, 0, 9)))
        assertTrue(RadarAjustesCore.cabeceraFuente54(
            "OTTOxxxx".toByteArray()))
        assertFalse(RadarAjustesCore.cabeceraFuente54(
            "PKxx".toByteArray()))
        assertEquals("Mi_Fuente.ttf",
            RadarAjustesCore.nombreSeguro54("../../Mi Fuente.ttf"))
        assertEquals("fonts/Regular.ttf", RadarAjustesCore.elegirEnZip54(
            listOf("fonts/Bold.ttf" to 900, "fonts/Regular.ttf" to 100,
                "leeme.txt" to 9999)))
        assertNull(RadarAjustesCore.elegirEnZip54(listOf("a.txt" to 10)))
    }
    @Test fun diezMercadosCompletosYApartados() {
        assertEquals(10, Mercados54.lista.size)
        assertEquals(listOf("CRIPTO","ACCIONES","FOREX","MATERIAS PRIMAS",
            "INDICES","BONOS","ETF","DERIVADOS","REITS","MERCADO MONETARIO"),
            Mercados54.lista.map { it.titulo })
        assertTrue(Mercados54.lista.all { it.activos.size >= 8 })
        assertTrue(Mercados54.todos.all { it.claveFuente.isNotBlank() })
        val numeros = ApartadosCore.apartados.flatMap { it.funciones }
            .map { it.numero }
        listOf("050","051","052","053","054","055","056","057")
            .forEach { assertTrue(it, it in numeros) }
        val pos = Posicion54("SPY", 2.0, 100.0)
        assertEquals(240.0, Portafolio54.valor(pos, 120.0)!!, 0.001)
        assertEquals(40.0, Portafolio54.pnl(pos, 120.0)!!, 0.001)
    }
    @Test fun iconosOficialesTodosMercados() {
        // Prioritarios sin excepcion.
        assertTrue(marcaOficial50("NVDA").oficial)
        assertEquals(TipoMarca50.NVIDIA, marcaOficial50("NVIDIA").tipo)
        assertEquals(TipoMarca50.SP500, marcaOficial50("S&P 500").tipo)
        assertEquals(TipoMarca50.SP500, marcaOficial50("S&P500").tipo)
        assertTrue(marcaOficial50("HBAR").oficial)
        assertEquals(TipoMarca50.HEDERA, marcaOficial50("Hedera").tipo)
        Mercados54.todos.forEach { def ->
            assertTrue(def.simbolo, marcaOficial50(def.simbolo).oficial)
        }
    }
    @Test fun solMismaFuenteQueBtcYSecciones() {
        val sol = ACTIVOS.first { it.simbolo == "SOL" }
        val btc = ACTIVOS.first { it.simbolo == "BTC" }
        assertEquals(btc.fuente, sol.fuente)
        assertEquals("SOLUSD", sol.claveFuente)
        val visibles = ApartadosCore.apartados
            .filter { it.numero !in setOf("001", "006", "038") }
        assertEquals(5, visibles.size)
        // Funciones no eliminadas: siguen en el catalogo.
        assertTrue(ApartadosCore.apartados.any { it.numero == "001" })
        assertTrue(ApartadosCore.apartados.any { it.numero == "006" })
        assertTrue(ApartadosCore.apartados.any { it.numero == "038" })
    }
}
