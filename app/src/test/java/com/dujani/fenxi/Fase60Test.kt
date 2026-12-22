// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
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
