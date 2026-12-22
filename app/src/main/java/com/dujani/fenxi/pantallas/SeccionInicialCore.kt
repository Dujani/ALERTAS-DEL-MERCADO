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
