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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 13: patrón completo del ejemplo (Ejemplo.zip: tokens.css +
// components.css + app.js + charts.js) aplicado a TODAS las pantallas
// y referencias ia.zip, no solo a Inicio como en la fase 12. Cada
// componente cita su selector CSS; los datos siguen siendo reales.

/** Variantes .stmt del ejemplo por tipo de actor. */
enum class VarianteDeclaracion { PRES, CEO, EMP, BANK, RUMOR, NEUTRA }

fun varianteDeclaracion(actor: TipoActor): VarianteDeclaracion = when (actor) {
    TipoActor.PRESIDENTE_GOBIERNO -> VarianteDeclaracion.PRES
    TipoActor.CEO_EMPRESARIO -> VarianteDeclaracion.CEO
    TipoActor.EMPRESA -> VarianteDeclaracion.EMP
    TipoActor.BANCO_CENTRAL, TipoActor.REGULADOR -> VarianteDeclaracion.BANK
    TipoActor.RUMOR -> VarianteDeclaracion.RUMOR
    TipoActor.ANALISTA, TipoActor.MEDIO -> VarianteDeclaracion.NEUTRA
}

fun acentoDeclaracion(v: VarianteDeclaracion): Color = when (v) {
    VarianteDeclaracion.PRES -> MotorDiseno.azul
    VarianteDeclaracion.CEO -> MotorDiseno.violeta
    VarianteDeclaracion.EMP -> MotorDiseno.cian
    VarianteDeclaracion.BANK -> MotorDiseno.ambar
    VarianteDeclaracion.RUMOR -> MotorDiseno.rojo
    VarianteDeclaracion.NEUTRA -> MotorDiseno.cianSuave
}

/** Variantes .wcard del ejemplo por tipo de movimiento. */
enum class VarianteBallena { BUY, SELL, XFER, EXCH, NEUTRA }

fun varianteBallena(tipo: TipoMovimiento): VarianteBallena = when (tipo) {
    TipoMovimiento.COMPRA_GRANDE -> VarianteBallena.BUY
    TipoMovimiento.VENTA_GRANDE -> VarianteBallena.SELL
    TipoMovimiento.TRANSFERENCIA -> VarianteBallena.XFER
    TipoMovimiento.HACIA_EXCHANGE, TipoMovimiento.DESDE_EXCHANGE ->
        VarianteBallena.EXCH
    TipoMovimiento.DESEQUILIBRIO, TipoMovimiento.INSIDER,
    TipoMovimiento.VOLUMEN_INUSUAL -> VarianteBallena.NEUTRA
}

fun acentoBallena(v: VarianteBallena): Color = when (v) {
    VarianteBallena.BUY -> MotorDiseno.verde
    VarianteBallena.SELL -> MotorDiseno.rojo
    VarianteBallena.XFER -> MotorDiseno.azul
    VarianteBallena.EXCH -> MotorDiseno.violeta
    VarianteBallena.NEUTRA -> MotorDiseno.cian
}

/** .card del ejemplo: radio 14, fondo tarjeta 86 %, borde cian 34 %, glow. */
@Composable
fun TarjetaEjemplo(
    modifier: Modifier = Modifier,
    acento: Color = MotorDiseno.cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    val forma = RoundedCornerShape(MotorDiseno.radioTarjeta)
    var m = modifier.fillMaxWidth()
        .shadow(10.dp, forma, ambientColor = acento, spotColor = acento)
        .clip(forma)
        .background(
            Brush.linearGradient(
                listOf(
                    acento.copy(alpha = 0.14f),
                    MotorDiseno.tarjeta.copy(alpha = 0.86f),
                    MotorDiseno.cristalOscuro
                )
            )
        )
        .border(1.dp, acento.copy(alpha = 0.55f), forma)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) { Column(Modifier.padding(12.dp)) { contenido() } }
}

/** .h-title + .h-sub + .underline-cyan del ejemplo. */
@Composable
fun TituloSeccionEjemplo(titulo: String, subtitulo: String = "") {
    Column {
        Text(
            titulo.uppercase(), color = MotorDiseno.texto,
            fontWeight = FontWeight.Bold, fontSize = 24.sp,
            letterSpacing = 0.5.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            Modifier.width(72.dp).height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MotorDiseno.cian, MotorDiseno.transparente)
                    )
                )
        )
        if (subtitulo.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitulo.uppercase(), color = MotorDiseno.cian,
                fontWeight = FontWeight.Medium, fontSize = 13.sp,
                letterSpacing = 0.5.sp, maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** .live del ejemplo: píldora verde con punto luminoso. */
@Composable
fun EnVivoEjemplo(texto: String = "EN VIVO", activo: Boolean = true) {
    val color = if (activo) MotorDiseno.verde else MotorDiseno.ambar
    Row(
        Modifier.height(27.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(8.dp).clip(CircleShape).background(color)
                .shadow(4.dp, CircleShape, spotColor = color)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            texto, color = color, fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp
        )
    }
}

/** .tag del ejemplo, con variante destacada .hl. */
@Composable
fun TagEjemplo(texto: String, destacado: Boolean = false) {
    val borde = if (destacado) MotorDiseno.ambar else MotorDiseno.chipBorde
    Box(
        Modifier.height(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (destacado) MotorDiseno.ambar.copy(alpha = 0.16f)
                else MotorDiseno.tarjeta2.copy(alpha = 0.7f)
            )
            .border(1.dp, borde, RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto,
            color = if (destacado) MotorDiseno.amarillo else MotorDiseno.texto2,
            fontSize = 12.sp, maxLines = 1
        )
    }
}

/** .chip del ejemplo: normal, .active, .green, .red y .sm. */
@Composable
fun ChipEjemplo(
    texto: String, elegido: Boolean = false,
    acento: Color = MotorDiseno.cian, alPulsar: () -> Unit
) {
    val forma = RoundedCornerShape(11.dp)
    Box(
        Modifier.height(34.dp)
            .shadow(
                if (elegido) 8.dp else 0.dp, forma,
                ambientColor = acento, spotColor = acento
            )
            .clip(forma)
            .background(
                Brush.verticalGradient(
                    if (elegido) listOf(
                        acento.copy(alpha = 0.32f), MotorDiseno.cristalOscuro
                    ) else listOf(
                        MotorDiseno.cristalClaro, MotorDiseno.cristalOscuro
                    )
                )
            )
            .border(
                1.dp,
                if (elegido) acento else MotorDiseno.chipBorde, forma
            )
            .clickable { alPulsar() }
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto,
            color = if (elegido) MotorDiseno.texto else MotorDiseno.texto2,
            fontSize = 13.sp, maxLines = 1,
            fontWeight = if (elegido) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** .icon-btn del ejemplo, con punto .dot opcional. */
@Composable
fun BotonIconoEjemplo(
    simbolo: String, descripcion: String, punto: Boolean = false,
    alPulsar: () -> Unit
) {
    Box(
        Modifier.size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(MotorDiseno.cristalClaro, MotorDiseno.cristalOscuro)
                )
            )
            .border(1.dp, MotorDiseno.chipBorde, RoundedCornerShape(12.dp))
            .clickable { alPulsar() },
        contentAlignment = Alignment.Center
    ) {
        Text(simbolo, color = MotorDiseno.texto2, fontSize = 17.sp)
        if (punto) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(5.dp)
                    .size(8.dp).clip(CircleShape).background(MotorDiseno.rojo)
            )
        }
    }
}

/** .note del ejemplo: aviso con icono y texto. */
@Composable
fun NotaEjemplo(texto: String) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MotorDiseno.tarjeta.copy(alpha = 0.86f))
            .border(
                1.dp, MotorDiseno.cian.copy(alpha = 0.34f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("ⓘ", color = MotorDiseno.cianSuave, fontSize = 16.sp)
        Spacer(Modifier.width(9.dp))
        Text(texto, color = MotorDiseno.texto2, fontSize = 12.sp)
    }
}

/** .concept del ejemplo: «CONCEPTO FIEL · DATOS REALES». */
@Composable
fun ConceptoEjemplo(texto: String = "CONCEPTO FIEL · DATOS REALES") {
    Row(
        Modifier.height(26.dp)
            .clip(RoundedCornerShape(MotorDiseno.radioChip))
            .background(MotorDiseno.cristalOscuro.copy(alpha = 0.8f))
            .border(1.dp, MotorDiseno.chipBorde, RoundedCornerShape(MotorDiseno.radioChip))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("◆", color = MotorDiseno.cian, fontSize = 12.sp)
        Spacer(Modifier.width(7.dp))
        Text(
            texto, color = MotorDiseno.texto2, fontSize = 11.sp,
            letterSpacing = 0.4.sp, maxLines = 1
        )
    }
}

/**
 * .stmt del ejemplo: tarjeta de declaración por variante de actor,
 * con rol, impacto, cita, fuente, tags y reacción medida real.
 */
@Composable
fun TarjetaDeclaracionEjemplo(
    rol: String, impacto: String, cita: String, fuente: String,
    tags: List<String>, reaccion: String, variante: VarianteDeclaracion,
    alTocar: () -> Unit
) {
    val acento = acentoDeclaracion(variante)
    TarjetaEjemplo(acento = acento, alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.clip(RoundedCornerShape(5.dp))
                    .background(acento.copy(alpha = 0.35f))
                    .border(1.dp, acento, RoundedCornerShape(5.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    rol.uppercase(), color = MotorDiseno.texto,
                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp, maxLines = 1
                )
            }
            Spacer(Modifier.weight(1f))
            if (variante == VarianteDeclaracion.RUMOR) {
                Text("⚠", color = MotorDiseno.rojo, fontSize = 17.sp)
                Spacer(Modifier.width(6.dp))
            }
            Text(impacto, color = MotorDiseno.texto, fontSize = 14.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "“$cita”", color = MotorDiseno.texto, fontSize = 13.sp,
            lineHeight = 17.sp, maxLines = 3, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(7.dp))
        Text(
            fuente, color = MotorDiseno.texto2, fontSize = 12.sp,
            lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        if (tags.isNotEmpty() || reaccion.isNotEmpty()) {
            Spacer(Modifier.height(5.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tags.take(3).forEachIndexed { i, tag ->
                    TagEjemplo(tag, destacado = i == 0)
                }
                Spacer(Modifier.weight(1f))
                if (reaccion.isNotEmpty()) {
                    Text(reaccion, color = MotorDiseno.texto2, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * .wcard del ejemplo: tarjeta de ballena por variante, con icono,
 * título, subtítulo, importe grande, hora y variación real.
 */
@Composable
fun TarjetaBallenaEjemplo(
    titulo: String, subtitulo: String, importe: String, cuando: String,
    variacion: String, variante: VarianteBallena, alTocar: () -> Unit
) {
    val acento = acentoBallena(variante)
    TarjetaEjemplo(acento = acento, alTocar = alTocar) {
        Row {
            Box(
                Modifier.size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MotorDiseno.cristalOscuro.copy(alpha = 0.8f))
                    .border(
                        1.dp, acento.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when (variante) {
                        VarianteBallena.BUY -> "↗"
                        VarianteBallena.SELL -> "↘"
                        VarianteBallena.XFER -> "⇄"
                        VarianteBallena.EXCH -> "🏦"
                        VarianteBallena.NEUTRA -> "🐋"
                    },
                    color = acento, fontSize = 24.sp
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    titulo.uppercase(), color = acento, fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitulo, color = MotorDiseno.texto, fontSize = 13.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    importe, color = MotorDiseno.texto, fontSize = 24.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        cuando, color = MotorDiseno.texto2, fontSize = 12.sp,
                        modifier = Modifier.weight(1f), maxLines = 1
                    )
                    if (variacion.isNotEmpty()) {
                        Text(
                            variacion, color = acento, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/** .interp del ejemplo: interpretación prudente con aviso. */
@Composable
fun InterpretacionEjemplo(
    titulo: String, flujo: String, texto: String, aviso: String
) {
    TarjetaEjemplo(acento = MotorDiseno.cian.copy(alpha = 0.7f)) {
        Row {
            Text("🛡", color = MotorDiseno.texto2, fontSize = 28.sp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    titulo, color = MotorDiseno.texto, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp
                )
                if (flujo.isNotEmpty()) {
                    Text(flujo, color = MotorDiseno.texto, fontSize = 13.sp)
                }
                Text(
                    texto, color = MotorDiseno.texto2, fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("⚠", color = MotorDiseno.ambar, fontSize = 15.sp)
            Spacer(Modifier.width(9.dp))
            Text(aviso, color = MotorDiseno.texto2, fontSize = 12.sp)
        }
    }
}
