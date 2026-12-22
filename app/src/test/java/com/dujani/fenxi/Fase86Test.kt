// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase86Test {
    @Test fun nombreGraffitiEnCabeceraYVersion() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val cabecera = File(raiz, "src/main/java/com/dujani/fenxi/diseno/PrimitivasCobreUi.kt").readText()
        assertTrue(cabecera.contains("R.drawable.nombre_graffiti86"))
        assertTrue(File(raiz, "src/main/res/drawable-nodpi/nombre_graffiti86.png").length() > 100_000)
        val gradle = File(raiz, "build.gradle.kts").readText()
        assertTrue(Regex("versionCode = (\\d+)").find(gradle)!!.groupValues[1].toInt() >= 88)
        assertTrue(gradle.contains("versionName"))
    }
}
