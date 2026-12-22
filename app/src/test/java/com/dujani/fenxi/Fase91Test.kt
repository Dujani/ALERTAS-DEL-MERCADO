// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase91Test {
    @Test fun motivoEstableV020() {
        assertTrue(Mlc85.MOTIVO.contains("ESTABLE V0.20.0"))
        assertTrue(Mlc85.MOTIVO.contains("DESDE FUENTE"))
        assertTrue(Mlc85.MOTIVO.contains("ACTUALIZABLE"))
    }

    @Test fun workflowFijadoV020() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, ".github").exists()) raiz = raiz.parentFile
        val wf = File(raiz, ".github/workflows/mlc-motor.yml")
            .readText()
        assertTrue(wf.contains("--branch v0.20.0"))
        assertTrue(wf.contains("fase91-mlc-estable"))
        assertTrue(wf.contains("fase91-mlc-v020-build-v2"))
        assertTrue(wf.contains("mlc_llm package"))
    }

    @Test fun botonActivoMismaInfoTodosIguales() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val selector = File(raiz,
            "src/main/java/com/dujani/fenxi/mercados/SelectorMercado.kt")
            .readText()
        // Mismo boton en todos los apartados: icono, simbolo
        // (BTC y el que toque), nombre, precio y toca.
        assertTrue(selector.contains("IconoActivo43(def.simbolo, 52)"))
        assertTrue(selector.contains("\${def.simbolo}\$sufijo"))
        assertTrue(selector.contains("Text(def.nombre"))
        assertTrue(selector.contains("precio43(def, q)"))
        assertTrue(selector.contains("TOCA PARA ELEGIR MERCADO"))
        assertTrue(selector.contains("alTocar = { verLista = !verLista }"))
    }

    @Test fun senalDestacadaComoOportunidad() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val inicio = File(raiz,
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        assertTrue(inicio.contains(
            "mismo diseno, informacion y"))
        assertTrue(inicio.contains("SEÑAL DESTACADA IA"))
        assertTrue(inicio.contains("IA CALIBRADA"))
        assertTrue(inicio.contains("Riesgo \$riesgoSenal/100"))
        assertTrue(inicio.contains("↑ COMPRA / LARGO"))
        assertTrue(inicio.contains("Dato43(\"ENTRADA\""))
        assertTrue(inicio.contains("FUERZA \" + senal.fuerzaEtiqueta"))
    }

    @Test fun chipElitePrioritarioSeConserva() {
        assertTrue(Mlc87.clasificar("Qualcomm", "SM8750", "sun")
            == Mlc87.Variante.ELITE)
    }
}
