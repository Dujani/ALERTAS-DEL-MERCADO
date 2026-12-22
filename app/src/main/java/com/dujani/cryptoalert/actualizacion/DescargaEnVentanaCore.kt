package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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
