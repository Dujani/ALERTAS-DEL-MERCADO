package com.dujani.cryptoalert.pantallas

import com.dujani.cryptoalert.*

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
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 11: distribución reconstruida de cada referencia fase01-fase10.
// Geometría medida sobre el rectángulo de pantalla de cada lámina
// (la maqueta trae marco y fondo exterior que no forman parte de la
// interfaz): margen lateral ~3,4 % del ancho, cabecera ~7 % del alto,
// chip de fase ~3 %, título grande ~9-12 %, tarjetas a todo el ancho
// con separación ~1 % y navegación inferior ~7 %. Los valores viven
// aquí y las pantallas los consumen; detalle en docs/FASE-11.md.
object DistribucionReferencia {
    val margenPantalla = 14.dp
    val separacionBloques = 10.dp
    val radioTarjeta = 16.dp
    val rellenoTarjeta = 14.dp
    val altoBarraFase = 52.dp
    val altoCabecera = 64.dp
    val altoNavegacion = 66.dp
    val tituloGrandeSp = 37.sp
    val tituloTarjetaSp = 15.sp
    val subtituloSp = 13.sp
    val etiquetaSp = 11.sp
}

