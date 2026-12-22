package com.dujani.cryptoalert.alertas

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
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
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

fun colorNivel(nivel: NivelAlerta): Color = when (nivel) {
    NivelAlerta.CRITICO -> Rojo
    NivelAlerta.ALTO -> MotorDiseno.naranjaAlto
    NivelAlerta.MODERADO -> Ambar
    NivelAlerta.BAJO -> Cian
    NivelAlerta.INFORMATIVO -> TextoSuave
}

@Composable
fun TarjetaAlerta(state: UiState, alerta: AlertaEntity, alTocar: () -> Unit) {
    val nivel = NivelAlerta.entries.firstOrNull { it.name == alerta.nivel }
        ?: NivelAlerta.INFORMATIVO
    val def = (ACTIVOS + state.ajustes.seguidosExtraDefs())
        .firstOrNull { it.id == alerta.assetId }
    val quote = state.quotes[alerta.assetId]
    val seguimientos = state.seguimientos.filter { it.alertaId == alerta.id }
    val registrados = seguimientos.filter { it.estado.startsWith("REGISTRADA") }
    val ultimo = registrados.maxByOrNull { it.minutosObjetivo }
    val color = colorNivel(nivel)
    // Fase 27: contenedor unificado biselado con riel del nivel.
    Tarjeta27(Modifier.fillMaxWidth(), acento = color, alTocar = alTocar) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoVolumen22(
                    def?.simbolo ?: alerta.assetId.uppercase(), color,
                    espec22("ALERTAS").iconoDp + 6
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        (def?.simbolo ?: alerta.assetId.uppercase()) + "/USDT",
                        color = Texto, fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        def?.nombre ?: alerta.assetId,
                        color = TextoSuave, fontSize = 12.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatoPrecio(alerta.precio, def?.decimales ?: 2),
                            color = Texto, fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp, maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        Badge22(
                            formatoVariacion(alerta.variacion24h) +
                                if (alerta.variacion24h >= 0) " ▲" else " ▼",
                            alerta.variacion24h >= 0
                        )
                    }
                }
                // Lámina: nivel sobre el mini-gráfico, medidor a la derecha.
                Column(horizontalAlignment = Alignment.End) {
                    ChipRelieve(nivel.etiqueta.uppercase(), color)
                    Spacer(Modifier.height(4.dp))
                    if (quote != null && quote.velas.size >= 2) {
                        MiniVelas(quote.velas)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnilloPuntuacion(alerta.puntuacion, color, 64)
                    Spacer(Modifier.height(4.dp))
                    BarraSegmentada22(
                        alerta.puntuacion / 100f, color, segmentos = 8
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "⌁ " + alerta.descripcion, color = TextoSuave,
                    fontSize = 12.sp, modifier = Modifier.weight(1f)
                )
                Text(
                    "◷ " + antigüedad(alerta.disparadaEn, System.currentTimeMillis()),
                    color = TextoSuave, fontSize = 12.sp
                )
            }
            val desglose = Desglose.decodificar(alerta.desglose)
            if (desglose.notas.isNotEmpty()) {
                Text(
                    desglose.notas.take(2).joinToString(" · "),
                    color = TextoSuave, fontSize = 11.sp
                )
            }
            Text(
                when {
                    seguimientos.isEmpty() -> "Sin seguimiento programado"
                    ultimo != null -> "Evolución ${etiquetaObjetivo(ultimo.minutosObjetivo)}: " +
                        (ultimo.variacionDesdeAlerta?.let { formatoVariacion(it) } ?: "sin dato") +
                        " · ${registrados.size}/${seguimientos.size} comprobaciones"
                    else -> "Seguimiento pendiente: ${seguimientos.size} comprobaciones programadas"
                } + " · Ver detalle y evidencias ›",
                color = Cian, fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BarraComponente(etiqueta: String, valor: Double, maximo: Double, color: Color) {
    Column {
        Row {
            Text(etiqueta, color = TextoSuave, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(
                "${String.format(Locale.US, "%.1f", valor)} / ${maximo.toInt()}",
                color = Texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.fillMaxWidth().height(8.dp)
                .clip(forma27Chica).background(Borde)
        ) {
            Box(
                Modifier.fillMaxWidth((valor / maximo).toFloat().coerceIn(0f, 1f))
                    .height(8.dp).clip(forma27Chica).background(color)
            )
        }
    }
}

