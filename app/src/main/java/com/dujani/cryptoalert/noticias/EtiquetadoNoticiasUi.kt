// © 2026 Dujani. Todos los derechos reservados.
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
        modifier = Modifier.widthIn(max = 132.dp)) {
        Text("PUBLICÓ: " + e.fuentes.joinToString(" · ")
            .ifBlank { "SIN FUENTE" },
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
