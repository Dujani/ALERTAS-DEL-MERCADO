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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ballenas integral fase 24 (imagen FASE 5 · BALLENAS): dos motores
// Monitoreo total + Inteligencia AI, panel de 8 proveedores con
// clave cifrada del usuario o PRÓXIMAMENTE rojo con motivo, y
// wallets observadas desde los movimientos reales. Sin scraping
// contra TOS ni endpoints inventados: un proveedor solo se consulta
// con su API oficial y la clave que Dujani guarde en su teléfono.

@Composable
fun PanelBallenasIntegral24(state: UiState, movimientos: List<MovimientoGrande>) {
    val context = LocalContext.current
    val unificados = remember(movimientos) {
        deduplicarMovimientos(movimientos.map { it.aUnificado() })
    }
    var proveedorAbierto by remember { mutableStateOf<String?>(null) }
    var claveNueva by remember { mutableStateOf("") }
    var refresco by remember { mutableStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Dos motores.
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MotorBallena24(
                Modifier.weight(1f), "◎ MONITOREO TOTAL",
                "${unificados.size} movimientos unificados · fuentes públicas reales",
                Cian
            )
            MotorBallena24(
                Modifier.weight(1f), "✦ INTELIGENCIA AI",
                "Clasificación 23 · confianza con evidencias · sin duplicados",
                Verde
            )
        }

        // Clasificación 23 presente en los datos reales de ahora.
        val clases = unificados.groupBy { it.clase }
            .entries.sortedByDescending { it.value.size }
        if (clases.isNotEmpty()) {
            Tarjeta {
                Text("Clasificación integral (23 categorías)",
                    color = Texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                clases.take(6).forEach { (clase, lista) ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Cian))
                        Spacer(Modifier.width(8.dp))
                        Text(clase.etiqueta, color = TextoSuave, fontSize = 12.sp,
                            modifier = Modifier.weight(1f), maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text("${lista.size}", color = Texto, fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(8.dp))
                        Text("conf. ${lista.maxOf { it.confianza }} %",
                            color = Verde, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Las categorías sin dato real no se rellenan: " +
                    "ETF/smart money/fría-caliente exigen proveedor o " +
                    "dirección conocida con fuente.",
                    color = TextoSuave, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }

        // Wallets observadas en movimientos reales.
        val wallets = (movimientos.mapNotNull { it.origen } +
            movimientos.mapNotNull { it.destino })
            .groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }.take(5)
        if (wallets.isNotEmpty()) {
            Tarjeta {
                Text("Wallets observadas", color = Texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                wallets.forEach { (direccion, veces) ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text("▣", color = Ambar, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(abreviarDireccion(direccion) ?: direccion,
                                color = Texto, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(etiquetaDireccion(direccion), color = TextoSuave,
                                fontSize = 10.5.sp)
                        }
                        Text("$veces mov.", color = Cian, fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Panel de proveedores.
        Tarjeta {
            Text("Proveedores ballenas / on-chain",
                color = Texto, fontWeight = FontWeight.Bold)
            Text("API oficial con tu clave cifrada en este teléfono " +
                "(AES-256-GCM + Keystore, nunca en código ni APK). " +
                "Sin clave: PRÓXIMAMENTE rojo y no se consulta nada. " +
                "Planes y precios verificados en docs/FASE-24.md.",
                color = TextoSuave, fontSize = 11.5.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(8.dp))
            PROVEEDORES_BALLENAS.forEach { proveedor ->
                val enmascarada = remember(proveedor.id, refresco) {
                    BovedaProveedores.enmascarada(context, proveedor.id)
                }
                val abierto = proveedorAbierto == proveedor.id
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.035f))
                        .border(1.dp,
                            (if (enmascarada != null) Verde else Cian).copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp))
                        .clickable {
                            proveedorAbierto = if (abierto) null else proveedor.id
                            claveNueva = ""
                        }
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape)
                            .background(if (enmascarada != null) Verde else Rojo))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proveedor.nombre, color = Texto, fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(proveedor.aporta, color = TextoSuave, fontSize = 11.sp,
                                lineHeight = 14.sp, maxLines = 2,
                                overflow = TextOverflow.Ellipsis)
                            if (enmascarada == null) {
                                Text("PRÓXIMAMENTE", color = Rojo, fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Text(proveedor.motivoProximamente,
                                    color = TextoSuave, fontSize = 10.5.sp)
                            } else {
                                Text("Clave guardada $enmascarada · cifrada en el dispositivo",
                                    color = Verde, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(if (abierto) "▾" else "›", color = TextoSuave, fontSize = 16.sp)
                    }
                    if (abierto) {
                        Spacer(Modifier.height(8.dp))
                        Text("Docs oficiales: ${proveedor.docsUrl}",
                            color = Cian, fontSize = 11.sp)
                        Text(proveedor.plan, color = TextoSuave, fontSize = 11.sp,
                            lineHeight = 15.sp)
                        if (proveedor.estado == EstadoProveedor.CON_CLAVE_USUARIO) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = claveNueva,
                                onValueChange = { claveNueva = it },
                                label = { Text("Tu clave API de ${proveedor.nombre}") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ChipBallena24("Guardar cifrada", Verde) {
                                    if (claveNueva.isNotBlank()) {
                                        BovedaProveedores.guardar(
                                            context, proveedor.id, claveNueva)
                                        claveNueva = ""
                                        refresco++
                                    }
                                }
                                if (enmascarada != null) {
                                    ChipBallena24("Borrar clave", Rojo) {
                                        BovedaProveedores.borrar(context, proveedor.id)
                                        refresco++
                                    }
                                }
                            }
                            Text("La clave no sale del teléfono salvo en la " +
                                "petición oficial al proveedor cuando el " +
                                "conector se active; nunca va en logs.",
                                color = TextoSuave, fontSize = 10.5.sp,
                                lineHeight = 14.sp)
                        } else {
                            Text("Sin API pública oficial verificada para este " +
                                "uso: no se hace scraping contra sus términos.",
                                color = Ambar, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }

        // Interpretación prudente de la imagen.
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(Ambar.copy(alpha = 0.08f))
                .border(1.dp, Ambar.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row {
                Text("⚠", color = Ambar, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Interpretación prudente: no confirma intención",
                        color = Texto, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Un movimiento grande no implica compra o venta futura. " +
                        "Úsalo como contexto, no como orden.",
                        color = TextoSuave, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun MotorBallena24(modifier: Modifier, titulo: String, detalle: String, color: Color) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(
                color.copy(alpha = 0.16f), Color(0xFF03141F))))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(11.dp)
    ) {
        Text(titulo, color = color, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detalle, color = TextoSuave, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun ChipBallena24(texto: String, color: Color, alTocar: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(50))
            .clickable { alTocar() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(texto, color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}
