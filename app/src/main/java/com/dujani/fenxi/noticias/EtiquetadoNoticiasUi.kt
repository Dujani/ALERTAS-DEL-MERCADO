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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/** Fase 67: etiqueta de quien publico, esquina superior
 *  derecha dentro del contorno, mismo tamano de letra que la
 *  etiqueta verificada/no verificada de abajo a la derecha. */
@Composable
fun EtiquetaQuienPublico67(e: Expediente) {
    val quien = e.clasificacion.quien?.takeIf { it.isNotBlank() }
    Column(horizontalAlignment = Alignment.End,
        modifier = Modifier.width(118.dp)) {
        Text("PUBLICÓ: " + e.fuentes.joinToString(" · ")
            .ifBlank { "SIN FUENTE" },
            modifier = Modifier.fillMaxWidth(),
            color = Ambar41,
            fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        if (quien != null) Text("DECLARA: $quien", color = Cobre41,
            fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
    }
}

@Composable
fun EtiquetaVerificada67(e: Expediente) {
    val noVerificada = e.estado.etiqueta.uppercase()
        .startsWith("NO")
    Text(e.estado.etiqueta, color = if (noVerificada) Rojo43
        else Verde43,
        fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
        fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
}

/** Tarjeta de noticia fase 67: titulo completo sin recorte,
 *  quien publico arriba a la derecha dentro del contorno y
 *  verificada/no verificada abajo a la derecha. */
@Composable
fun TarjetaNoticia67(e: Expediente, alTocar: () -> Unit) {
    val af = NoticiasUniversalesCore.afectados(e)
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) { Column {
        Row(verticalAlignment = Alignment.Top) {
            IconoDiseno49(Icons.Filled.Newspaper, 46)
            Spacer(Modifier.width(11.dp))
            Text(e.titulo, color = Crema42, fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            EtiquetaQuienPublico67(e)
        }
        Spacer(Modifier.height(7.dp))
        BarraImpactoNoticia91(e)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text((if (af.isEmpty()) "🟡 SIN MERCADO CLARO"
                  else "🔴 " + af.first().simbolo) + " · " +
                hora43(e.ultimaPublicacionEn) + " CDMX",
                color = if (af.isEmpty()) Ambar41 else Rojo43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            EtiquetaVerificada67(e)
            Text("  ›", color = Ambar41, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold)
        }
    } }
}

// Fase 68: fuera el diseno dorado de la primera imagen que
// la fase 67 puso en Inteligencia IA (orden de Dujani).

/**
 * Fase 91: noticias mismo diseno y colores que el resto,
 * barra de impacto con semaforo: rojo afecta mas, ambar
 * afecta menos, verde tono positivo confirmado. El impacto
 * sale de afectados y fuentes reales del expediente.
 */
@Composable fun BarraImpactoNoticia91(e: Expediente) {
    val af = NoticiasUniversalesCore.afectados(e)
    val puntos = af.maxOfOrNull { it.puntos } ?: 0
    val impacto = ((puntos * 12) + e.fuentes.size * 8 +
        if (e.estado.name == "CONFIRMADA") 20 else 0)
        .coerceIn(5, 100)
    val color = when {
        e.tono == "Positivo" &&
            e.estado.name == "CONFIRMADA" -> Verde43
        af.firstOrNull()?.semaforo == "ROJO" -> Rojo43
        else -> Ambar41
    }
    val semaforo = when (color) {
        Verde43 -> "🟢 IMPACTO POSITIVO CONFIRMADO"
        Rojo43 -> "🔴 IMPACTO ALTO"
        else -> "🟡 IMPACTO MEDIO"
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(semaforo, color = color, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text("IMPACTO $impacto/100 · TONO " +
                e.tono.uppercase(), color = Suave43,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Barra43(impacto / 100f, color)
        Spacer(Modifier.height(6.dp))
    }
}
