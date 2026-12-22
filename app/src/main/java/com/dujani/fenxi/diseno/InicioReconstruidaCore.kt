// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
// Fase 35: reconstruccion DESDE CERO de fase01-inicio (1008x2240),
// inventario pixel por pixel. Regiones medidas sobre la referencia
// (fracciones del alto de la pantalla interior del telefono):
//  cabecera icono+FĒNXĪ+ALERTAS·RADAR·MERCADOS+campana+engranaje
//  barra FASE 1 · INICIO / Panel general del ecosistema / EN VIVO
//  RADAR DE MERCADO ancho completo: titulo, ACTIVO, radar circular,
//    pie 24 SENALES / +12 ALCISTAS / -4 BAJISTAS
//  MIEDO Y CODICIA ancho completo: chip clasificacion, velocimetro
//    arco rojo->naranja->amarillo->verde, 0 MIEDO, 100 CODICIA,
//    valor grande + delta, AVARICIA MODERADA / NEUTRAL
//  INDICADORES DE ACTIVOS / VER TODOS: BTC, ETH, ORO, NASDAQ
//    icono circular, nombre, precio, variacion, mini-velas
//  navegacion Inicio/Radar/Alertas/Mercados/Secciones (Scaffold)
// Colores medidos de pixeles: fondo #000C15/#000A14, panel #061219,
// cian de acento y verde fosforescente de la referencia.
// Lo que NO esta en la imagen y sale de Inicio: radar holografico +
// indice lado a lado, SENAL DESTACADA IA, Grafico en vivo,
// OPORTUNIDADES IA, botones Ballenas/Todo el mercado y rejilla 2 col.
// Esas funciones quedan en sus apartados (IA, Oportunidades, Radar,
// Mercados, Secciones/Ballenas).

val INICIO35_ORDEN = listOf(
    "CABECERA", "FASE1_INICIO", "RADAR_DE_MERCADO",
    "MIEDO_Y_CODICIA", "INDICADORES_DE_ACTIVOS", "NAVEGACION"
)

val INICIO35_ACTIVOS = listOf("BTC", "ETH", "ORO", "NASDAQ")

/** Senales reales del radar: activos seguidos con cotizacion. */
fun senalesRadar35(variaciones: List<Double>): Triple<Int, Int, Int> =
    Triple(
        variaciones.size,
        variaciones.count { it >= 0 },
        variaciones.count { it < 0 }
    )

/** Etiqueta bajo el valor, como la referencia (AVARICIA MODERADA). */
fun etiquetaMiedo35(valor: Int): Pair<String, String> = when (valor.coerceIn(0, 100)) {
    in 0..24 -> "MIEDO EXTREMO" to "MIEDO"
    in 25..44 -> "MIEDO MODERADO" to "MIEDO"
    in 45..55 -> "NEUTRAL" to "NEUTRAL"
    in 56..74 -> "AVARICIA MODERADA" to "NEUTRAL"
    else -> "AVARICIA EXTREMA" to "CODICIA"
}

fun chipMiedo35(valor: Int): String = when (valor.coerceIn(0, 100)) {
    in 0..24 -> "MIEDO EXTREMO"
    in 25..44 -> "MIEDO"
    in 45..55 -> "NEUTRAL"
    in 56..74 -> "NEUTRAL-ALCISTA"
    else -> "CODICIA EXTREMA"
}
