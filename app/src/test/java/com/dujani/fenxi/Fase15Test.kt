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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase15Test {
    private fun atom(vararg tags: String) = buildString {
        append("<feed>")
        tags.forEach { append("""<entry><title>Crypto $it</title><link href="https://github.com/Dujani/FENXI/releases/tag/$it"/><content type="html">&lt;p&gt;Notas $it&lt;/p&gt;</content></entry>""") }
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
        val entrada = EntradaAtom("v1.4.0-fase17", "Crypto 1.4", "Notas", "https://github.com/Dujani/FENXI/releases/tag/v1.4.0-fase17")
        val sha = "a".repeat(64)
        val r = parsearUpdateJson(
            """{"tag":"v1.4.0-fase17","notes":"Novedades","assets":[{"name":"CryptoAlertAI.apk","url":"https://github.com/Dujani/FENXI/releases/download/v1.4.0-fase17/CryptoAlertAI.apk","size":123,"sha256":"$sha"}]}""",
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
