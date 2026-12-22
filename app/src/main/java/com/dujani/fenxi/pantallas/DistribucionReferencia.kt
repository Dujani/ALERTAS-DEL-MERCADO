// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import com.dujani.fenxi.*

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
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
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

