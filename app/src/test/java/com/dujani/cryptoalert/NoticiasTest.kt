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

class NoticiasTest {
    private fun recurso(nombre: String): String =
        javaClass.classLoader!!.getResourceAsStream(nombre)!!.bufferedReader().readText()

    private val ahora = 1_800_000_000_000L // instante fijo de prueba

    private fun item(
        titulo: String,
        fuente: String,
        resumen: String = "",
        publicadoHaceHoras: Long = 1,
        primaria: Boolean = false,
        primeraVistaHaceHoras: Long = 0
    ) = NewsItem(
        titulo = titulo,
        enlace = "https://example.com/${fuente.hashCode()}/${titulo.hashCode()}",
        fuente = fuente,
        idioma = "EN",
        categoria = "Cripto",
        publicadoEn = ahora - publicadoHaceHoras * 3_600_000L,
        resumen = resumen,
        primaria = primaria,
        primeraVistaEn = ahora - primeraVistaHaceHoras * 3_600_000L
    )

    @Test
    fun rssRealesNuevasFuentes() {
        val decrypt = parseRss(recurso("decrypt.xml"), "Decrypt", "EN", "Cripto")
        assertTrue(decrypt.size >= 10)
        assertTrue(decrypt.all { it.enlace.startsWith("http") && it.titulo.isNotEmpty() })
        assertTrue(decrypt.any { it.publicadoEn > 0 })

        val theBlock = parseRss(recurso("theblock.xml"), "The Block", "EN", "Cripto")
        assertTrue(theBlock.size >= 10)
        assertTrue(theBlock.any { it.titulo.contains("Kraken") })

        val fed = parseRss(
            recurso("fed.xml"), "Reserva Federal", "EN", "Macro", primaria = true
        )
        assertTrue(fed.isNotEmpty())
        assertTrue(fed.all { it.primaria && it.enlace.startsWith("https://www.federalreserve.gov") })
        assertTrue(fed.any { it.publicadoEn > 0 })

        val sec = parseRss(recurso("sec.xml"), "SEC", "EN", "Regulación", primaria = true)
        assertTrue(sec.isNotEmpty())
        assertTrue(sec.all { it.primaria })
    }

    @Test
    fun mismaHistoriaRealSeAgrupaEntreDecryptYTheBlock() {
        // Titulares reales del 2026-12-17 guardados en los fixtures.
        val decrypt = parseRss(recurso("decrypt.xml"), "Decrypt", "EN", "Cripto")
        val theBlock = parseRss(recurso("theblock.xml"), "The Block", "EN", "Cripto")
        val krakenDecrypt = decrypt.first { it.titulo.contains("Kraken") }
        val krakenBlock = theBlock.first { it.titulo.contains("Kraken") }
        assertTrue(
            "Deben agruparse: «${krakenDecrypt.titulo}» / «${krakenBlock.titulo}»",
            mismoAcontecimiento(
                krakenDecrypt.copy(primeraVistaEn = ahora),
                krakenBlock.copy(primeraVistaEn = ahora)
            )
        )
        val expedientes = agruparExpedientes(
            (decrypt + theBlock).map { it.copy(primeraVistaEn = ahora) }, ahora
        )
        val conKraken = expedientes.filter { e ->
            e.items.any { it.titulo.contains("Kraken") }
        }
        assertTrue(conKraken.any { it.fuentes.size >= 2 })
    }

    @Test
    fun noticiasDistintasNoSeFusionan() {
        val a = item("Bitcoin rebounds above the resistance as liquidations rise", "The Block")
        val b = item("Bitcoin fear index stays low while traders wait for the Fed", "Decrypt")
        assertFalse(mismoAcontecimiento(a, b))
        val c = item("Ethereum upgrade scheduled for next month, developers confirm", "CoinDesk")
        val d = item("Ethereum staking yields fall to record low this week", "Cointelegraph")
        assertFalse(mismoAcontecimiento(c, d))
        // Fuera de la ventana de 72 horas tampoco se agrupa.
        val vieja = a.copy(
            enlace = "https://example.com/vieja",
            publicadoEn = ahora - 100 * 3_600_000L
        )
        assertFalse(mismoAcontecimiento(a, vieja))
    }

    @Test
    fun estadosDeVerificacion() {
        // Una sola fuente: no verificada.
        val sola = listOf(item("XRP lawsuit hearing scheduled for March", "Decrypt"))
        assertEquals(
            EstadoVerificacion.NO_VERIFICADA, evaluarEstado(sola, ahora).first
        )
        // Última hora de una fuente: en desarrollo.
        val urgente = listOf(
            item("Breaking: exchange halts withdrawals after security incident", "The Block")
        )
        assertEquals(
            EstadoVerificacion.EN_DESARROLLO, evaluarEstado(urgente, ahora).first
        )
        // Dos fuentes que coinciden en lo esencial: confirmada.
        val dos = listOf(
            item("Kraken parent Payward launches xPO to tokenize shares in private companies", "The Block"),
            item("Kraken's parent unveils new way to buy into private companies before IPO", "Decrypt")
        )
        assertEquals(EstadoVerificacion.CONFIRMADA, evaluarEstado(dos, ahora).first)
        // Fuente primaria oficial: confirmada aunque sea una.
        val oficial = listOf(
            item(
                "Federal Reserve issues FOMC statement", "Reserva Federal",
                primaria = true
            )
        )
        assertEquals(
            EstadoVerificacion.CONFIRMADA, evaluarEstado(oficial, ahora).first
        )
        // Desmentida solo con negación explícita y contraste.
        val desmentida = listOf(
            item("Rumour: major exchange to freeze all withdrawals tomorrow", "Decrypt"),
            item("Exchange denies withdrawal freeze rumour, calls it a false claim", "The Block")
        )
        assertEquals(
            EstadoVerificacion.DESMENTIDA, evaluarEstado(desmentida, ahora).first
        )
        // Sin negación explícita nunca es desmentida.
        assertTrue(evaluarEstado(dos, ahora).first != EstadoVerificacion.DESMENTIDA)
    }

    @Test
    fun contradiccionDeCifrasMarcaParcial() {
        val items = listOf(
            item(
                "Bitcoin fell 32% this quarter as tokenized assets grew",
                "The Block", resumen = "Bitcoin dropped 32% in the quarter."
            ),
            item(
                "Bitcoin fell 12% this quarter while tokenized assets grew",
                "Decrypt", resumen = "Bitcoin dropped 12% in the quarter."
            )
        )
        val contradicciones = contradiccionesEntre(items)
        assertTrue(contradicciones.isNotEmpty())
        assertTrue(contradicciones.first().contains("32"))
        assertTrue(contradicciones.first().contains("12"))
        assertEquals(
            EstadoVerificacion.PARCIAL, evaluarEstado(items, ahora).first
        )
        // Cifras parecidas no son contradicción.
        val parecidas = listOf(
            item("Bitcoin fell 32% this quarter", "The Block"),
            item("Bitcoin fell 31% this quarter", "Decrypt")
        )
        assertTrue(contradiccionesEntre(parecidas).isEmpty())
    }

    @Test
    fun republicadaDetectadaPorPrimeraVista() {
        val republicada = item(
            "Bitcoin reaches new all time high", "Decrypt",
            publicadoHaceHoras = 200, primeraVistaHaceHoras = 0
        )
        assertTrue(esRepublicada(republicada))
        val fresca = item(
            "Bitcoin reaches new all time high", "Decrypt",
            publicadoHaceHoras = 2, primeraVistaHaceHoras = 0
        )
        assertFalse(esRepublicada(fresca))
        val expediente = agruparExpedientes(listOf(republicada), ahora).first()
        assertTrue(expediente.republicada)
    }

    @Test
    fun entidadesActivosYTonoLocales() {
        val texto = "Kraken y Coinbase ven subir Bitcoin mientras la Reserva " +
            "Federal mantiene tasas y el oro marca récord; el peso mexicano avanza"
        val activos = activosEnTexto(texto)
        assertTrue("btc" in activos)
        assertTrue("oro" in activos)
        assertTrue("mxn" in activos)
        val entidades = entidadesEnTexto(texto)
        assertTrue("Kraken" in entidades)
        assertTrue("Coinbase" in entidades)
        assertTrue("Reserva Federal" in entidades)
        assertEquals("Positivo", tonoOrientativo("Bitcoin sube y marca récord alcista"))
        assertEquals("Negativo", tonoOrientativo("Bitcoin cae por miedo y hackeo"))
        assertEquals("Neutro", tonoOrientativo("La reunión será el martes en la sede"))
    }

    @Test
    fun transicionesDeEstadoEnLaLineaDeTiempo() {
        val primera = item(
            "Kraken parent Payward launches xPO to tokenize shares in private companies",
            "The Block", publicadoHaceHoras = 5, primeraVistaHaceHoras = 5
        )
        val segunda = item(
            "Kraken's parent unveils new way to buy into private companies before IPO",
            "Decrypt", publicadoHaceHoras = 1, primeraVistaHaceHoras = 1
        )
        val expediente = agruparExpedientes(listOf(primera, segunda), ahora).first()
        assertEquals(EstadoVerificacion.CONFIRMADA, expediente.estado)
        assertEquals(2, expediente.transiciones.size)
        assertEquals(
            EstadoVerificacion.NO_VERIFICADA, expediente.transiciones[0].second
        )
        assertEquals(
            EstadoVerificacion.CONFIRMADA, expediente.transiciones[1].second
        )
    }

    @Test
    fun reglaNoticiasPorActivoYEstadoMinimo() {
        val expediente = agruparExpedientes(
            listOf(
                item(
                    "Kraken parent Payward launches xPO to tokenize shares in private companies",
                    "The Block", resumen = "Bitcoin traders watch the launch."
                ),
                item(
                    "Kraken's parent unveils new way to buy into private companies before IPO",
                    "Decrypt", resumen = "Bitcoin holders could buy private shares."
                )
            ),
            ahora
        ).first()
        assertEquals(EstadoVerificacion.CONFIRMADA, expediente.estado)
        assertTrue("btc" in expediente.activos)

        val reglaBtc = ReglaNoticia(
            texto = "btc", esActivo = true,
            estadoMinimo = EstadoVerificacion.CONFIRMADA.rango,
            enfriamientoMin = 240, creadaEn = ahora
        )
        assertEquals(
            1, expedientesQueDisparan(reglaBtc, listOf(expediente), ahora).size
        )
        // No repite el mismo expediente.
        val yaAvisada = reglaBtc.copy(
            ultimaDisparadaEn = ahora - 10 * 3_600_000L,
            ultimoExpedienteId = expediente.id
        )
        assertTrue(expedientesQueDisparan(yaAvisada, listOf(expediente), ahora).isEmpty())
        // En enfriamiento no dispara.
        val enEnfriamiento = reglaBtc.copy(ultimaDisparadaEn = ahora - 60_000L)
        assertTrue(
            expedientesQueDisparan(enEnfriamiento, listOf(expediente), ahora).isEmpty()
        )
        // Desactivada no dispara.
        assertTrue(
            expedientesQueDisparan(
                reglaBtc.copy(activa = false), listOf(expediente), ahora
            ).isEmpty()
        )
        // Por palabra clave.
        val reglaPalabra = ReglaNoticia(
            texto = "Payward", esActivo = false,
            estadoMinimo = EstadoVerificacion.PARCIAL.rango, creadaEn = ahora
        )
        assertEquals(
            1, expedientesQueDisparan(reglaPalabra, listOf(expediente), ahora).size
        )
    }

    @Test
    fun estadoMinimoFiltraRumores() {
        val rumor = agruparExpedientes(
            listOf(item("Bitcoin ETF approval expected tomorrow, sources say", "Decrypt")),
            ahora
        ).first()
        assertEquals(EstadoVerificacion.NO_VERIFICADA, rumor.estado)
        val reglaExigente = ReglaNoticia(
            texto = "btc", esActivo = true,
            estadoMinimo = EstadoVerificacion.CONFIRMADA.rango, creadaEn = ahora
        )
        assertTrue(expedientesQueDisparan(reglaExigente, listOf(rumor), ahora).isEmpty())
        val reglaPermisiva = reglaExigente.copy(
            estadoMinimo = EstadoVerificacion.NO_VERIFICADA.rango
        )
        assertEquals(
            1, expedientesQueDisparan(reglaPermisiva, listOf(rumor), ahora).size
        )
    }
}
