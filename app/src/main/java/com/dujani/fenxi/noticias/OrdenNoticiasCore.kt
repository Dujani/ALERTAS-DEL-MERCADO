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
 * Fase 31: Noticias (0,2778), Vigilancia (0,2939), IA (0,2939) y
 * Evaluación (0,2945) de la fase 30.
 *
 * Causa raíz en las capturas CI fase 30 frente a su referencia:
 * - NOTICIAS: pestañas Todas/Declaraciones y botón Alertas entre el
 *   título y el buscador; la referencia va título → buscador →
 *   Estado/Fuente/Activo → estados → tarjetas ACONTECIMIENTO.
 * - VIGILANCIA: título de cuerpo + PRÓXIMAMENTE + pestañas antes que
 *   el contenido; la referencia va título → estado → últimas
 *   comprobaciones → actividad reciente → activos vigilados →
 *   próxima comprobación.
 * - IA: título de cuerpo + pestañas + selector/buscador antes que la
 *   tarjeta; la referencia va barra de fase → tarjeta Análisis IA
 *   (resumen, gráfico, evidencias, confianza, riesgos, invalidación)
 *   → GENERAR ANÁLISIS. En CI la maqueta no traía análisis.
 * - EVALUACIÓN: panel genérico fase 24 encima del cuerpo (duplicaba
 *   EVALUACIÓN) y la maqueta sin casos cerrados; el cuerpo ya sigue
 *   el orden de la referencia tras las pestañas.
 */
val ORDEN_FASE31 = mapOf(
    "NOTICIAS" to listOf(
        "titulo", "buscador", "filtros", "estados", "acontecimientos",
        "declaraciones", "alertas"
    ),
    "VIGILANCIA" to listOf(
        "titulo", "estado", "comprobaciones", "actividad", "activos",
        "proxima", "pestanas", "proximamente"
    ),
    "IA" to listOf(
        "barra-fase", "tarjeta-analisis", "generar", "selector",
        "buscador", "pestanas"
    ),
    "EVALUACION" to listOf(
        "titulo", "precision", "pestanas", "periodos", "tiempo", "tipo"
    )
)
