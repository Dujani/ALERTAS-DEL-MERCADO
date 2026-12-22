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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Corrección 0.4.1 por el reporte real de Dujani: grafo que no
 * respondía al tocar, gráficos inaccesibles y carga lenta.
 */
class Correccion041Test {

    private fun recurso(nombre: String): String =
        javaClass.classLoader!!.getResourceAsStream(nombre)!!
            .bufferedReader().readText()

    @Test
    fun toqueEnNodoConRadioEnDp() {
        // Lienzo típico de un teléfono denso: 1080 px de ancho.
        // Radio táctil 30 dp a densidad 3 = 90 px.
        val posiciones = mapOf(
            "btc" to (540f to 200f),
            "eth" to (200f to 500f),
            "oro" to (880f to 500f)
        )
        // Toque a 60 px del centro de BTC (20 dp): debe acertar.
        assertEquals("btc", nodoEnToque(posiciones, 600f, 200f, 90f))
        // Toque exacto en ETH.
        assertEquals("eth", nodoEnToque(posiciones, 200f, 500f, 90f))
        // Toque lejos de todo: ninguno.
        assertNull(nodoEnToque(posiciones, 540f, 900f, 90f))
        // Con el radio viejo de 44 px el primer toque fallaba:
        assertNull(nodoEnToque(posiciones, 600f, 200f, 44f))
    }

    @Test
    fun toqueEnAristaConTolerancia() {
        val posiciones = mapOf(
            "btc" to (100f to 100f),
            "eth" to (500f to 100f),
            "oro" to (300f to 600f)
        )
        val aristas = listOf(
            AristaGrafo(
                "btc", "eth", TipoArista.CORRELACION, 0.8,
                "evidencia", "Alta", "30 días", 0L
            ),
            AristaGrafo(
                "btc", "oro", TipoArista.COMENCION, 0.5,
                "evidencia", "Media", "noticias", 0L
            )
        )
        // A 40 px de la línea BTC-ETH (tolerancia 20 dp = 60 px): acierta.
        assertEquals(
            "eth",
            aristaEnToque(aristas, posiciones, 300f, 140f, 60f)?.hasta
        )
        // Lejos de ambas líneas: ninguna.
        assertNull(aristaEnToque(aristas, posiciones, 900f, 900f, 60f))
        // Distancia al segmento con proyección fuera: al extremo.
        assertEquals(
            100f, distanciaAlSegmento(0f, 100f, 100f, 100f, 500f, 100f), 0.01f
        )
    }

    @Test
    fun puntosKrakenConHoraReal() {
        val json = """{"error":[],"result":{"XXBTZUSD":[
            [1700000000,"100","101","99","100.5","100","1.5",10],
            [1700003600,"100.5","102","100","101.5","101","2.5",12],
            [1700007200,"101.5","103","101","102.5","102","2.0",11]
        ],"last":1700007200}}"""
        val puntos = parseKrakenOhlcPuntos(json)
        assertTrue(puntos.size >= 3)
        assertTrue(puntos.all { it.precio > 0 && it.tiempoEn > 0 })
        assertEquals(
            puntos.map { it.tiempoEn }.sorted(), puntos.map { it.tiempoEn }
        )
        assertNotNull(variacionSerie(puntos))
    }

    @Test
    fun puntosYahooConHoraReal() {
        val puntos = parseYahooPuntos(recurso("yahoo-gc.json"))
        assertTrue(puntos.size >= 3)
        assertTrue(puntos.all { it.precio > 0 && it.tiempoEn > 0 })
        assertEquals(
            puntos.map { it.tiempoEn }.sorted(), puntos.map { it.tiempoEn }
        )
    }

    @Test
    fun reducirPuntosConservaExtremosYUltimo() {
        val puntos = (0 until 1000).map { i ->
            PuntoGrafico(i * 60_000L, 100.0 + (i % 50) - if (i == 777) 90.0 else 0.0)
        }
        val reducidos = reducirPuntos(puntos, 240)
        assertTrue(reducidos.size <= 260)
        assertEquals(puntos.first(), reducidos.first())
        assertEquals(puntos.last(), reducidos.last())
        // El mínimo global (la caída del punto 777) sobrevive a la reducción.
        assertTrue(reducidos.any { it.precio == puntos.minOf { p -> p.precio } })
        assertEquals(
            reducidos.map { it.tiempoEn }.sorted(),
            reducidos.map { it.tiempoEn }
        )
    }

    @Test
    fun variacionSerieSinDatosEsNula() {
        assertNull(variacionSerie(emptyList()))
        assertNull(variacionSerie(listOf(PuntoGrafico(0L, 10.0))))
        assertEquals(
            10.0,
            variacionSerie(
                listOf(PuntoGrafico(0L, 100.0), PuntoGrafico(1L, 110.0))
            )!!,
            0.001
        )
    }
}
