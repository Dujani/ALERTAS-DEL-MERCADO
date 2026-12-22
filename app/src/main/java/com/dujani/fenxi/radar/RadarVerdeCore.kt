// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.radar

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
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
/**
 * Fase 64: tarjetas de altura normal y radar clonado de la
 * tercera imagen de Dujani (radar circular verde con aro
 * metalico, barrido verde, matriz de puntos rojos/verdes y
 * chips BTC/ETH/XRP/XLM/HBAR), con Clonacion pro universal.
 *
 * Causa de las tarjetas muy altas: Spark43 llevaba
 * fillMaxWidth() dentro de una Row (FilaActivo43 y la tarjeta
 * de Seguimiento). El Canvas se quedaba con todo el ancho,
 * el nombre y el precio se apretaban a unos pocos dp y el
 * texto se partia letra por letra en vertical, estirando la
 * tarjeta. Ahora la grafica de fila tiene ancho fijo y solo
 * las tarjetas de Inicio (columna) la piden a todo el ancho.
 */
object RadarVerdeCore {
    const val anchoSparkFilaDp = 92
    const val altoSparkDp = 38
    // Colores medidos de la tercera imagen (radar verde).
    const val verdeRadar = 0xFF39FF6AL
    const val verdeOscuroRadar = 0xFF0A1F10L
    const val rojoPuntosRadar = 0xFF8A1420L
    const val cianEtiquetaRadar = 0xFF35C4DCL
    val puntos = listOf(
        "TARJETAS ALTURA NORMAL INFORMACION COMPLETA",
        "RADAR TERCERA IMAGEN TAL CUAL CLONACION PRO UNIVERSAL"
    )
}
