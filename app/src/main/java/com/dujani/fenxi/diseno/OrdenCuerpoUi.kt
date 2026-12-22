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

