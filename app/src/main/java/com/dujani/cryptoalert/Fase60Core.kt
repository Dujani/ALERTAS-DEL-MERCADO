package com.dujani.cryptoalert

/**
 * Fase 60: la ventana de actualizacion descarga ahi mismo
 * (sin mandar al apartado Actualizacion) y al llegar al
 * 100 % con el APK verificado en disco aparece INSTALAR.
 * Causa raiz fase 59: el boton DESCARGAR de la ventana y
 * de la tarjeta cerraba el aviso y navegaba a Actualizacion,
 * y al 100 % el boton seguia diciendo DESCARGAR con la
 * condicion progreso < 0, asi que nunca aparecia Instalar.
 */
object Fase60Core {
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
