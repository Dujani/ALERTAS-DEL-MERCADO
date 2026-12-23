// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase97Test {
    @Test fun workflowMlcConPytestYVersion97() {
        val wf = File("../.github/workflows/mlc-motor.yml").readText()
        assertTrue(wf.contains("pytest"))
        assertTrue(wf.contains("fase101-modelos-recientes"))
        assertTrue(wf.contains("tvm-ffi"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("versionCode = 105"))
        assertTrue(gradle.contains("1.1.88-fase103"))
    }
}
