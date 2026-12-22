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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase15Test {
    private fun atom(vararg tags: String) = buildString {
        append("<feed>")
        tags.forEach { append("""<entry><title>Crypto $it</title><link href="https://github.com/Dujani/CryptoAlertAI/releases/tag/$it"/><content type="html">&lt;p&gt;Notas $it&lt;/p&gt;</content></entry>""") }
        append("</feed>")
    }

    @Test fun atomEligeLaMasRecienteAunqueSeSaltenNumeros() {
        val entradas = parsearAtomReleases(atom("v1.1.0-fase14", "v1.4.0-fase17", "v1.2.0-fase15"))
        assertEquals(3, entradas.size)
        assertEquals("v1.4.0-fase17", releaseMasReciente(entradas)?.etiqueta)
        assertTrue(compararVersiones("v1.4.0-fase17", "1.1.1-fase15") > 0)
    }

    @Test fun atomSinReleasesNoInventaNada() {
        assertNull(releaseMasReciente(parsearAtomReleases("<feed></feed>")))
    }

    @Test fun updateJsonConAssets() {
        val entrada = EntradaAtom("v1.4.0-fase17", "Crypto 1.4", "Notas", "https://github.com/Dujani/CryptoAlertAI/releases/tag/v1.4.0-fase17")
        val sha = "a".repeat(64)
        val r = parsearUpdateJson(
            """{"tag":"v1.4.0-fase17","notes":"Novedades","assets":[{"name":"CryptoAlertAI.apk","url":"https://github.com/Dujani/CryptoAlertAI/releases/download/v1.4.0-fase17/CryptoAlertAI.apk","size":123,"sha256":"$sha"}]}""",
            entrada
        )
        assertEquals("v1.4.0-fase17", r?.etiqueta)
        assertEquals(123L, r?.tamanoBytes)
        assertEquals(sha, r?.digestSha256)
    }

    @Test fun updateJsonRechazaApkAjeno() {
        assertNull(parsearUpdateJson(
            """{"tag":"v9.9.9","assets":[{"name":"x.apk","url":"https://example.com/x.apk","size":1}]}"""
        ))
    }
}
