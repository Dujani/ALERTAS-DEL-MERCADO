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
import kotlin.math.exp

class IntermercadoTest {

    private val dia0 = 1_700_000_000_000L - (1_700_000_000_000L % DIA_MS)

    private fun serie(id: String, rendimientos: List<Double>, desdeDia: Int = 0): SerieActivo {
        var precio = 100.0
        val puntos = ArrayList<PuntoSerie>()
        puntos += PuntoSerie(dia0 + desdeDia * DIA_MS, precio)
        rendimientos.forEachIndexed { i, r ->
            precio *= exp(r)
            puntos += PuntoSerie(dia0 + (desdeDia + i + 1) * DIA_MS, precio)
        }
        return SerieActivo(id, puntos, "prueba", dia0)
    }

    @Test
    fun pearsonPerfectoEInverso() {
        assertEquals(1.0, pearson(listOf(1.0, 2.0, 3.0), listOf(2.0, 4.0, 6.0))!!, 1e-9)
        assertEquals(-1.0, pearson(listOf(1.0, 2.0, 3.0), listOf(6.0, 4.0, 2.0))!!, 1e-9)
        assertNull(pearson(listOf(1.0, 1.0, 1.0), listOf(1.0, 2.0, 3.0)))
        assertNull(pearson(listOf(1.0, 2.0), listOf(1.0, 2.0)))
    }

    @Test
    fun rendimientosConHuecoGrandeNoSeInventan() {
        val puntos = listOf(
            PuntoSerie(dia0, 100.0),
            PuntoSerie(dia0 + DIA_MS, 101.0),
            // Hueco de 10 días: ese tramo no genera rendimiento.
            PuntoSerie(dia0 + 11 * DIA_MS, 110.0),
            PuntoSerie(dia0 + 12 * DIA_MS, 111.0)
        )
        val r = rendimientosPorDia(puntos)
        assertEquals(2, r.size)
        assertTrue((dia0 + 11 * DIA_MS) !in r)
    }

    @Test
    fun correlacionConMuestrasSuficientesYCambioAnterior() {
        // 70 días: primera mitad idéntica (r=1), segunda mitad inversa (r=-1).
        val base = (1..35).map { if (it % 2 == 0) 0.01 else -0.012 }
        val a = serie("btc", base + base)
        val b = serie("eth", base + base.map { -it })
        val ahora = dia0 + 71 * DIA_MS
        val pares = calcularCorrelaciones(listOf(a, b), 30, ahora)
        assertEquals(1, pares.size)
        val par = pares.first()
        assertTrue(par.muestras >= muestrasMinimas(30))
        assertTrue(par.coeficiente < -0.9)
        assertNotNull(par.coeficienteAnterior)
        assertTrue((par.cambio ?: 0.0) < -1.5)
        // Y esa ruptura supera el umbral por defecto.
        assertEquals(1, rupturasCorrelacion(pares, 0.35).size)
        assertEquals(0, rupturasCorrelacion(pares, 2.5).size)
    }

    @Test
    fun sinMuestrasSuficientesNoHayCoeficiente() {
        val a = serie("btc", listOf(0.01, -0.01, 0.02))
        val b = serie("eth", listOf(0.01, -0.01, 0.02))
        val pares = calcularCorrelaciones(listOf(a, b), 90, dia0 + 10 * DIA_MS)
        assertTrue(pares.isEmpty())
    }

    @Test
    fun alineacionConHuecosDistintos() {
        // b empieza 20 días después: solo cuentan los días comunes.
        val base = (1..60).map { if (it % 3 == 0) 0.015 else -0.008 }
        val a = serie("btc", base)
        val b = serie("oro", base.drop(20), desdeDia = 20)
        val pares = calcularCorrelaciones(listOf(a, b), 90, dia0 + 61 * DIA_MS)
        assertEquals(1, pares.size)
        assertEquals(40, pares.first().muestras)
        assertTrue(pares.first().coeficiente > 0.99)
    }

    @Test
    fun divergenciaSoloContraLoEsperado() {
        val par = CorrelacionPar("btc", "nasdaq", 30, 0.8, 25, dia0)
        val divergen = detectarDivergencias(
            listOf(par), mapOf("btc" to 2.0, "nasdaq" to -1.5), 1.0
        )
        assertEquals(1, divergen.size)
        // Mismo signo con correlación positiva: no es divergencia.
        assertTrue(
            detectarDivergencias(
                listOf(par), mapOf("btc" to 2.0, "nasdaq" to 1.5), 1.0
            ).isEmpty()
        )
        // Bajo el umbral: tampoco.
        assertTrue(
            detectarDivergencias(
                listOf(par), mapOf("btc" to 0.4, "nasdaq" to -1.5), 1.0
            ).isEmpty()
        )
        // Correlación negativa: signos opuestos es lo esperado.
        val inverso = CorrelacionPar("oro", "usd", 30, -0.7, 25, dia0)
        assertTrue(
            detectarDivergencias(
                listOf(inverso), mapOf("oro" to 1.5, "usd" to -1.2), 1.0
            ).isEmpty()
        )
        assertEquals(
            1,
            detectarDivergencias(
                listOf(inverso), mapOf("oro" to 1.5, "usd" to 1.2), 1.0
            ).size
        )
    }

    private fun expediente(
        id: String, activos: List<String>, entidades: List<String>
    ) = Expediente(
        id = id, titulo = "Titular $id", items = emptyList(),
        estado = EstadoVerificacion.CONFIRMADA, motivoEstado = "prueba",
        activos = activos, entidades = entidades, tono = "Neutral",
        contradicciones = emptyList(), republicada = false,
        categorias = listOf("Cripto"), primeraVistaEn = dia0,
        ultimaPublicacionEn = dia0, transiciones = emptyList()
    )

    @Test
    fun aristasTipificadasConEvidencia() {
        val correlaciones = listOf(
            CorrelacionPar("btc", "eth", 30, 0.82, 26, dia0),
            CorrelacionPar("btc", "oro", 30, 0.10, 26, dia0) // bajo umbral: fuera
        )
        val expedientes = listOf(
            expediente("e1", listOf("btc", "xrp"), listOf("Kraken")),
            expediente("e2", listOf("btc", "xrp"), listOf("Kraken"))
        )
        val aristas = construirAristas(correlaciones, expedientes, dia0)
        val deCorrelacion = aristas.filter { it.tipo == TipoArista.CORRELACION }
        assertEquals(1, deCorrelacion.size)
        assertTrue(deCorrelacion.first().evidencia.contains("26"))
        val comencionActivos = aristas.first {
            it.tipo == TipoArista.COMENCION && it.desde == "btc" && it.hasta == "xrp"
        }
        assertEquals(listOf("e1", "e2"), comencionActivos.expedienteIds)
        assertTrue(
            aristas.any {
                it.tipo == TipoArista.COMENCION && it.desde == "Kraken"
            }
        )
        assertTrue(
            aristas.any {
                it.tipo == TipoArista.ESTRUCTURAL &&
                    setOf(it.desde, it.hasta) == setOf("oro", "usd")
            }
        )
        assertTrue(aristas.all { it.evidencia.isNotBlank() && it.confianza.isNotBlank() })
    }

    @Test
    fun contagioExcluyeElPropioExpedienteYDaHipotesis() {
        val exp = expediente("e1", listOf("btc"), listOf("Kraken"))
        val aristas = construirAristas(
            listOf(CorrelacionPar("btc", "nasdaq", 30, 0.75, 26, dia0)),
            listOf(exp), dia0
        )
        val cadena = cadenaContagio(
            exp, aristas, ACTIVOS.associate { it.id to it.simbolo }
        )
        assertTrue(cadena.any { it.assetId == "nasdaq" })
        assertTrue(cadena.none { it.assetId == "btc" })
        assertTrue(cadena.all { it.hipotesis.contains("invalidaría") })
    }

    @Test
    fun parsersHistoricos() {
        val kraken = """{"error":[],"result":{"XXBTZUSD":[
            [1700000000,"100","101","99","100.5","100","1.5",10],
            [1700086400,"100.5","102","100","101.5","101","2.5",12]
        ],"last":1700086400}}"""
        val puntosK = parseKrakenOhlcDiario(kraken)
        assertEquals(2, puntosK.size)
        assertEquals(101.5, puntosK.last().cierre, 1e-9)

        val yahoo = """{"chart":{"result":[{"timestamp":[1700000000,1700086400,1700172800],
            "indicators":{"quote":[{"close":[50.0,null,52.0]}]}}],"error":null}}"""
        val puntosY = parseYahooHistorico(yahoo)
        // El cierre nulo se descarta, no se rellena.
        assertEquals(2, puntosY.size)
        assertEquals(52.0, puntosY.last().cierre, 1e-9)
    }
}
