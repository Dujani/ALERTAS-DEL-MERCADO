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

    @Volatile private var instalado = false

    fun instalar(ctx: Context) {
        if (instalado) return
        instalado = true
        val anterior = Thread.getDefaultUncaughtExceptionHandler()
        val carpeta = ctx.filesDir
        Thread.setDefaultUncaughtExceptionHandler { hilo, error ->
            runCatching {
                File(carpeta, ARCHIVO).writeText(
                    formatear(hilo.name, error,
                        System.currentTimeMillis()))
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

    fun ultimo(ctx: Context): String? = runCatching {
        File(ctx.filesDir, ARCHIVO).takeIf { it.exists() }
            ?.readText()?.take(4000)
    }.getOrNull()
}
