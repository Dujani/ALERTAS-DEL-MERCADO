package com.dujani.cryptoalert.analisis

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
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
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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

