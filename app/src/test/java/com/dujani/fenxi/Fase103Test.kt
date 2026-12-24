// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase103Test {
    @Test fun segundoPlanoEnAlertasNoEnAjustes() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains("versionCode = 110"))
        assertTrue(gradle.contains("1.1.93-fase108"))
        val principales = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        // Panel completo dentro de Alertas (P006).
        assertTrue(principales.contains("PanelSegundoPlano98()"))
        val secundarias = leer("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        // Ya no se dibuja en Ajustes: solo el comentario.
        assertFalse(secundarias.lines().any {
            it.trim() == "PanelSegundoPlano98()" })
        // Sin perder funciones: interruptor, estado, ultima
        // revision, excepcion de bateria, limite honesto y
        // actualizar estado siguen en el panel.
        val panel = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/SegundoPlano98.kt")
        listOf("VIGILANCIA SIN DETENERSE",
            "VIGILANDO EN SEGUNDO PLANO",
            "ÚLTIMA REVISIÓN HACE",
            "EXCEPCIÓN DE BATERÍA",
            "LÍMITE HONESTO",
            "ACTUALIZAR ESTADO",
            "SegundoPlano98.arrancar(ctx)",
            "SegundoPlano98.detener(ctx)",
            "pedirExcepcionBateria").forEach {
            assertTrue(it, panel.contains(it)) }
        val alertas = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Alertas101.kt")
        assertTrue(alertas.contains("AQUÍ EN "))
        assertFalse(alertas.contains(
            "SEGUNDO PLANO REAL: EN AJUSTES"))
    }

    @Test fun seccionesOrdenAlfabetico() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val secciones = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/pantallas/SeccionesUi.kt").readText()
        val orden = listOf("ALERTAS", "AUTO TRADING",
            "BALLENAS", "MANUAL", "MERCADO", "OPORTUNIDAD",
            "SEÑALES").map { secciones.indexOf("\"$it\"") }
        assertTrue(orden.all { it >= 0 })
        assertEquals(orden.sorted(), orden)
    }

    @Test fun textoMlcQwen3NoIncluido() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val mlc = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/Mlc85.kt").readText()
        assertTrue(mlc.contains("NINGUN MODELO VA INCLUIDO"))
        assertTrue(mlc.contains("SE DESCARGA CON EL MODELO"))
        assertTrue(mlc.contains("FALTA LA LIBRERIA"))
        assertFalse(mlc.contains("SI ESTA INCLUIDO EN LA APK"))
    }

    @Test fun instaladoYBotonesCentradosModelos() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val mlc = leer("src/main/java/com/dujani/fenxi/ia/Mlc85.kt")
        assertTrue(mlc.contains("INSTALADO"))
        assertTrue(mlc.contains("Arrangement.Center"))
        assertTrue(mlc.contains("\"DESCARGAR\""))
        assertTrue(mlc.contains("\"PROBAR\""))
        assertTrue(mlc.contains("\"ELIMINAR\""))
        val hf = leer("src/main/java/com/dujani/fenxi/ia/" +
            "AdministradoresIa.kt")
        assertTrue(hf.contains("INSTALADO"))
        assertTrue(hf.contains("Arrangement.Center"))
    }

    @Test fun noticiasEnBarraInferior() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val tema = leer("src/main/java/com/dujani/fenxi/" +
            "ajustes/TemaAjustesCore.kt")
        assertTrue(tema.contains(
            "\"INICIO\", \"NOTICIAS\", \"MERCADO\""))
        assertTrue(tema.contains(
            "\"001\", \"010\", \"003\""))
        val main = leer("src/main/java/com/dujani/fenxi/" +
            "MainActivity.kt")
        assertTrue(main.contains(
            "Triple(\"NOTICIAS\", Icons.Filled.Newspaper, \"010\")"))
    }

    @Test fun iconosMercadoTamanoUnificado() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val primitivas = leer("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains(
            "TAMANO_ICONO_MERCADO103 = 48"))
        assertTrue(primitivas.contains(
            "IconoOficial50(simbolo, TAMANO_ICONO_MERCADO103)"))
        val noticias = leer("src/main/java/com/dujani/" +
            "fenxi/noticias/NoticiasImpacto92.kt")
        assertTrue(noticias.contains("TAMANO_ICONO_MERCADO103"))
        assertFalse(noticias.contains("if (destacada) 62"))
    }

    @Test fun mlcSinSegundoContorno() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val mlc = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/Mlc85.kt").readText()
        assertTrue(mlc.contains("sin segundo contorno"))
        assertFalse(mlc.contains(
            "Placa43(Modifier.fillMaxWidth()) {\n" +
            "        Column(verticalArrangement = " +
            "Arrangement.spacedBy(8.dp)) {\n" +
            "            Text(\"MLC LLM"))
        // Las placas de cada modelo quedan intactas.
        assertTrue(mlc.contains("Placa43(Modifier.fillMaxWidth())"))
    }

    @Test fun elegirTodosYOrdenBotonesRepositorio() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val ia = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/ia/AdministradoresIa.kt").readText()
        assertTrue(ia.contains("fun elegirTodos"))
        val repo = ia.substringAfter("CLAVE DEL SERVIDOR")
        val orden = listOf("\"INICIAR\"", "\"PAUSAR\"",
            "\"REANUDAR\"", "\"DETENER\"", "\"GUARDAR\"",
            "\"GUARDAR CLAVE\"", "\"PROBAR MODELO\"",
            "VERIFICAR / ACTUALIZAR MODELOS",
            "\"ELEGIR TODOS\"", "\"ELIMINAR REPOSITORIO\"")
            .map { repo.indexOf(it) }
        assertTrue(orden.all { it >= 0 })
        assertEquals(orden.sorted(), orden)
    }

    @Test fun analisisIa10FueraDeNoticiasSoloExpediente() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val principales = File(raiz, "src/main/java/com/" +
            "dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        val noticias = principales.substringAfter("fun P010")
            .substringBefore("fun P011")
        assertFalse(noticias.contains("AnalisisIa10_95"))
        val expediente = principales.substringAfter("fun P011")
            .substringBefore("fun P012")
        assertTrue(expediente.contains("AnalisisIa10_95"))
    }

    @Test fun grosorBarrasUnificadoEmaSma() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        fun leer(r: String) = File(raiz, r).readText()
        val primitivas = leer("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains("GROSOR_BARRA103 = 10"))
        assertTrue(primitivas.contains(
            "altura68(\n        GROSOR_BARRA103.toFloat()"))
        val indicadores = leer("src/main/java/com/dujani/" +
            "fenxi/analisis/IndicadoresVwap.kt")
        assertTrue(indicadores.contains("EMA 21"))
        assertTrue(indicadores.contains("MEDIA MÓVIL SIMPLE"))
    }

    @Test fun alertasMercadosSoloAlBuscar() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val alertas = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/alertas/Alertas101.kt").readText()
        assertTrue(alertas.contains(
            "if (buscaMercado.isBlank()) emptyList()"))
        assertTrue(alertas.contains("mercados solo al buscar"))
        assertFalse(alertas.contains(
            "filter { buscaMercado.isBlank() ||"))
    }

    @Test fun noticiasAlIdiomaElegido() {
        assertEquals(
            com.dujani.fenxi.noticias.DecisionTraduccion.YA_ESPANOL,
            com.dujani.fenxi.noticias.decisionTraduccion(
                "en", "EN", "en"))
        assertEquals(
            com.dujani.fenxi.noticias.DecisionTraduccion.TRADUCIR,
            com.dujani.fenxi.noticias.decisionTraduccion(
                "en", "EN", "fr"))
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val main = File(raiz, "src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt").readText()
        assertTrue(main.contains("ajustes.idioma"))
        assertTrue(main.contains("vaciarCacheTraduccion()"))
    }

    @Test fun expedienteTarjetaArribaGraficaSinAbrir() {
        var raiz = File(System.getProperty("user.dir"))
        if (!File(raiz, "src/main").exists()) raiz = File(raiz, "app")
        val principales = File(raiz, "src/main/java/com/" +
            "dujani/fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        val expediente = principales.substringAfter("fun P011")
            .substringBefore("fun P012")
        assertTrue(expediente.indexOf("MÁS AFECTA") <
            expediente.indexOf("Grafico43"))
        assertFalse(expediente.contains("Boton43(\"ABRIR "))
    }
}
