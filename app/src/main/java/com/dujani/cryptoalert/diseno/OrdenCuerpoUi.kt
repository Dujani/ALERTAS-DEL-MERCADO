package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
// Fase 21 (autorizada 2026-12-19): reconstrucción del cuerpo
// completo de las 21 pantallas restantes y subpantallas
// alcanzables, según las imágenes del paquete de 53. La fase 20
// reconstruyó cabecera + panel principal; aquí se sustituyen las
// tarjetas y contenedores anteriores del cuerpo por estas
// primitivas nuevas (material cristal oscuro, borde luminoso,
// riel de acento lateral, línea de luz superior y marcador
// hexagonal de sección, como las láminas), reordenando cada
// cuerpo en el orden de su referencia y conservando datos,
// funciones y controles reales. Sin captura como fondo.
// Lo que no tiene capacidad real lleva «PRÓXIMAMENTE» en rojo
// debajo del nombre y sigue pulsable.

/** Orden de secciones del cuerpo por pantalla, según su referencia. */
fun ordenCuerpo21(clave: String): List<String> = when (clave) {
    "RADAR" -> listOf("Resumen", "Filtros", "Activos en el radar", "Escaneo completo")
    "NOTICIAS" -> listOf("Titulares", "Expedientes", "Declaraciones", "Reglas de noticias")
    "ALERTAS" -> listOf("Reglas", "Alertas activas", "Historial", "Seguimiento")
    "HISTORIAL" -> listOf("Seguimiento", "Resultados", "Precisión")
    "OPORTUNIDADES" -> listOf("Hipótesis", "Evidencias", "Invalidación", "Riesgos")
    "RIESGOS" -> listOf("Mapa de calor", "Anomalías", "Riesgos acumulados")
    "INTERMERCADO" -> listOf("Grafo", "Correlaciones", "Divergencias", "Contagio")
    "IA" -> listOf("Modo", "Análisis", "Escenarios", "Evidencias y riesgos", "Historial")
    "MERCADOS" -> listOf("Categorías", "Activos", "Todo el mercado")
    "TODO_MERCADO" -> listOf("Buscador", "Universo completo", "Seguidos")
    "FLUJOS" -> listOf("Flujos de capital", "Liquidez", "Stablecoins", "Interés abierto")
    "BALLENAS" -> listOf("Movimientos grandes", "Compras y ventas", "Transferencias")
    "CALENDARIO" -> listOf("Evento clave", "Próximos eventos", "Recordatorios")
    "SIMULADOR" -> listOf("Parámetros", "Escenarios", "Resultados históricos")
    "EVALUACION" -> listOf("Evaluación", "Aciertos y fallos", "Calibración", "Aprendizaje medido")
    "INFORMES" -> listOf("Resumen", "Informes", "Memoria histórica", "Exportar")
    "FUENTES" -> listOf("Proveedores", "Salud de fuentes", "Latencia")
    "VIGILANCIA" -> listOf("Estado", "Backend", "Notificaciones push", "Autodiagnóstico")
    "CONSOLIDACION" -> listOf("Seguridad", "Rendimiento", "Manual", "Actualización")
    "AJUSTES" -> listOf("Modo de operación", "Activos", "Intervalos", "Traducción", "Permisos")
    "SECCIONES" -> listOf("Accesos principales", "Todas las secciones")
    "DETALLE_ACTIVO" -> listOf("Precio", "Gráfico", "Indicadores", "Alertas", "Noticias")
    else -> listOf("Resumen", "Detalle")
}

