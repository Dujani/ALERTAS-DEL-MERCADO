// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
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
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// ---------- Fase 9 UI: clon de fase09-*.webp ----------
// Fase 22: TrioStats22, Subtarjetas22, filas densas con badge,
// CabeceraTabla22 y BarraSegmentada22 según lámina.
// Evaluación (Precisión medida, EN VIVO, aciertos/fallos, Alertas
// evaluadas, Periodo últimos 90 días, Precisión 7/30/90 días,
// Precisión en el tiempo, Por tipo de alerta, Medido con resultados
// reales, sin maquillar), Aciertos y fallos (Aciertos/Fallos/Sin
// resultado, Rendimiento, Total evaluadas, Últimos casos, Ver todos,
// Sin maquillar), Calibración de confianza (Gráfico de calibración,
// Probabilidad predicha vs. frecuencia real, Diagonal ideal, Error de
// calibración, Fiable, Tabla por tramos, Predicho → Real) y
// Aprendizaje medido (Aprendizaje sin fingir resultados, Datos reales,
// Sin relleno, Mejora medida, Ajustes aplicados/descartados,
// Evolución de precisión, Registro completo, Mejora continua).
// Las cifras de la imagen son de ejemplo: aquí solo datos reales.

@Composable
private fun Tarjeta9(
    borde: Color = Borde,
    contenido: @Composable () -> Unit
) {
    Tarjeta27(acento = borde, contenido = contenido)  // Fase 27
}

