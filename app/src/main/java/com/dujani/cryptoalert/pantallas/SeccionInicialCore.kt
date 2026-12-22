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
/**
 * Fase 28: pantallas con peor SSIM de la fase 27 (INICIO 0,2392,
 * VIGILANCIA 0,2627, NOTICIAS 0,2674, ESTADOS 0,2784, IA 0,2814).
 *
 * Causa raíz medida en las capturas CI de la fase 27:
 * - VIGILANCIA y ESTADOS capturaban INICIO: la sección inicial se
 *   aplicaba en un LaunchedEffect tras componer Inicio (ANR de
 *   7,2 s en el emulador) y la captura salía antes del cambio.
 *   Ahora la sección inicial es síncrona desde el primer frame.
 * - NOTICIAS e IA duplicaban cabecera: el panel genérico fase 24
 *   encima de la cabecera FASE propia del cuerpo empujaba el
 *   contenido real fuera de la primera pantalla, al contrario que
 *   su referencia. Igual en VIGILANCIA y CONSOLIDACION (ESTADOS),
 *   cuyo cuerpo ya trae su cabecera FASE 7 / FASE 10.
 */
val PANTALLAS_SIN_PANEL_DUPLICADO_28 = setOf(
    Seccion.NOTICIAS, Seccion.IA, Seccion.VIGILANCIA, Seccion.CONSOLIDACION,
    // Fase 29: RIESGOS igual; el mapa de calor/contagio no se pierde,
    // pasa al final del cuerpo de Anomalias (PanelRiesgos29).
    Seccion.RIESGOS,
    // Fase 31: EVALUACION igual; el panel generico duplicaba el
    // titulo y empujaba la tarjeta Precision de la referencia.
    Seccion.EVALUACION,
    // Fase 35: RADAR/MERCADOS/FUENTES reconstruidas desde cero como
    // fase01-radar/mercados/fuentes-ajustes; el panel generico fase 24
    // (mapa mundial, trio, proveedores) no esta en esas imagenes.
    Seccion.RADAR, Seccion.MERCADOS, Seccion.FUENTES,
    // Fase 37: ALERTAS reconstruida como fase02-alertas; el panel
    // generico duplicaba cabecera y tarjeta sobre el Centro.
    Seccion.ALERTAS
)

/** Sección inicial síncrona desde el extra de navegación. */
fun seccionInicial28(nombre: String?): Seccion =
    Seccion.entries.firstOrNull { it.name == nombre } ?: Seccion.INICIO

/** El panel genérico fase 24 solo donde el cuerpo no trae cabecera. */
fun mostrarPanelDuplicado28(seccion: Seccion): Boolean =
    seccion !in PANTALLAS_SIN_PANEL_DUPLICADO_28
