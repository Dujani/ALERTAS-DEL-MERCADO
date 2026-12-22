package com.dujani.cryptoalert.noticias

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
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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
