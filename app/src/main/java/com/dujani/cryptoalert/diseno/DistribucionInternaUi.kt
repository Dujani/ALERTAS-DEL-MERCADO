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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 22 (autorizada 2026-12-19): distribución interna fina
// pantalla por pantalla según las láminas del paquete de 53.
// La fase 20 reconstruyó cabecera/panel y la 21 los contenedores
// del cuerpo; aquí se reconstruye cómo se reparte cada bloque por
// dentro, como en la referencia: filas densas icono|nombre|
// precio|badge|mini-gráfico, tríos de estadísticas con divisores,
// sub-tarjetas en dos columnas (Evidencias|Evolución), barras
// segmentadas de nivel (Regiones), cabeceras de tabla
// (ACTIVO|PRECIO|24H|GRÁFICO) y rejillas de accesos. Datos y
// funciones reales intactos; sin captura como fondo; lo que no
// tiene capacidad real lleva PRÓXIMAMENTE rojo debajo del nombre
// y sigue pulsable.

/** Especificación de distribución interna por pantalla (lámina). */
data class Espec22(
    val columnasRejilla: Int,
    val iconoDp: Int,
    val separacionDp: Int,
    val filaDensa: Boolean
)

fun espec22(clave: String): Espec22 = when (clave) {
    "RADAR" -> Espec22(1, 34, 8, true)
    "NOTICIAS" -> Espec22(1, 30, 10, false)
    "ALERTAS" -> Espec22(2, 40, 10, false)
    "OPORTUNIDADES", "RIESGOS" -> Espec22(2, 34, 8, true)
    "INTERMERCADO" -> Espec22(2, 38, 8, false)
    "IA" -> Espec22(2, 34, 10, false)
    "MERCADOS", "TODO_MERCADO" -> Espec22(1, 30, 6, true)
    "FLUJOS", "BALLENAS" -> Espec22(2, 36, 8, true)
    "CALENDARIO" -> Espec22(1, 40, 8, true)
    "SIMULADOR" -> Espec22(3, 30, 8, false)
    "HISTORIAL", "EVALUACION" -> Espec22(2, 34, 8, true)
    "INFORMES" -> Espec22(3, 32, 8, false)
    "FUENTES", "VIGILANCIA" -> Espec22(1, 32, 8, true)
    "CONSOLIDACION" -> Espec22(2, 36, 10, false)
    "AJUSTES" -> Espec22(2, 32, 8, true)
    "SECCIONES" -> Espec22(3, 40, 10, false)
    "DETALLE_ACTIVO" -> Espec22(2, 34, 8, true)
    else -> Espec22(2, 34, 8, true)
}

/** Icono circular con volumen: esfera degradada, luz y borde. */
@Composable
fun IconoVolumen22(simbolo: String, color: Color = Cian, tamano: Int = 34) {
    Box(
        Modifier.size(tamano.dp)
            .shadow(8.dp, CircleShape, spotColor = color.copy(alpha = 0.7f))
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.35f), Color(0xFF000000))
                )
            )
            .border(1.dp, color.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Brillo superior de la esfera.
        Canvas(Modifier.size(tamano.dp)) {
            drawCircle(
                Color.White.copy(alpha = 0.35f), size.minDimension * 0.16f,
                Offset(size.width * 0.34f, size.height * 0.26f)
            )
        }
        Text(
            simbolo.take(3), color = Color.White, fontSize = (tamano * 0.34f).sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 1
        )
    }
}

/** Badge de variación como la lámina: píldora verde/roja. */
@Composable
fun Badge22(texto: String, positivo: Boolean) {
    val color = if (positivo) Verde else Rojo
    Box(
        Modifier.clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

/** Trío de estadísticas con divisores, como bajo el mapa Radar. */
@Composable
fun TrioStats22(stats: List<Triple<String, String, Color>>) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        stats.take(3).forEachIndexed { i, (valor, etiqueta, color) ->
            if (i > 0) {
                Box(
                    Modifier.width(1.dp).height(42.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Cian.copy(alpha = 0.4f), Color.Transparent)))
                )
            }
            Column(
                Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(valor, color = color, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text(
                    etiqueta, color = TextoSuave, fontSize = 10.5.sp,
                    textAlign = TextAlign.Center, maxLines = 2
                )
            }
        }
    }
}

/** Barra segmentada de nivel, como Regiones en Radar. */
@Composable
fun BarraSegmentada22(nivel: Float, color: Color, segmentos: Int = 14) {
    val activos = (nivel.coerceIn(0f, 1f) * segmentos).toInt()
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(segmentos) { i ->
            Box(
                Modifier.width(7.dp).height(5.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (i < activos) color else color.copy(alpha = 0.15f))
            )
        }
    }
}

/** Cabecera de tabla de la lámina Mercados. */
@Composable
fun CabeceraTabla22(columnas: List<String>) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        columnas.forEachIndexed { i, c ->
            Text(
                c, color = TextoSuave, fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp,
                modifier = Modifier.weight(if (i == 0) 1.6f else 1f),
                textAlign = if (i == 0) TextAlign.Start else TextAlign.End
            )
        }
    }
}

/** Dos sub-tarjetas lado a lado (Evidencias | Evolución). */
@Composable
fun Subtarjetas22(
    izquierda: @Composable () -> Unit,
    derecha: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { Subtarjeta22 { izquierda() } }
        Box(Modifier.weight(1f)) { Subtarjeta22 { derecha() } }
    }
}

@Composable
fun Subtarjeta22(contenido: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF000000))))
            .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) { contenido() }
}

/** Rejilla de bloques en columnas según la lámina de la pantalla. */
@Composable
fun Rejilla22(
    columnas: Int,
    bloques: List<@Composable () -> Unit>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bloques.chunked(columnas.coerceAtLeast(1)).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { bloque ->
                    Box(Modifier.weight(1f)) { bloque() }
                }
                repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

