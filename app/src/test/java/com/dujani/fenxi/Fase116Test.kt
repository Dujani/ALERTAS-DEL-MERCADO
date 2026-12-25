// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Fuentes54
import com.dujani.fenxi.ajustes.Tamanos110
import com.dujani.fenxi.ia.RepositoriosIaExtra
import com.dujani.fenxi.noticias.entidadesEnTexto
import com.dujani.fenxi.nucleo.Patrones116
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 116: capturas de Dujani en FUENTES. Las barras de
 * tamano principal y de descripcion no cambiaban nada
 * (la fase 114 las dejo sin efecto en el texto central)
 * y DESCARGAR FUENTES no estaba alfabetico.
 */
class Fase116Test {
    @Test fun barrasCambianCadaEtiqueta() {
        // Con 50/50: titulo 16, descripcion y numeros 13.
        assertEquals(16f, Tamanos110.aplicado(
            17f, "TITULO", null, 50, 50), 0.001f)
        assertEquals(13f, Tamanos110.aplicado(
            12f, "Descripcion", null, 50, 50), 0.001f)
        assertEquals(13f, Tamanos110.aplicado(
            24f, "+4.23 %", null, 50, 50), 0.001f)
        // Captura: principal 40 y descripcion 18 bajan
        // cada etiqueta con su propia barra.
        val titulo40 = Tamanos110.aplicado(
            17f, "TITULO", null, 40, 18)
        val descripcion18 = Tamanos110.aplicado(
            12f, "Descripcion", null, 40, 18)
        assertTrue(titulo40 < 16f)
        assertTrue(descripcion18 < 13f)
        // Mover solo principal no mueve descripcion ni
        // numeros; mover solo descripcion no mueve titulo.
        assertEquals(descripcion18, Tamanos110.aplicado(
            12f, "Descripcion", null, 100, 18), 0.001f)
        assertEquals(Tamanos110.aplicado(
            24f, "47,060", null, 40, 18),
            Tamanos110.aplicado(
                24f, "47,060", null, 100, 18), 0.001f)
        assertEquals(titulo40, Tamanos110.aplicado(
            17f, "TITULO", null, 40, 100), 0.001f)
        // Extremos de barra: 0 = 0.6 y 100 = 1.4.
        assertEquals(16f * 0.6f, Tamanos110.aplicado(
            17f, "TITULO", null, 0, 50), 0.001f)
        assertEquals(13f * 1.4f, Tamanos110.aplicado(
            12f, "Descripcion", null, 50, 100), 0.001f)
    }

    @Test fun textoCentralUsaLasBarrasDelTema() {
        val f = File("src/main/java/com/dujani/fenxi/" +
            "ajustes/MayusculasTexto.kt").readText()
        assertTrue(f.contains("tema.tamanoPrincipal"))
        assertTrue(f.contains("tema.tamanoDescripcion"))
        assertFalse(f.contains("temaSinEscala"))
    }

    @Test fun descargarFuentesAlfabetico() {
        val json = (1..1200).joinToString(",") {
            "{\"family\":\"Fuente $it\"}" }
        val lista = RepositoriosIaExtra.catalogo500_71(json)
        assertEquals(1000, lista.size)
        assertEquals(1000, lista.distinct().size)
        assertEquals(lista.sortedBy { it.lowercase() }, lista)
        assertEquals(listOf("Archivo", "Heebo", "Orbitron"),
            Fuentes54.ordenAlfabetico116(
                listOf("Orbitron", "Archivo", "Heebo",
                    "archivo", "")))
    }

    @Test fun patronesUnaVezEntidadesMemoriaEstable() {
        // Misma frontera que el regex anterior, sin compilar.
        assertTrue(Patrones116.contienePalabra(
            "bitcoin y xrp suben", "xrp"))
        assertFalse(Patrones116.contienePalabra(
            "xrplabs anuncia", "xrp"))
        assertFalse(Patrones116.contienePalabra(
            "el futbolero", "futbol"))
        assertEquals(8, Patrones116.posicionPalabra(
            "bitcoin xrp", "xrp"))
        assertEquals(-1, Patrones116.posicionPalabra(
            "sin activo", "xrp"))
        // Buscar entidades sigue encontrando las mismas.
        assertTrue("Kraken" in entidadesEnTexto(
            "Kraken anuncia salida a bolsa"))
        assertTrue("Anthropic" in entidadesEnTexto(
            "Anthropic publica investigacion"))
        // Patrones fijos: misma instancia reutilizada.
        assertSame(Patrones116.campo("title"),
            Patrones116.campo("title"))
        assertSame(Patrones116.enlaceOficial("/news/"),
            Patrones116.enlaceOficial("/news/"))
        // El camino caliente ya no compila por alias.
        val verificacion = File(
            "src/main/java/com/dujani/fenxi/noticias/" +
                "VerificacionNoticias.kt").readText()
        assertFalse(verificacion.contains("Regex("))
    }

    @Test fun invitameTamanosYTemaIndustrial() {
        val carinosa = File(
            "src/main/java/com/dujani/fenxi/ajustes/" +
                "Carinosa104.kt").readText()
        // Mismo diseno industrial del tema: contorno con
        // grosor y brocha del tema, textura y marco.
        assertTrue(carinosa.contains("bordeTema116"))
        assertTrue(carinosa.contains("brochaTema116"))
        assertTrue(carinosa.contains("TexturaMetal44"))
        assertTrue(carinosa.contains("MarcoMetal44"))
        // Sin texto directo que escape del central: los
        // tamanos principal/descripcion le aplican igual.
        assertFalse(carinosa.contains("material3.Text"))
        val main = File(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt").readText()
        assertTrue(main.contains("tema48.tamanoDescripcion"))
    }

    @Test fun modelosVisiblePorPartesEImagenLimitada() {
        val admin = File(
            "src/main/java/com/dujani/fenxi/ia/" +
                "AdministradoresIa.kt").readText()
        assertTrue(admin.contains("visiblesModelos116"))
        assertTrue(admin.contains("VER MÁS MODELOS"))
        assertFalse(admin.contains(
            "modelos.chunked(3).forEach"))
        val notif = File(
            "src/main/java/com/dujani/fenxi/alertas/" +
                "Notificaciones111.kt").readText()
        assertTrue(notif.contains("inSampleSize = 2"))
        assertTrue(notif.contains("zorroCache116"))
    }

    @Test fun version116() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 135"))
        assertTrue(gradle.contains("1.3.8-fase134"))
    }
}
