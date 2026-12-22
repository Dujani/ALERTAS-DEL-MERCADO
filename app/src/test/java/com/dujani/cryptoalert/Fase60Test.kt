package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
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

import org.junit.Assert.assertEquals
import org.junit.Test

class Fase60Test {
    @Test fun alCienConArchivoApareceInstalar() {
        assertEquals(DescargaEnVentanaCore.Accion60.INSTALAR,
            DescargaEnVentanaCore.accion60(100, archivoExiste = true))
        assertEquals("INSTALAR", DescargaEnVentanaCore.etiquetaBoton60(100, true))
    }

    @Test fun descargandoMuestraProgresoSinInstalar() {
        assertEquals(DescargaEnVentanaCore.Accion60.DESCARGANDO,
            DescargaEnVentanaCore.accion60(57, archivoExiste = false))
        assertEquals("DESCARGANDO… 57 %", DescargaEnVentanaCore.etiquetaBoton60(57, false))
    }

    @Test fun sinDescargarEsDescargarEnLaMismaVentana() {
        assertEquals(DescargaEnVentanaCore.Accion60.DESCARGAR,
            DescargaEnVentanaCore.accion60(-1, archivoExiste = false))
        assertEquals("DESCARGAR", DescargaEnVentanaCore.etiquetaBoton60(-1, false))
    }

    @Test fun cienSinArchivoVuelveADescargar() {
        // Archivo borrado tras el 100 %: no se finge Instalar.
        assertEquals(DescargaEnVentanaCore.Accion60.DESCARGAR,
            DescargaEnVentanaCore.accion60(100, archivoExiste = false))
    }
}
