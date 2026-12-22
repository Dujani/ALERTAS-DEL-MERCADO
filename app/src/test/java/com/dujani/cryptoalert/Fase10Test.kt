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

// Fase 10: actualización solo con release real del repositorio oficial,
// comparación de versiones, progreso 0–100, salud medida y manual.
class Fase10Test {

    @Test
    fun comparaVersionesPorNumeros() {
        assertTrue(compararVersiones("v1.0.1", "1.0.0-fase10") > 0)
        assertTrue(compararVersiones("v0.9.0", "1.0.0-fase10") < 0)
        assertEquals(0, compararVersiones("v1.0.0", "1.0.0-fase10"))
    }

    @Test
    fun soloAceptaApkHttpsDelRepositorioOficial() {
        assertTrue(urlApkValida(
            "https://github.com/Dujani/CryptoAlertAI/releases/download/v1.0.1/app.apk"))
        assertFalse(urlApkValida(
            "http://github.com/Dujani/CryptoAlertAI/releases/download/v1.0.1/app.apk"))
        assertFalse(urlApkValida(
            "https://github.com/Otro/CryptoAlertAI/releases/download/v1.0.1/app.apk"))
        assertFalse(urlApkValida("https://ejemplo.com/app.apk"))
    }

    @Test
    fun parseaReleaseConApkYDigest() {
        val json = """
            {"tag_name":"v1.0.1","name":"Fase 10.1","body":"Novedades",
             "html_url":"https://github.com/Dujani/CryptoAlertAI/releases/tag/v1.0.1",
             "assets":[{"name":"CryptoAlertAI.apk","size":1234,
               "digest":"sha256:${"a".repeat(64)}",
               "browser_download_url":"https://github.com/Dujani/CryptoAlertAI/releases/download/v1.0.1/CryptoAlertAI.apk"}]}
        """.trimIndent()
        val r = parsearRelease(json)!!
        assertEquals("v1.0.1", r.etiqueta)
        assertEquals(1234L, r.tamanoBytes)
        assertEquals("a".repeat(64), r.digestSha256)
        assertTrue(decidirActualizacion("1.0.0-fase10", r) is ResultadoActualizacion.Nueva)
        assertTrue(decidirActualizacion("1.0.1", r) is ResultadoActualizacion.AlDia)
    }

    @Test
    fun sinReleaseNoSeInventaActualizacion() {
        assertNull(parsearRelease("""{"tag_name":"v9","assets":[]}"""))
        assertTrue(decidirActualizacion("1.0.0-fase10", null)
            is ResultadoActualizacion.SinRelease)
    }

    @Test
    fun progresoAcotado0a100() {
        assertEquals(0, progresoDescarga(0, 0))
        assertEquals(47, progresoDescarga(47, 100))
        assertEquals(100, progresoDescarga(200, 100))
    }

    @Test
    fun saludDesdeChequeosMedidos() {
        val chequeos = listOf(
            ChequeoSistema("a", "", true, "OK"),
            ChequeoSistema("b", "", true, "OK"),
            ChequeoSistema("c", "", false, "Sin permiso"),
            ChequeoSistema("d", "", true, "OK")
        )
        assertEquals(75, puntuacionSalud(chequeos))
        assertEquals(0, puntuacionSalud(emptyList()))
    }

    @Test
    fun manualCompletoYBuscable() {
        assertTrue(MANUAL_FASE10.size >= 10)
        assertTrue(buscarManual("radar", "Todos").isNotEmpty())
        assertTrue(buscarManual("", "FAQ").all { it.nivel == "FAQ" })
        assertTrue(buscarManual("zzz-sin-resultado", "Todos").isEmpty())
    }
}
