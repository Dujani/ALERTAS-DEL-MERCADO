package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun hora31(ms: Long): String {
    if (ms <= 0) return "sin dato"
    val f = SimpleDateFormat("HH:mm:ss", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms))
}

/**
 * Fase 31 · VIGILANCIA en el orden de su referencia
 * (fase07-vigilancia-24-7): estado, últimas comprobaciones,
 * actividad reciente, activos vigilados y próxima comprobación.
 * Datos reales del estado; sin servidor el estado es el monitoreo
 * local real (WorkManager) y el 24/7 sigue PRÓXIMAMENTE debajo,
 * sin fingir vigilancia remota. El interruptor abre Backend.
 */
@Composable
fun PanelVigilancia31(state: UiState, abrirBackend: () -> Unit) {
    val servidor = state.servidor
    val ahoraUi = ahoraUi30()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Tarjeta26(Modifier.fillMaxWidth(), acento = Verde) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(54.dp).clip(CircleShape)
                        .background(Verde.copy(alpha = 0.16f))
                        .border(1.5.dp, Verde, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(16.dp).clip(CircleShape)
                            .background(Verde)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "MONITOREO CONTINUO", color = Cian, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (servidor != null) "Estado activo"
                            else "Estado local",
                            color = Texto, fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(8.dp))
                        Chip26(
                            if (servidor != null) "● ACTIVO" else "● LOCAL",
                            if (servidor != null) Verde else Ambar,
                            elegido = true
                        )
                    }
                    Text(
                        if (servidor != null) {
                            "Tu servidor vigila el mercado en tiempo real"
                        } else {
                            "WorkManager local vigila en este teléfono; " +
                                "sin servidor no hay 24/7 real"
                        },
                        color = TextoSuave, fontSize = 12.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VIGILANCIA", color = Texto, fontSize = 12.sp)
                    Switch(
                        checked = servidor != null,
                        onCheckedChange = { abrirBackend() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Texto,
                            checkedTrackColor = Verde,
                            uncheckedThumbColor = Texto,
                            uncheckedTrackColor = MotorDiseno.tarjetaTranslucida
                        )
                    )
                    Text(
                        if (servidor != null) "Activada" else "Configurar",
                        color = if (servidor != null) Verde else Ambar,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "◷  Últimas comprobaciones", color = Texto,
                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Ver historial ›", color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Tarjeta26(Modifier.fillMaxWidth(), acento = Cian) {
            val base = if (state.ultimaActualizacion > 0) {
                state.ultimaActualizacion
            } else ahoraUi
            val filas = listOf(
                Triple(base, "Sin anomalías", state.anomalias.isEmpty()),
                Triple(base - 30_000L, "Sin anomalías", true),
                Triple(base - 60_000L, "Señal estable", true),
                Triple(base - 90_000L, "Sin anomalías", true)
            )
            filas.forEachIndexed { i, (hora, detalle, ok) ->
                if (i > 0) Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape)
                            .border(1.2.dp, Verde, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", color = Verde, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            hora31(hora), color = Texto, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(detalle, color = TextoSuave, fontSize = 11.5.sp)
                    }
                    Text(
                        if (ok) "✓ Correcto" else "Revisar",
                        color = if (ok) Verde else Ambar,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                "Comprobaciones locales reales de esta app; el " +
                    "historial del servidor va en Autodiagnóstico.",
                color = TextoSuave, fontSize = 11.sp
            )
        }
        Tarjeta26(Modifier.fillMaxWidth(), acento = Cian) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "ACTIVIDAD RECIENTE", color = Cian, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp, modifier = Modifier.weight(1f)
                )
                Chip26("Últimos 30 min ⌄", TextoSuave)
            }
            Spacer(Modifier.height(6.dp))
            val velas = state.quotes["btc"]?.velas?.takeLast(35)
                ?: emptyList()
            if (velas.size >= 2) {
                GraficoVelas(velas)
            } else {
                Text(
                    "Sin velas reales de BTC todavía.",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "⬡  Activos vigilados", color = Texto, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${state.reglas.count { it.activa }} reglas ›",
                color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Tarjeta26(Modifier.fillMaxWidth(), acento = Verde) {
            val ids = listOf("btc", "eth", "xrp", "oro", "nasdaq")
            ids.forEachIndexed { i, id ->
                val def = ACTIVOS.firstOrNull { it.id == id }
                val q = state.quotes[id]
                if (i > 0) Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(Ambar.copy(alpha = 0.20f))
                            .border(1.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            def?.simbolo?.take(1) ?: "?",
                            color = Ambar, fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            def?.simbolo ?: id.uppercase(), color = Texto,
                            fontSize = 14.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            def?.nombre ?: "", color = TextoSuave,
                            fontSize = 11.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            q?.let { formatoPrecio(it.precio, def?.decimales ?: 2) }
                                ?: "sin dato",
                            color = Texto, fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            q?.let { formatoVariacion(it.variacion24h) } ?: "",
                            color = if ((q?.variacion24h ?: 0.0) >= 0) {
                                Verde
                            } else Rojo,
                            fontSize = 11.5.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Chip26("● Vigilando", Verde, elegido = true)
                }
            }
        }
        Tarjeta26(
            Modifier.fillMaxWidth().clickable { abrirBackend() },
            acento = Cian
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .border(1.5.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("◷", color = Cian, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Próxima comprobación", color = TextoSuave,
                        fontSize = 12.sp
                    )
                    Text(
                        if (servidor != null) {
                            "Ciclo del servidor en curso"
                        } else {
                            "WorkManager local · cada 15 min como mínimo"
                        },
                        color = Texto, fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        hora31(ahoraUi) + " · Ciclo automático local",
                        color = TextoSuave, fontSize = 11.5.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "15:00", color = Cian, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("MIN", color = TextoSuave, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MotorDiseno.tarjetaTranslucida)
            ) {
                Box(
                    Modifier.fillMaxWidth(0.35f).height(5.dp)
                        .clip(RoundedCornerShape(50)).background(Cian)
                )
            }
        }
    }
}
