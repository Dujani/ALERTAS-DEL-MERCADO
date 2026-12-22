// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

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
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
/**
 * Fase 29: Noticias, Estados y Riesgos reales (peor SSIM fase 28:
 * RIESGOS 0,2459, NOTICIAS 0,2489, ESTADOS 0,2602).
 * - NOTICIAS: titulo duplicado y cinco filas de filtros empujaban
 *   la primera tarjeta fuera de pantalla; referencia = buscador,
 *   Estado/Activo y estados. Filtros secundarios plegados tras el
 *   boton Filtros, sin perder opciones.
 * - RIESGOS: el panel mapa de calor/contagio ocupaba la primera
 *   pantalla y Anomalias (su referencia) quedaba bajo el pliegue,
 *   ademas del dialogo ANR de Pixel Launcher en la captura CI.
 *   El panel pasa al final del cuerpo de Anomalias.
 * - ESTADOS: se capturaba la vista previa de diseno contra la
 *   referencia de Consolidacion; ahora captura el estado general
 *   real de Consolidacion.
 */
val PANTALLAS_FASE29 = listOf("NOTICIAS", "ESTADOS", "RIESGOS")

/** Pestana real que representa ESTADOS en Consolidacion. */
const val PESTANA_ESTADOS_29 = "Consolidación"

/** Filtros de Noticias visibles sin abrir el boton Filtros. */
val FILTROS_VISIBLES_NOTICIAS_29 = listOf("Estado", "Activo")
