// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.ClasificacionNoticia
import com.dujani.fenxi.noticias.EstadoVerificacion
import com.dujani.fenxi.noticias.Expediente
import com.dujani.fenxi.noticias.NoticiasImpacto92
import com.dujani.fenxi.noticias.NoticiasUniversalesCore
import com.dujani.fenxi.noticias.TipoActor
import com.dujani.fenxi.noticias.TipoAcontecimiento
import com.dujani.fenxi.noticias.activosEnTexto
import com.dujani.fenxi.nucleo.NewsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase94Test {
    private fun zcashAnthropic(): Expediente {
        val ahora = System.currentTimeMillis()
        val titulo = "Zcash surges 25%, bitcoin edges higher " +
            "after Anthropic publishes post-quantum research notes"
        return Expediente(
            "zec-anthropic", titulo,
            listOf(NewsItem(titulo, "https://x/zec",
                "The Block", "en", "cripto", ahora, "")),
            EstadoVerificacion.NO_VERIFICADA, "una fuente",
            listOf("btc", "zec"), listOf("Anthropic"),
            "Positivo", emptyList(), false, emptyList(),
            ahora, ahora, emptyList(),
            ClasificacionNoticia(TipoActor.EMPRESA,
                TipoAcontecimiento.OTRO, "Anthropic",
                listOf("Cripto")))
    }

    @Test fun principalEsZecNoBtc() {
        // Fase 94: ZEC/Zcash en alias y principal por primera
        // mencion en el titular, no disfrazada de BTC.
        assertTrue("zec" in activosEnTexto(
            "Zcash surges after Anthropic publishes notes"))
        val principal = NoticiasUniversalesCore
            .afectados(zcashAnthropic()).first()
        assertEquals("ZEC", principal.simbolo)
        assertEquals("zec", principal.def?.id)
    }

    @Test fun impactoPropioSinEsperarExplosionPrecio() {
        val zec = zcashAnthropic()
        val ahora = System.currentTimeMillis()
        val generica = Expediente(
            "local", "Nota local sin mercado claro",
            (1..3).map { NewsItem("Nota local", "https://x/$it",
                "Fuente$it", "es", "local", ahora, "") },
            EstadoVerificacion.CONFIRMADA, "tres fuentes",
            emptyList(), emptyList(), "Neutral", emptyList(),
            false, emptyList(), ahora, ahora, emptyList())
        // Sin movimiento de precio todavia, la de impacto
        // propio ya va primero; el precio solo confirma.
        val orden = NoticiasImpacto92.ordenadas(
            listOf(generica, zec))
        assertEquals("zec-anthropic", orden.first().id)
        assertEquals(NoticiasImpacto92.impacto10(zec),
            NoticiasImpacto92.impacto10(zec, 0.0), 0.001)
        assertTrue(NoticiasImpacto92.impacto10(zec, 25.0) >
            NoticiasImpacto92.impacto10(zec))
        assertTrue(NoticiasImpacto92.impacto10(zec) >= 6.0)
    }

    @Test fun versionYTemasEnCodigo() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 114") || gradle.contains("versionCode = 97"))
        assertTrue(gradle.contains("1.1.97-fase112") || gradle.contains("1.1.80-fase95"))
        val impacto = leer(
            "src/main/java/com/dujani/fenxi/noticias/" +
                "NoticiasImpacto92.kt")
        assertTrue(impacto.contains("TEMAS_MUEVEN_MERCADO"))
        assertTrue(impacto.contains("anthropic"))
        assertTrue(impacto.contains("variacionConfirmacion"))
        val verificacion = leer(
            "src/main/java/com/dujani/fenxi/noticias/" +
                "VerificacionNoticias.kt")
        assertTrue(verificacion.contains(
            "\"zec\" to listOf(\"zcash\", \"zec\")"))
    }
}
