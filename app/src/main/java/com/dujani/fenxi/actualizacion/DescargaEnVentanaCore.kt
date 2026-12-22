// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.actualizacion

import com.dujani.fenxi.*

import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
/**
 * Fase 60: la ventana de actualizacion descarga ahi mismo
 * (sin mandar al apartado Actualizacion) y al llegar al
 * 100 % con el APK verificado en disco aparece INSTALAR.
 * Causa raiz fase 59: el boton DESCARGAR de la ventana y
 * de la tarjeta cerraba el aviso y navegaba a Actualizacion,
 * y al 100 % el boton seguia diciendo DESCARGAR con la
 * condicion progreso < 0, asi que nunca aparecia Instalar.
 */
object DescargaEnVentanaCore {
    enum class Accion60 { DESCARGAR, DESCARGANDO, INSTALAR }

    fun accion60(progreso: Int, archivoExiste: Boolean): Accion60 = when {
        progreso >= 100 && archivoExiste -> Accion60.INSTALAR
        progreso in 0..99 -> Accion60.DESCARGANDO
        // Sin descargar, o 100 % sin archivo (borrado): descargar.
        else -> Accion60.DESCARGAR
    }

    fun etiquetaBoton60(progreso: Int, archivoExiste: Boolean): String =
        when (accion60(progreso, archivoExiste)) {
            Accion60.INSTALAR -> "INSTALAR"
            Accion60.DESCARGANDO -> "DESCARGANDO… $progreso %"
            Accion60.DESCARGAR -> "DESCARGAR"
        }
}
