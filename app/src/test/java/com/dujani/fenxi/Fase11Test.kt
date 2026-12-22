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

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Fase 11: distribución reconstruida de cada referencia. Los tokens
// medidos sobre el rectángulo de pantalla de las láminas no derivan.
class Fase11Test {

    @Test
    fun geometriaMedidaDeLaReferencia() {
        assertEquals(14.dp, DistribucionReferencia.margenPantalla)
        assertEquals(10.dp, DistribucionReferencia.separacionBloques)
        assertEquals(16.dp, DistribucionReferencia.radioTarjeta)
        assertEquals(52.dp, DistribucionReferencia.altoBarraFase)
        assertEquals(37.sp, DistribucionReferencia.tituloGrandeSp)
    }

    @Test
    fun ejemploCapturaRellenaPantallasSinTocarUsoReal() {
        val estado = estadoEjemploCaptura(UiState())
        assertTrue(estado.quotes.isNotEmpty())
        assertTrue(estado.series.all { it.suficiente })
        assertEquals(4, estado.expedientes.size)
        assertEquals(4, estado.alertas.size)
        assertEquals(5, estado.anomalias.size)
        assertEquals(68, estado.miedoCodicia?.valor)
        // La fuente declara que es ejemplo de captura, no dato real.
        assertTrue(estado.series.all { it.fuente.contains("Ejemplo") })
        assertTrue(estado.alertas.all { it.fuente.contains("Ejemplo") })
    }
}
