// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Mlc85
import com.dujani.fenxi.ia.Mlc87
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase91Test {
    @Test fun motivoEstableV020() {
        assertTrue(Mlc85.MOTIVO.contains("PRÓXIMAMENTE"))
        assertTrue(Mlc85.OPERATIVO99.contains("DESCARGABLE"))
        assertTrue(Mlc85.OPERATIVO99.contains("SNAPDRAGON 8"))
    }

    @Test fun workflowFijadoV020() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, ".github").exists()) raiz = raiz.parentFile
        val wf = File(raiz, ".github/workflows/mlc-motor.yml")
            .readText()
        assertTrue(wf.contains("--branch v0.20.0"))
        assertTrue(wf.contains("fase101-modelos-recientes"))
        assertTrue(wf.contains("fase92-mlc-v020-build-v3"))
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

    @Test fun zecBuscadorUniversal50AlgoritmosNoticias() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val modelos = leer(
            "src/main/java/com/dujani/fenxi/nucleo/ModelosBase.kt")
        assertTrue(modelos.contains("\"ZEC\", \"Zcash\""))
        assertTrue(modelos.contains("\"ZECUSD\""))
        val mercados = leer(
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(mercados.contains("Buscador universal"))
        assertTrue(mercados.contains("vm.buscarCripto"))
        assertTrue(mercados.contains("vm.buscarTradicional"))
        val alg = leer(
            "src/main/java/com/dujani/fenxi/analisis/Algoritmos31.kt")
        assertTrue(alg.contains("IA UNIVERSAL"))
        assertTrue(alg.contains("Noticias impacto"))
        assertTrue(alg.contains("Noticias verificadas impacto"))
        assertTrue(alg.contains("impactoNoticias"))
        val serie = (1..160).map { 100.0 + it * 0.2 +
            kotlin.math.sin(it / 5.0) * 2 }
        val resultados = com.dujani.fenxi.analisis.Algoritmos31
            .calcular(serie, emptyList(), 60, emptyList(),
                40.0, 60.0)
        assertTrue(resultados.size == 50)
        assertTrue(resultados[48].puntuacion == 40.0)
        assertTrue(resultados[49].puntuacion == 60.0)
    }

    @Test fun todoMercadoSenalesIaUniversal() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val oportunidades = leer(
            "src/main/java/com/dujani/fenxi/pantallas/PantallasSecundarias.kt")
        assertTrue(oportunidades.contains(
            "universo real de los diez mercados"))
        assertTrue(oportunidades.contains("SelectorMercadoCore.universo71()"))
        val alg = leer(
            "src/main/java/com/dujani/fenxi/analisis/Algoritmos31.kt")
        assertTrue(alg.contains("IA UNIVERSAL"))
        assertTrue(alg.contains("noticiasActivo"))
    }

    @Test fun noticiasBarraSemaforoYAntiCongelamiento() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val noticias = leer(
            "src/main/java/com/dujani/fenxi/noticias/EtiquetadoNoticiasUi.kt")
        assertTrue(noticias.contains("BarraImpactoNoticia91"))
        assertTrue(noticias.contains("IMPACTO ALTO"))
        assertTrue(noticias.contains("Barra43(impacto / 100f, color)"))
        val principales = leer(
            "src/main/java/com/dujani/fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(principales.contains("calculoSegundoPlano92(claveSenal92"))
        val alg = leer(
            "src/main/java/com/dujani/fenxi/analisis/Algoritmos31.kt")
        assertTrue(alg.contains("calculoSegundoPlano92(claveAlg92"))
    }

    @Test fun aprendizajesAvanzadosInternos() {
        val serie = (1..180).map { 100.0 + it * 0.3 +
            kotlin.math.sin(it / 4.0) * 2 }
        val a = com.dujani.fenxi.analisis.AprendizajeAvanzado91
        assertTrue(a.transformerProfundo(serie) != null)
        assertTrue(a.refuerzoProfundo(serie) != null)
        assertTrue(a.autosupervisado(serie) != null)
        assertTrue(a.federadoLocal(listOf(10.0, 20.0, 30.0)) != null)
        assertTrue(a.transformerProfundo(listOf(1.0, 2.0)) == null)
    }

    @Test fun chipElitePrioritarioSeConserva() {
        assertTrue(Mlc87.clasificar("Qualcomm", "SM8750", "sun")
            == Mlc87.Variante.ELITE)
    }
}
