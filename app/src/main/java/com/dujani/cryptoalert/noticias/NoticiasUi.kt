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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

fun colorEstado(estado: EstadoVerificacion): Color = when (estado) {
    EstadoVerificacion.CONFIRMADA -> Verde
    EstadoVerificacion.PARCIAL -> Cian
    EstadoVerificacion.EN_DESARROLLO -> Ambar
    EstadoVerificacion.NO_VERIFICADA -> TextoSuave
    EstadoVerificacion.DESMENTIDA -> Rojo
}

@Composable
private fun ChipFiltro(texto: String, elegido: Boolean, alPulsar: () -> Unit) {
    Chip27(texto, Cian, elegido = elegido, alTocar = alPulsar)  // Fase 27
}

/** Reacción medida del primer activo enlazado con serie en caché. */
fun reaccionDeExpediente(state: UiState, e: Expediente): Double? {
    val noticiaEn = e.items.minOfOrNull {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    } ?: return null
    for (assetId in e.activos) {
        val velas = state.quotes[assetId]?.velas ?: continue
        if (velas.size < 2) continue
        val serie = velas.map { PuntoGrafico(it.tiempoEn, it.cierre) }
        reaccionPrecio(serie, noticiaEn)?.let { return it }
    }
    return null
}

@Composable
private fun TarjetaExpediente(
    expediente: Expediente, state: UiState, indice: Int = 0,
    alPulsar: () -> Unit
) {
    // Fase 32 densidad (lámina fase03): icono hexagonal, ACONTECI-
    // MIENTO + estado, hora a la derecha, titular, resumen, tags y
    // fila dividida gráfico real | caja de fuentes, con pie
    // expediente/Ver expediente. Datos anteriores conservados:
    // quién declara, primaria, traducción y reacción medida van en
    // la caja de fuentes y el pie, sin filas extra.
    val reaccion = reaccionDeExpediente(state, expediente)
    val simbolo = expediente.activos.firstOrNull()?.let { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo
    } ?: ""
    val velas = expediente.activos.firstOrNull()
        ?.let { state.quotes[it]?.velas }
    val colorEstadoExp = colorEstado(expediente.estado)
    val hora = if (expediente.ultimaPublicacionEn > 0) {
        antigüedad(
            expediente.ultimaPublicacionEn, System.currentTimeMillis()
        )
    } else ""
    val detalleFuente = listOfNotNull(
        expediente.clasificacion.quien?.let { "Declara: $it" },
        expediente.items.firstOrNull { it.estaTraducido }
            ?.let { marcaTraduccion(it.idiomaDetectado) },
        if (expediente.items.any {
                it.estadoTraduccion == "SIN_TRADUCIR"
            }) "sin traducir · ver motivo en el expediente" else null
    ).joinToString(" · ")
    val tags = (expediente.activos.map { id ->
        ACTIVOS.firstOrNull { it.id == id }?.simbolo ?: id.uppercase()
    } + expediente.categorias).take(3)
    TarjetaDensa32(
        Modifier.fillMaxWidth(), acento = colorEstadoExp, alTocar = alPulsar
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoHex32(
                simbolo.ifBlank {
                    expediente.clasificacion.actor.etiqueta.take(2)
                },
                colorEstadoExp, 38
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "ACONTECIMIENTO " +
                            (indice + 1).toString().padStart(2, '0'),
                        color = Cian, fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp, maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Tag32(
                        "● " + expediente.estado.etiqueta.uppercase(),
                        colorEstadoExp, destacada = true
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        expediente.titulo, color = Texto, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 17.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (hora.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "◷ $hora", color = TextoSuave, fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
                expediente.items.firstOrNull()?.resumenMostrado
                    ?.takeIf { it.isNotBlank() }?.let { resumen ->
                        Text(
                            resumen, color = TextoSuave, fontSize = 11.5.sp,
                            lineHeight = 14.sp, maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        tags.forEachIndexed { i, tag ->
                            Tag32(tag, if (i == 0) Ambar else Cian, i == 0)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(Modifier.weight(1.05f)) {
                if (velas != null && velas.size >= 2) {
                    VelasDensas32(velas)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            simbolo, color = TextoSuave, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (reaccion != null) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                formatoVariacion(reaccion),
                                color = if (reaccion >= 0) Verde else Rojo,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Tag32("1H", Cian)
                    }
                } else if (reaccion != null) {
                    Text(
                        formatoVariacion(reaccion) +
                            " coincidió con esa reacción" +
                            if (simbolo.isNotEmpty()) " en $simbolo" else "",
                        color = if (reaccion >= 0) Verde else Rojo,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Cian.copy(alpha = 0.06f))
                    .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    expediente.fuentes.joinToString(" → ")
                        .ifBlank { "Sin fuente identificada" },
                    color = Texto, fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        expediente.fuentes.size > 1 ->
                            "✓ ${expediente.fuentes.size} fuentes" +
                                if (expediente.hayPrimaria) {
                                    " · primaria oficial"
                                } else ""
                        expediente.fuentes.size == 1 ->
                            "1 fuente" +
                                if (expediente.hayPrimaria) {
                                    " · primaria oficial"
                                } else " · sin confirmar"
                        else -> "Sin confirmación"
                    },
                    color = if (expediente.fuentes.size > 1) Verde
                    else TextoSuave,
                    fontSize = 10.5.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (detalleFuente.isNotBlank()) {
                    Text(
                        detalleFuente, color = TextoSuave, fontSize = 10.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "🛡 Expediente · ${expediente.fuentes.size}/" +
                    "${expediente.items.size} fuentes · " +
                    expediente.clasificacion.actor.etiqueta,
                color = TextoSuave, fontSize = 10.5.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Ver expediente ›", color = Cian, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, maxLines = 1
            )
        }
    }
}

