// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase87Test {
    @Test fun chipElitePrioritario() {
        assertEquals(Mlc87.Variante.ELITE,
            Mlc87.clasificar("Qualcomm", "SM8750", "sun"))
        assertEquals(Mlc87.Variante.ELITE,
            Mlc87.clasificar("", "Snapdragon 8 Elite", ""))
        assertEquals(Mlc87.Variante.SNAPDRAGON8,
            Mlc87.clasificar("Qualcomm", "SM8650", "pineapple"))
        assertEquals(Mlc87.Variante.OTRO,
            Mlc87.clasificar("Google", "Tensor G4", "zuma"))
        val chip = Mlc87.Chip("Qualcomm", "SM8750", "sun",
            Mlc87.Variante.ELITE)
        assertTrue(Mlc87.libreriaPrioritaria(chip, "llama")
            .first().contains("elite"))
    }

    @Test fun motorActualizableEligeChipPrimero() {
        val sha = "a".repeat(64)
        val json = """{"motores":[
            {"version":"1","chip":"adreno-generica",
             "url":"https://example.com/a.so","sha256":"$sha"},
            {"version":"2","chip":"snapdragon-8-elite",
             "url":"https://example.com/b.so","sha256":"$sha"}]}"""
        val motores = Mlc87.parseManifiesto(json)
        assertEquals(2, motores.size)
        val elite = Mlc87.Chip("Qualcomm", "SM8750", "sun",
            Mlc87.Variante.ELITE)
        assertEquals("2", Mlc87.elegirMotor(motores, elite)?.version)
        val gen8 = Mlc87.Chip("Qualcomm", "SM8650", "pineapple",
            Mlc87.Variante.SNAPDRAGON8)
        assertEquals("1", Mlc87.elegirMotor(motores, gen8)?.version)
    }

    @Test fun version87() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!.groupValues[1].toInt() >= 89)
        assertTrue(gradle.contains("versionName"))
    }
}
