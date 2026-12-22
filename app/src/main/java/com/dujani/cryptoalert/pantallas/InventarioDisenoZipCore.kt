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
 * Fase 34: solo el diseño del ZIP de 53 imágenes
 * (ai_179_syeb.zip, SHA-256 f1c6ad90…66550e, idéntico al paquete
 * aprobado de 13 láminas + 40 pantallas fase por fase).
 * Orden de Dujani: skill de clonación elemento por elemento;
 * quitar lo que sobre en código/diseño y no esté en el ZIP;
 * implementar lo que falte del ZIP. Sin quitar funciones reales
 * que el ZIP muestra: lo sin capacidad sigue PRÓXIMAMENTE rojo.
 */
val INVENTARIO_ZIP_34 = listOf(
    // 13 láminas
    "laminas/01-inicio-radar-noticias-alertas", "laminas/02-oportunidades-riesgos-intermercado-ia",
    "laminas/03-mercados-flujos-calendario-simulador", "laminas/04-historial-informes-fuentes-ajustes",
    "laminas/fase01-futurista", "laminas/fase01-lamina", "laminas/fase02-futurista",
    "laminas/fase02-lamina", "laminas/fase03-lamina", "laminas/fase04-lamina",
    "laminas/fases05-07-lamina", "laminas/fases08-10-lamina", "laminas/futurista-actual",
    // 40 pantallas fase por fase
    "fase01-inicio", "fase01-radar", "fase01-mercados", "fase01-fuentes-ajustes",
    "fase02-alertas", "fase02-detalle-alerta", "fase02-reglas", "fase02-seguimiento",
    "fase03-noticias", "fase03-expediente", "fase03-declaraciones", "fase03-contradicciones",
    "fase04-intermercado", "fase04-matriz-correlaciones", "fase04-divergencias", "fase04-cadena-contagio",
    "fase05-anomalias", "fase05-ballenas", "fase05-flujos-liquidez", "fase05-calendario-macro",
    "fase06-analisis-ia", "fase06-modos-ia", "fase06-clave-limite-gasto", "fase06-evidencias-confianza-riesgos",
    "fase07-vigilancia-24-7", "fase07-backend", "fase07-notificaciones-push", "fase07-autodiagnostico-fuentes",
    "fase08-escenarios", "fase08-oportunidades-riesgos", "fase08-simulador", "fase08-informes-memoria",
    "fase09-evaluacion", "fase09-aciertos-fallos", "fase09-calibracion-confianza", "fase09-aprendizaje-medido",
    "fase10-consolidacion", "fase10-seguridad-rendimiento", "fase10-manual", "fase10-actualizacion-repositorio"
)

/** Diseño visible quitado por no estar en el ZIP. */
val QUITADO_34 = listOf(
    "marca-ai-omega-300-cabecera",       // ZIP: «Crypto Alert AI»
    "icono-persona-cabecera",             // ZIP: engranaje de ajustes
    "subtitulo-inicio-inteligencia",      // ZIP: ALERTAS · RADAR · MERCADOS
    "chip-omega-300",                     // no está en el ZIP
    "eyebrow-omega-300-titulos",          // no está en el ZIP
    "panel-proveedores-ballenas",         // fase05-ballenas: trío, filtros, tarjetas, gráfico, interpretación
    "botones-ver-radar-alertas-inicio",   // duplican la navegación del ZIP
    "nota-fase19-inicio"                  // texto de fase, no está en fase01-inicio
)

/** Del ZIP, presente en la app o con PRÓXIMAMENTE rojo si falta capacidad. */
val FALTANTE_34 = listOf(
    "cabecera-crypto-alert-ai", "engranaje-ajustes", "subtitulo-inicio-zip"
)
