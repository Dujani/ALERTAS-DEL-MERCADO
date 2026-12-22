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
        assertTrue(wf.contains("fase91-mlc-v020-build-v1"))
        assertTrue(wf.contains("mlc_llm package"))
    }

    @Test fun chipElitePrioritarioSeConserva() {
        assertTrue(Mlc87.clasificar("Qualcomm", "SM8750", "sun")
            == Mlc87.Variante.ELITE)
    }
}
