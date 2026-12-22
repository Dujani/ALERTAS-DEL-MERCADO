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
