// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.seguridad

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fase 113: si la aplicacion se cierra por un error, queda
 * registrado el ultimo cierre (fecha, hilo, error y pila)
 * en un archivo interno para poder revisar la causa sin
 * Shizuku ni herramientas externas. El manejador anterior
 * se sigue llamando: el cierre no se oculta ni se finge.
 */
object RegistroCierre113 {
    const val ARCHIVO = "ultimo-cierre.txt"
    const val HISTORIAL = "historial-cierres.txt"
    const val MAX_HISTORIAL = 10

    @Volatile private var instalado = false

    fun instalar(ctx: Context) {
        if (instalado) return
        instalado = true
        val anterior = Thread.getDefaultUncaughtExceptionHandler()
        val carpeta = ctx.filesDir
        Thread.setDefaultUncaughtExceptionHandler { hilo, error ->
            runCatching {
                val rt = Runtime.getRuntime()
                val libreMb = rt.freeMemory() / 1048576
                val totalMb = rt.totalMemory() / 1048576
                val maxMb = rt.maxMemory() / 1048576
                val registro = formatear(hilo.name, error,
                    System.currentTimeMillis()) +
                    "Memoria MB libre/total/max: " +
                    "$libreMb/$totalMb/$maxMb\n"
                File(carpeta, ARCHIVO).writeText(registro)
                val previo = File(carpeta, HISTORIAL)
                    .takeIf { it.exists() }?.readText() ?: ""
                File(carpeta, HISTORIAL).writeText(
                    recortarHistorial(registro + "---\n" + previo))
            }
            if (anterior != null) anterior.uncaughtException(hilo, error)
            else {
                android.os.Process.killProcess(
                    android.os.Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
    }

    fun formatear(hilo: String, error: Throwable, en: Long): String {
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
            Locale.US).format(Date(en))
        val pila = error.stackTrace.take(30)
            .joinToString("\n") { "  en $it" }
        val causa = error.cause?.let {
            "\nCausa: ${it.javaClass.name}: ${it.message}" } ?: ""
        return "ULTIMO CIERRE FĒNXĪ\nFecha: $fecha\n" +
            "Hilo: $hilo\nError: ${error.javaClass.name}: " +
            "${error.message}$causa\nPila:\n$pila\n"
    }

    /** Conserva solo los ultimos cierres registrados. */
    fun recortarHistorial(texto: String): String =
        texto.split("---\n").filter { it.isNotBlank() }
            .take(MAX_HISTORIAL)
            .joinToString("---\n") { it.trimEnd() + "\n" }

    /**
     * Patron de cierres: error que mas se repite en el
     * historial y cuantas veces, para ver la causa que
     * se repite sin inventarla.
     */
    fun patron(historial: String): String {
        val errores = Regex("Error: ([^:\\n]+)")
            .findAll(historial).map { it.groupValues[1] }
            .toList()
        if (errores.isEmpty()) return "SIN CIERRES REGISTRADOS"
        val (error, veces) = errores.groupingBy { it }
            .eachCount().maxByOrNull { it.value }!!
        return "PATRON: $error x$veces de ${errores.size} cierres"
    }

    fun historial(ctx: Context): String? = runCatching {
        File(ctx.filesDir, HISTORIAL).takeIf { it.exists() }
            ?.readText()?.take(8000)
    }.getOrNull()

    fun ultimo(ctx: Context): String? = runCatching {
        File(ctx.filesDir, ARCHIVO).takeIf { it.exists() }
            ?.readText()?.take(4000)
    }.getOrNull()
}
