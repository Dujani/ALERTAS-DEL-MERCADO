package com.dujani.cryptoalert

import org.junit.Assert.assertEquals
import org.junit.Test

class Fase60Test {
    @Test fun alCienConArchivoApareceInstalar() {
        assertEquals(Fase60Core.Accion60.INSTALAR,
            Fase60Core.accion60(100, archivoExiste = true))
        assertEquals("INSTALAR", Fase60Core.etiquetaBoton60(100, true))
    }

    @Test fun descargandoMuestraProgresoSinInstalar() {
        assertEquals(Fase60Core.Accion60.DESCARGANDO,
            Fase60Core.accion60(57, archivoExiste = false))
        assertEquals("DESCARGANDO… 57 %", Fase60Core.etiquetaBoton60(57, false))
    }

    @Test fun sinDescargarEsDescargarEnLaMismaVentana() {
        assertEquals(Fase60Core.Accion60.DESCARGAR,
            Fase60Core.accion60(-1, archivoExiste = false))
        assertEquals("DESCARGAR", Fase60Core.etiquetaBoton60(-1, false))
    }

    @Test fun cienSinArchivoVuelveADescargar() {
        // Archivo borrado tras el 100 %: no se finge Instalar.
        assertEquals(Fase60Core.Accion60.DESCARGAR,
            Fase60Core.accion60(100, archivoExiste = false))
    }
}
