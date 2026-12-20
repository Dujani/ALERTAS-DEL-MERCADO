package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 39: 8 apartados faltantes conforme a sus imágenes
// (files/imagenes-apartados-faltantes/01-08), elemento por elemento:
// barra numerada con chip, héroe, filas en su orden, botón principal
// y PRÓXIMAMENTE rojo donde no hay capacidad real. Datos reales
// donde existen; nada de cifras de ejemplo de las imágenes.
private val CianA = Color(0xFF22C8EE)
private val VerdeA = Color(0xFF22F05E)
private val RojoA = Color(0xFFFF2E35)
private val AmbarA = Color(0xFFFFC400)

val APARTADOS_FASE39 = listOf(
    "01-proveedores-ballenas", "02-vigilancia-backend", "03-push-fcm",
    "04-ia-nube", "05-flujo-billeteras-etf", "06-regiones-sentimiento",
    "07-calendario-banxico-bls-inegi", "08-marca-botones-extra"
)

@Composable
private fun PanelApartado39(
    numero: String, titulo: String, subtitulo: String, chip: String,
    heroe: String, heroeTexto: String, contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().shadow(16.dp, forma, spotColor = CianA.copy(alpha = .5f))
            .clip(forma)
            .background(Brush.linearGradient(
                listOf(Color(0xF20A2438), Color(0xF204101F), Color(0xF200060F)),
                start = Offset(0f, 0f), end = Offset(900f, 900f)))
            .border(1.2.dp, Brush.linearGradient(listOf(CianA, VerdeA.copy(alpha = .7f), CianA.copy(alpha = .3f))), forma)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFF0A2438))
                .border(1.2.dp, CianA, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                Text(numero, color = CianA, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, color = Texto, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text(subtitulo, color = TextoSuave, fontSize = 11.sp, maxLines = 1)
            }
            Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF06281A))
                .border(1.2.dp, VerdeA, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 4.dp)) {
                Text("● $chip", color = VerdeA, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
        Box(Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(11.dp))
            .background(Brush.radialGradient(listOf(Color(0xFF0E3A55), Color(0xFF04101F), Color(0xFF00060F))))
            .border(1.dp, CianA.copy(alpha = .55f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(heroe, color = CianA, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text(heroeTexto, color = TextoSuave, fontSize = 11.sp, maxLines = 1)
            }
        }
        contenido()
    }
}

@Composable
private fun Fila39(
    icono: String, nombre: String, detalle: String,
    derecha: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(Color(0xFF04101F))
        .border(1.dp, CianA.copy(alpha = .35f), RoundedCornerShape(11.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF16405E), Color(0xFF04101F))))
            .border(1.dp, CianA.copy(alpha = .6f), CircleShape), contentAlignment = Alignment.Center) {
            Text(icono, color = CianA, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(nombre, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(detalle, color = TextoSuave, fontSize = 11.sp, maxLines = 1)
        }
        derecha()
    }
}

@Composable
private fun ProximamenteRojo39() {
    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF2A0608))
        .border(1.4.dp, RojoA, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) {
        Text("PRÓXIMAMENTE", color = RojoA, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun BotonPrincipal39(texto: String, alPulsar: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(46.dp)
        .shadow(12.dp, RoundedCornerShape(11.dp), spotColor = CianA)
        .clip(RoundedCornerShape(11.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF0E7FB8), Color(0xFF22C8EE), Color(0xFF0E7FB8))))
        .border(1.2.dp, CianA, RoundedCornerShape(11.dp)).clickable { alPulsar() },
        contentAlignment = Alignment.Center) {
        Text(texto, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun Interruptor39(activo: Boolean, alCambiar: (Boolean) -> Unit) {
    Switch(activo, alCambiar, colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0E9FD8),
        uncheckedThumbColor = Color.White, uncheckedTrackColor = Color(0xFF14324A)))
}

@Composable
fun ApartadosFaltantes39(state: UiState, irA: (Seccion) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 01 Proveedores Ballenas
        PanelApartado39("01", "PROVEEDORES BALLENAS", "Claves y conexión de datos on-chain",
            "CONFIGURACIÓN", "🐋", "MONITOREO ON-CHAIN · Detecta movimientos de billeteras grandes") {
            listOf(
                Triple("A", "Arkham", "Etiquetas de billeteras"),
                Triple("N", "Nansen", "Dinero inteligente"),
                Triple("🐋", "Whale Alert", "Movimientos grandes")
            ).forEach { (icono, nombre, detalle) ->
                Fila39(icono, nombre, detalle) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("● Sin clave", color = TextoSuave, fontSize = 10.sp)
                        Text("🔗 Conectar", color = CianA, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { irA(Seccion.FLUJOS) }.padding(4.dp))
                    }
                }
            }
            Fila39("G", "Glassnode", "Métricas on-chain") { ProximamenteRojo39() }
            Fila39("🔑", "Clave API", "Pega la clave del proveedor seleccionado") {
                Text("••••••••••", color = TextoSuave, fontSize = 13.sp)
            }
            BotonPrincipal39("🛡 Guardar y probar conexión") { irA(Seccion.FLUJOS) }
            Text("🛡 Tu clave se guarda solo en tu teléfono", color = TextoSuave, fontSize = 11.sp)
        }
        // 02 Vigilancia 24/7 backend
        PanelApartado39("02", "VIGILANCIA 24/7", "Backend siempre activo", "EN VIVO",
            "24/7", if (state.servidor != null) "Servidor conectado" else "Sin servidor conectado") {
            Fila39("🔌", "ESTADO ACTUAL",
                if (state.servidor != null) "Servidor conectado" else "Sin servidor conectado") {
                Text(if (state.servidor != null) "● CONECTADO" else "● SIN CONEXIÓN",
                    color = if (state.servidor != null) VerdeA else RojoA,
                    fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Fila39("🏠", "En casa", "Tu equipo como servidor · Requiere equipo encendido") {
                Text("◉", color = CianA, fontSize = 20.sp)
            }
            Fila39("☁", "Rentado", "Servidor en la nube · Requiere contratar servidor") {
                Text("○", color = TextoSuave, fontSize = 20.sp)
            }
            Fila39("📱", "Sin servidor", "Solo con la app abierta") { ProximamenteRojo39() }
            Text("⚠ Sin servidor no hay vigilancia 24/7 real", color = RojoA, fontSize = 11.sp)
            Fila39("🖥", "Estado del backend",
                if (state.servidor != null) "Conectado" else "Desconectado") {
                Text("●", color = if (state.servidor != null) VerdeA else RojoA, fontSize = 14.sp)
            }
            BotonPrincipal39("🖥 Configurar servidor  ›") { irA(Seccion.VIGILANCIA) }
            BotonPrincipal39("〰 Probar conexión") { irA(Seccion.VIGILANCIA) }
        }
        // 03 Push FCM
        PanelApartado39("03", "PUSH FCM", "Notificaciones Firebase Cloud Messaging", "EN VIVO",
            "🔔", "Alerta de precio · BTC — Señal detectada por el radar") {
            Fila39("🛡", "FCM preparado", "Requiere tu proyecto Firebase y servidor") {
                if (state.fcmTokenRegistrado)
                    Text("● REGISTRADO", color = VerdeA, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                else ProximamenteRojo39()
            }
            var precio by remember { mutableStateOf(true) }
            var ballenas by remember { mutableStateOf(true) }
            var noticias by remember { mutableStateOf(false) }
            var resumen by remember { mutableStateOf(true) }
            Fila39("🏷", "Alertas de precio", "BTC, ETH y activos seguidos") { Interruptor39(precio) { precio = it } }
            Fila39("🐋", "Movimientos de ballenas", "Grandes transferencias en exchange") { Interruptor39(ballenas) { ballenas = it } }
            Fila39("📰", "Noticias que mueven el mercado", "Análisis y eventos relevantes") { Interruptor39(noticias) { noticias = it } }
            Fila39("🗓", "Resumen diario", "Recibe cada mañana a las 08:00") { Interruptor39(resumen) { resumen = it } }
            Fila39("🔔", "Permiso de notificaciones", "Estado en tu teléfono") {
                Text("◷ Pendiente", color = AmbarA, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Fila39("🔑", "Token del dispositivo", "Nunca se muestra completo") {
                Text("Oculto 👁", color = TextoSuave, fontSize = 12.sp)
            }
            BotonPrincipal39("🔔 Probar notificación") { irA(Seccion.VIGILANCIA) }
            Text("ⓘ La prueba real llega solo con FCM configurado", color = TextoSuave, fontSize = 11.sp)
        }
        // 04 IA en la nube
        PanelApartado39("04", "IA EN LA NUBE", "Análisis con tu proveedor y tu clave",
            "CONFIGURACIÓN", "☁", "IA EN LA NUBE · Tu análisis, con tu clave") {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("📱 Local", "☁ Nube", "✦ Automático").forEachIndexed { i, t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(50))
                        .background(if (i == 1) Color(0xFF0E3A55) else Color(0xFF04101F))
                        .border(1.2.dp, if (i == 1) CianA else CianA.copy(alpha = .35f), RoundedCornerShape(50))
                        .clickable { irA(Seccion.IA) }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center) {
                        Text(t, color = if (i == 1) CianA else TextoSuave, fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Fila39("🖥", "Proveedor", "Elegir proveedor") { Text("›", color = CianA, fontSize = 20.sp) }
            Fila39("🤖", "Modelo", "Elegir modelo") { Text("›", color = CianA, fontSize = 20.sp) }
            Fila39("🔑", "Clave API", if (state.iaHayClave) state.iaClaveEnmascarada else "••••••••••") {
                Text(if (state.iaHayClave) "● Con clave" else "● Sin clave",
                    color = if (state.iaHayClave) VerdeA else AmbarA,
                    fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Fila39("📊", "Uso y coste", "Según tu proveedor") { Text("›", color = CianA, fontSize = 20.sp) }
            Fila39("🖥", "Servidor IA propio", "Próximamente disponible") { ProximamenteRojo39() }
            var contexto by remember { mutableStateOf(true) }
            Fila39("🛡", "Enviar solo el contexto necesario", "Nada se envía sin tu clave y tu permiso") {
                Interruptor39(contexto) { contexto = it }
            }
            BotonPrincipal39("☁ Guardar y probar IA") { irA(Seccion.IA) }
        }
        // 05 Flujo billeteras y ETF
        PanelApartado39("05", "FLUJO BILLETERAS Y ETF", "Entradas y salidas de capital en tiempo real",
            "EN VIVO", "👛", "FLUJO NETO · Esperando fuente verificada") {
            Fila39("↘", "Entradas ETF", "Últimas 24h") { Text("Sin dato", color = TextoSuave, fontSize = 12.sp) }
            Fila39("↗", "Salidas ETF", "Últimas 24h") { Text("Sin dato", color = TextoSuave, fontSize = 12.sp) }
            Fila39("🐋", "Billeteras ballena", "Acumulación neta") { Text("Sin dato", color = TextoSuave, fontSize = 12.sp) }
            Fila39("⇄", "Exchanges", "Saldo neto") { Text("Sin dato", color = TextoSuave, fontSize = 12.sp) }
            Fila39("₿", "Flujo neto ETF BTC", "Spot BTC · USA") { ProximamenteRojo39() }
            Fila39("◆", "Flujo neto ETF ETH", "Spot ETH · USA") { ProximamenteRojo39() }
            Fila39("🐋", "Movimientos de ballenas", "Carteras > 1.000 BTC") {
                Text("Ver ›", color = CianA, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clickable { irA(Seccion.FLUJOS) }.padding(4.dp))
            }
            Fila39("⇄", "Saldo en exchanges", "BTC + ETH · Principales") { ProximamenteRojo39() }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("🔍 Ver detalle", "🔔 Alertas de flujo", "◷ Historial").forEach { t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(Color(0xFF04101F))
                        .border(1.2.dp, VerdeA.copy(alpha = .7f), RoundedCornerShape(11.dp))
                        .clickable { irA(Seccion.FLUJOS) }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center) {
                        Text(t, color = CianA, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }
            BannerProximamente("Flujo billeteras/ETF",
                "Esperando fuente verificada de flujo ETF y billeteras")
        }
        // 06 Regiones y sentimiento social
        PanelApartado39("06", "REGIONES Y SENTIMIENTO SOCIAL", "Mapa global y pulso de la comunidad",
            "EN VIVO", "🌐", "MAPA GLOBAL DE SENTIMIENTO · América · Europa · Asia · Latinoamérica") {
            val mc = state.miedoCodicia
            Fila39("🌐", "Sentimiento global",
                if (mc != null) "Miedo y codicia real (alternative.me)" else "Sin dato todavía") {
                Text(mc?.valor?.toString() ?: "—", color = VerdeA, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Fila39("💬", "Sentimiento social", "Pulso de la comunidad") { ProximamenteRojo39() }
            Fila39("#", "Menciones", "Últimas 24h") { ProximamenteRojo39() }
            Fila39("↗", "Tendencia alcista", "Según menciones") { ProximamenteRojo39() }
            Fila39("↘", "Tendencia bajista", "Según menciones") { ProximamenteRojo39() }
            Fila39("📍", "Región más activa", "Por menciones") { ProximamenteRojo39() }
            Fila39("₿", "Moneda más comentada", "Por menciones") { ProximamenteRojo39() }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("🌐 Ver por región ›", "🪙 Ver por moneda ›", "🔔 Crear alerta ›").forEach { t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(Color(0xFF04101F))
                        .border(1.2.dp, CianA.copy(alpha = .6f), RoundedCornerShape(11.dp))
                        .clickable { irA(Seccion.RADAR) }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center) {
                        Text(t, color = Texto, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }
            BannerProximamente("Regiones y sentimiento social",
                "Esperando fuente verificada de sentimiento social por región")
        }
        // 07 Calendario Banxico/BLS/INEGI
        PanelApartado39("07", "CALENDARIO BANXICO · BLS · INEGI", "Impacto por día · Hora de México",
            "EN VIVO", "🗓", "PRÓXIMOS EVENTOS · Decisión de tasa · Inflación · Empleo") {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("● Banxico", "● BLS", "● INEGI", "✓ Todos").forEachIndexed { i, t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(50))
                        .background(if (i == 3) Color(0xFF0E5F46) else Color(0xFF04101F))
                        .border(1.2.dp, if (i == 3) VerdeA else CianA.copy(alpha = .4f), RoundedCornerShape(50))
                        .clickable { irA(Seccion.CALENDARIO) }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center) {
                        Text(t, color = Texto, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            listOf(
                Triple("13:00 MX", "Banxico · Decisión de tasa", "IMPACTO ALTO"),
                Triple("08:30 MX", "BLS · Inflación EE. UU.", "IMPACTO ALTO"),
                Triple("08:00 MX", "INEGI · Inflación México", "IMPACTO MEDIO"),
                Triple("08:30 MX", "BLS · Empleo", "IMPACTO MEDIO")
            ).forEach { (hora, nombre, impacto) ->
                Fila39("◷", nombre, hora) {
                    Text(impacto, color = if (impacto.contains("ALTO")) RojoA else AmbarA,
                        fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("🔔 Crear alerta", "⧩ Filtrar impacto", "🗓 Ver semana").forEach { t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(Color(0xFF04101F))
                        .border(1.2.dp, CianA.copy(alpha = .6f), RoundedCornerShape(11.dp))
                        .clickable { irA(Seccion.CALENDARIO) }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center) {
                        Text(t, color = Texto, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }
            BannerProximamente("Calendario Banxico, BLS e INEGI",
                "Calendario Banxico, BLS e INEGI en preparación; el calendario actual trae Fed/BCE/BEA")
        }
        // 08 Marca y botones extra
        PanelApartado39("08", "MARCA · BOTONES EXTRA", "Muestrario de componentes",
            "SECCIÓN 08", "◎", "CRYPTO ALERT AI · Alertas cripto en tiempo real") {
            Fila39("🛡", "SEÑALES", "En tiempo real") { Text("›", color = CianA, fontSize = 18.sp) }
            Fila39("◎", "RADAR", "24/7 activo") { Text("›", color = CianA, fontSize = 18.sp) }
            Fila39("📊", "MERCADOS", "Cripto · Oro · Índices") { Text("›", color = CianA, fontSize = 18.sp) }
            BotonPrincipal39("🔔 Activar alertas  ›") { irA(Seccion.ALERTAS) }
            BotonPrincipal39("📈 Ver mercado  ›") { irA(Seccion.MERCADOS) }
            BotonPrincipal39("🧠 Análisis IA  ›") { irA(Seccion.IA) }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(11.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF5F0E14), Color(0xFFB81E2A))))
                    .border(1.2.dp, RojoA, RoundedCornerShape(11.dp))
                    .clickable { irA(Seccion.ALERTAS) }, contentAlignment = Alignment.Center) {
                    Text("⏹ Detener", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(11.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF8A5A00), Color(0xFFFFC400))))
                    .border(1.2.dp, AmbarA, RoundedCornerShape(11.dp))
                    .clickable { irA(Seccion.CONSOLIDACION) }, contentAlignment = Alignment.Center) {
                    Text("♛ Premium  ›", color = Color(0xFF2A1A00), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Fila39("✥", "Auto Trading", "Compraventa automática: no se implementa") { ProximamenteRojo39() }
            var push by remember { mutableStateOf(true) }
            var silencio by remember { mutableStateOf(false) }
            var radar by remember { mutableStateOf(true) }
            Fila39("🔔", "Alertas push", "Notificaciones en tiempo real") { Interruptor39(push) { push = it } }
            Fila39("🔕", "Modo silencioso", "Pausar avisos") { Interruptor39(silencio) { silencio = it } }
            Fila39("◎", "Radar en vivo", "Escaneo continuo") { Interruptor39(radar) { radar = it } }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("◷ 24/7", "● En vivo", "🖥 Sin servidor").forEach { t ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(Color(0xFF04101F))
                        .border(1.2.dp, CianA.copy(alpha = .6f), RoundedCornerShape(11.dp))
                        .padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Text(t, color = CianA, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
