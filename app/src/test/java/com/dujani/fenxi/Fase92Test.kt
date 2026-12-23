// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.EstadoVerificacion
import com.dujani.fenxi.noticias.Expediente
import com.dujani.fenxi.noticias.NoticiasImpacto92
import com.dujani.fenxi.nucleo.NewsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase92Test {
    private fun expediente(id: String, titulo: String,
                           fuentes: Int, hora: Long) = Expediente(
        id, titulo,
        (1..fuentes).map { NewsItem(titulo, "https://x/$it",
            "Fuente$it", "es", "cripto", hora, "") },
        EstadoVerificacion.NO_VERIFICADA, "una fuente",
        emptyList(), emptyList(), "Neutral", emptyList(),
        false, emptyList(), hora, hora, emptyList())

    @Test fun noticiasOrdenadasPorImpactoSobre10() {
        val fuerte = expediente("a",
            "Zcash ZEC se dispara tras adopcion", 3, 1000)
        val debil = expediente("b",
            "Nota local sin mercado claro", 1, 2000)
        val orden = NoticiasImpacto92.ordenadas(
            listOf(debil, fuerte))
        assertEquals("a", orden.first().id)
        assertTrue(NoticiasImpacto92.impacto10(fuerte) in 0.0..10.0)
        assertTrue(NoticiasImpacto92.textoImpacto(fuerte)
            .endsWith("/ 10"))
    }

    @Test fun correlacionNivelesYSinDato() {
        assertEquals("ALTA",
            NoticiasImpacto92.correlacion(6.0, null)?.first)
        assertEquals("MEDIA-ALTA",
            NoticiasImpacto92.correlacion(null, 3.0)?.first)
        assertEquals("MUY BAJA",
            NoticiasImpacto92.correlacion(0.1, null)?.first)
        assertNull(NoticiasImpacto92.correlacion(null, null))
    }

    @Test fun disenoImpactoYOptimizacionEnCodigo() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val tarjeta = leer(
            "src/main/java/com/dujani/fenxi/noticias/NoticiasImpacto92.kt")
        assertTrue(tarjeta.contains("IMPACTO ALTO"))
        assertTrue(tarjeta.contains("CORRELACIÓN NOTICIA-PRECIO"))
        assertTrue(tarjeta.contains("BarraSemaforo92"))
        assertTrue(tarjeta.contains("PUBLICÓ:"))
        assertTrue(tarjeta.contains("DECLARA: "))
        assertTrue(tarjeta.contains("Modifier.width(116.dp)"))
        val principales = leer(
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(principales.contains("ORDENADO POR IMPACTO"))
        assertTrue(principales.contains("TarjetaNoticiaImpacto92"))
        assertTrue(principales.contains("calculoSegundoPlano92"))
        val cache = leer(
            "src/main/java/com/dujani/fenxi/analisis/CacheCalculo92.kt")
        assertTrue(cache.contains("Dispatchers.Default"))
        assertTrue(cache.contains("ConcurrentHashMap"))
        val universales = leer(
            "src/main/java/com/dujani/fenxi/noticias/NoticiasUniversalesCore.kt")
        assertTrue(universales.contains("cacheAfectados"))
    }
}
