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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertasTest {
    private val ahora = 1_800_000_000_000L

    private fun quote(
        assetId: String = "btc",
        precio: Double = 100_000.0,
        var24: Double = 4.0,
        var1h: Double? = 1.8,
        volumenRatio: Double? = 2.4,
        datoEn: Long = ahora - 60_000L
    ) = Quote(
        assetId, precio, var24, listOf(precio), "Kraken", ahora,
        variacion1h = var1h, volumenRatio = volumenRatio, datoEn = datoEn
    )

    private fun regla(
        tipo: TipoRegla = TipoRegla.PRECIO,
        direccion: Direccion = Direccion.ENCIMA,
        umbral: Double = 99_000.0,
        activa: Boolean = true,
        enfriamientoMin: Int = 60,
        ultima: Long? = null
    ) = Regla(
        id = 1, assetId = "btc", tipo = tipo, direccion = direccion,
        umbral = umbral, activa = activa, enfriamientoMin = enfriamientoMin,
        creadaEn = ahora - 86_400_000L, ultimaDisparadaEn = ultima
    )

    @Test
    fun reglaPrecioEncimaYDebajo() {
        assertTrue(evaluarRegla(regla(), quote(), ahora).dispara)
        assertFalse(
            evaluarRegla(regla(umbral = 101_000.0), quote(), ahora).dispara
        )
        assertTrue(
            evaluarRegla(
                regla(direccion = Direccion.DEBAJO, umbral = 101_000.0), quote(), ahora
            ).dispara
        )
        assertFalse(
            evaluarRegla(
                regla(direccion = Direccion.DEBAJO, umbral = 99_000.0), quote(), ahora
            ).dispara
        )
    }

    @Test
    fun reglaVariacion1hY24h() {
        assertTrue(
            evaluarRegla(
                regla(TipoRegla.VAR_1H, Direccion.ENCIMA, 1.5), quote(), ahora
            ).dispara
        )
        assertFalse(
            evaluarRegla(
                regla(TipoRegla.VAR_1H, Direccion.ENCIMA, 2.0), quote(), ahora
            ).dispara
        )
        assertTrue(
            evaluarRegla(
                regla(TipoRegla.VAR_24H, Direccion.DEBAJO, -3.0),
                quote(var24 = -4.5), ahora
            ).dispara
        )
        // Sin variación 1 h de la fuente no se inventa: no dispara.
        val sinDato = evaluarRegla(
            regla(TipoRegla.VAR_1H, Direccion.ENCIMA, 0.1),
            quote(var1h = null), ahora
        )
        assertFalse(sinDato.dispara)
        assertNull(sinDato.valorObservado)
    }

    @Test
    fun reglaVolumenSoloConDatoReal() {
        assertTrue(
            evaluarRegla(
                regla(TipoRegla.VOLUMEN, Direccion.ENCIMA, 2.0), quote(), ahora
            ).dispara
        )
        assertFalse(
            evaluarRegla(
                regla(TipoRegla.VOLUMEN, Direccion.ENCIMA, 3.0), quote(), ahora
            ).dispara
        )
        // Activo sin volumen verificable (p. ej. DXY): nunca dispara por volumen.
        val sinVolumen = evaluarRegla(
            regla(TipoRegla.VOLUMEN, Direccion.ENCIMA, 1.0),
            quote(volumenRatio = null), ahora
        )
        assertFalse(sinVolumen.dispara)
    }

    @Test
    fun sinCotizacionFrescaNoDispara() {
        val r = evaluarRegla(regla(), null, ahora)
        assertFalse(r.dispara)
        assertTrue(r.motivo.contains("Sin dato fresco"))
        assertFalse(evaluarRegla(regla(activa = false), quote(), ahora).dispara)
    }

    @Test
    fun enfriamientoBloqueaRepeticion() {
        val reciente = regla(ultima = ahora - 30 * 60_000L, enfriamientoMin = 60)
        val bloqueada = evaluarRegla(reciente, quote(), ahora)
        assertFalse(bloqueada.dispara)
        assertTrue(bloqueada.motivo.contains("enfriamiento"))
        val pasada = regla(ultima = ahora - 61 * 60_000L, enfriamientoMin = 60)
        assertTrue(evaluarRegla(pasada, quote(), ahora).dispara)
    }

    @Test
    fun nivelesSegunEspecificacion() {
        assertEquals(NivelAlerta.INFORMATIVO, NivelAlerta.de(0))
        assertEquals(NivelAlerta.INFORMATIVO, NivelAlerta.de(24))
        assertEquals(NivelAlerta.BAJO, NivelAlerta.de(25))
        assertEquals(NivelAlerta.BAJO, NivelAlerta.de(44))
        assertEquals(NivelAlerta.MODERADO, NivelAlerta.de(45))
        assertEquals(NivelAlerta.MODERADO, NivelAlerta.de(64))
        assertEquals(NivelAlerta.ALTO, NivelAlerta.de(65))
        assertEquals(NivelAlerta.ALTO, NivelAlerta.de(84))
        assertEquals(NivelAlerta.CRITICO, NivelAlerta.de(85))
        assertEquals(NivelAlerta.CRITICO, NivelAlerta.de(100))
    }

    @Test
    fun puntuacionComponentesReales() {
        val cotizaciones = mapOf(
            "btc" to quote(),
            "eth" to quote("eth", 3_000.0, 3.0),
            "xrp" to quote("xrp", 2.0, 2.0),
            "xlm" to quote("xlm", 0.3, -1.0),
            "hbar" to quote("hbar", 0.05, 5.0)
        )
        val desglose = puntuarAlerta(
            regla(TipoRegla.VAR_24H, Direccion.ENCIMA, 3.0),
            quote(), 4.0, cotizaciones, ahora
        )
        assertEquals(16.0, desglose.magnitud, 0.01)          // |4 %| x 4
        assertEquals(17.5, desglose.volumen, 0.01)           // (2.4-1) x 12.5
        assertEquals(15.0, desglose.amplitud, 0.01)          // 3 de 4 misma dirección
        assertEquals(15.0, desglose.frescura, 0.01)          // dato de hace 1 min
        assertEquals(64, desglose.total)
        assertEquals(NivelAlerta.MODERADO, NivelAlerta.de(desglose.total))
        assertTrue(desglose.notas.isNotEmpty())
    }

    @Test
    fun puntuacionSinVolumenNiFrescura() {
        val vieja = quote(
            var24 = 1.0, volumenRatio = null, datoEn = ahora - 3 * 86_400_000L
        )
        val desglose = puntuarAlerta(
            regla(TipoRegla.VAR_24H, Direccion.ENCIMA, 0.5),
            vieja, 1.0, mapOf("btc" to vieja), ahora
        )
        assertEquals(0.0, desglose.volumen, 0.01)
        assertEquals(0.0, desglose.frescura, 0.01)
        assertEquals(0.0, desglose.amplitud, 0.01)
        assertEquals(4, desglose.total)
        assertEquals(NivelAlerta.INFORMATIVO, NivelAlerta.de(desglose.total))
    }

    @Test
    fun desgloseCodificaYDecodifica() {
        val original = Desglose(10.5, 5.0, 12.0, 15.0, listOf("nota uno", "nota dos"))
        val leido = Desglose.decodificar(original.codificar())
        assertEquals(10.5, leido.magnitud, 0.01)
        assertEquals(15.0, leido.frescura, 0.01)
        assertEquals(listOf("nota uno", "nota dos"), leido.notas)
        assertEquals(original.total, leido.total)
    }

    @Test
    fun seguimientoProgramacionCompleta() {
        val lista = crearSeguimientos(alertaId = 7, disparadaEn = ahora)
        assertEquals(listOf(5, 15, 30, 60, 240, 1440), lista.map { it.minutosObjetivo })
        assertEquals(ahora + 5 * 60_000L, lista[0].programadaPara)
        assertEquals(ahora + 1440 * 60_000L, lista[5].programadaPara)
        assertTrue(lista.all { it.estado == "PENDIENTE" && it.alertaId == 7L })
        assertEquals("+5 min", etiquetaObjetivo(5))
        assertEquals("+4 h", etiquetaObjetivo(240))
        assertEquals("+24 h", etiquetaObjetivo(1440))
    }

    @Test
    fun seguimientoRegistroATiempoTardeYSinDato() {
        val seg = crearSeguimientos(7, ahora).first() // +5 min
        val aTiempo = registrarSeguimiento(seg, 100_000.0, 101_000.0, ahora + 6 * 60_000L)
        assertEquals("REGISTRADA", aTiempo.estado)
        assertEquals(1.0, aTiempo.variacionDesdeAlerta ?: 0.0, 0.001)
        assertEquals(ahora + 6 * 60_000L, aTiempo.comprobadaEn)

        val tarde = registrarSeguimiento(seg, 100_000.0, 98_000.0, ahora + 90 * 60_000L)
        assertEquals("REGISTRADA_TARDE", tarde.estado)
        assertEquals(-2.0, tarde.variacionDesdeAlerta ?: 0.0, 0.001)
        // La hora registrada es la real tardía, no la programada.
        assertEquals(ahora + 90 * 60_000L, tarde.comprobadaEn)

        val sinDato = registrarSeguimiento(seg, 100_000.0, null, ahora + 10 * 60_000L)
        assertEquals("SIN_DATO", sinDato.estado)
        assertNull(sinDato.precio)
        assertNull(sinDato.variacionDesdeAlerta)
    }

    @Test
    fun agrupacionNotificaciones() {
        val a = claveGrupoNotificacion("btc", ahora)
        val b = claveGrupoNotificacion("btc", ahora + 60_000L)
        val c = claveGrupoNotificacion("eth", ahora)
        assertEquals(a, b)
        assertFalse(a == c)
    }
}
