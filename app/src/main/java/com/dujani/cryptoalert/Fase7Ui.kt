package com.dujani.cryptoalert

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun horaMexico(ms: Long): String {
    if (ms <= 0) return "sin dato"
    val f = SimpleDateFormat("HH:mm:ss", Locale("es", "MX"))
    f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
    return f.format(Date(ms)) + " (México)"
}

private fun guardarPushPrefs(context: Context, a: Ajustes) {
    context.getSharedPreferences("push_prefs", Context.MODE_PRIVATE).edit()
        .putBoolean("criticas", a.pushCriticasInmediatas)
        .putBoolean("silencio", a.pushSilencioNocturno)
        .putString("prioridades", a.pushPrioridades)
        .apply()
}

@Composable
private fun InterruptorClon(activo: Boolean, alCambiar: (Boolean) -> Unit) {
    Switch(
        checked = activo, onCheckedChange = alCambiar,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MotorDiseno.blanco,
            checkedTrackColor = Verde,
            uncheckedThumbColor = TextoSuave,
            uncheckedTrackColor = MotorDiseno.pistaApagada,
            uncheckedBorderColor = Borde
        )
    )
}

@Composable
private fun FilaInterruptor(
    icono: ImageVector, color: Color, titulo: String, detalle: String,
    activo: Boolean, alCambiar: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoHexagonoDetalle(icono, color, 42)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Texto, fontSize = 15.sp,
                fontWeight = FontWeight.Bold)
            Text(detalle, color = TextoSuave, fontSize = 12.sp)
        }
        InterruptorClon(activo, alCambiar)
    }
}

@Composable
private fun CampoClon(
    valor: String, alCambiar: (String) -> Unit, etiqueta: String,
    ayuda: String, secreto: Boolean = false
) {
    OutlinedTextField(
        value = valor, onValueChange = alCambiar,
        label = { Text(etiqueta, color = Cian) },
        supportingText = { Text(ayuda, color = TextoSuave) },
        singleLine = true,
        visualTransformation = if (secreto) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (secreto) KeyboardType.Password
            else KeyboardType.Uri
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Texto, unfocusedTextColor = Texto,
            focusedBorderColor = Cian, unfocusedBorderColor = Borde,
            focusedContainerColor = MotorDiseno.campoTranslucido,
            unfocusedContainerColor = MotorDiseno.campoTranslucido,
            cursorColor = Verde
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PantallaFase7(state: UiState, vm: CryptoViewModel) {
    var pestana by remember { mutableStateOf(0) }
    val pestanas = listOf(
        "Vigilancia 24/7", "Backend", "Notificaciones push",
        "Autodiagnóstico"
    )
    LaunchedEffect(Unit) {
        vm.refrescarTokenServidor()
        vm.refrescarTokenFcm()
        if (state.ajustes.urlServidor.isNotBlank()) vm.comprobarServidor()
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TituloCuerpo21("Estado y backend", "Vigilancia 24/7 y autodiagnóstico") }
        item {
            EncabezadoReferencia(
                etiquetaFase = "FASE 7",
                tituloA = "VIGILANCIA ", tituloB = "24/7",
                tituloEnLinea = true,
                subtitulo = "Tu servidor vigila todo el mercado aunque " +
                    "cierres la app. Sin servidor conectado, no hay " +
                    "24/7 real: se declara, no se finge.",
                chip = if (state.servidor != null) "● SERVIDOR ACTIVO"
                else "● SIN SERVIDOR",
                chipColor = if (state.servidor != null) Verde else Ambar,
                icono = Icons.Filled.Shield
            )
        }
        if (state.servidor == null) {
            item {
                BannerProximamente(
                    "Vigilancia 24/7 real y push",
                    "PENDIENTE DE FUNCIÓN POR CONECTAR: falta tu " +
                        "servidor Casa/Rentado encendido con el backend " +
                        "y tu proyecto Firebase (google-services.json) " +
                        "para push real. Las pestañas de abajo abren y " +
                        "se pueden configurar; no se finge vigilancia."
                )
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pestanas.forEachIndexed { i, nombre ->
                    val sel = pestana == i
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (sel) Verde.copy(alpha = 0.20f)
                                else MotorDiseno.tarjetaTranslucida
                            )
                            .border(
                                1.2.dp,
                                if (sel) Verde else Borde,
                                RoundedCornerShape(50)
                            )
                            .clickable { pestana = i }
                            .padding(horizontal = 15.dp, vertical = 9.dp)
                    ) {
                        Text(
                            nombre,
                            color = if (sel) Verde else TextoSuave,
                            fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (state.servidorError != null) {
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = Ambar,
                            modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(state.servidorError, color = Texto,
                            fontSize = 13.sp)
                    }
                }
            }
        }
        if (state.servidorMensaje != null) {
            item {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Verde,
                            modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(state.servidorMensaje, color = Texto,
                            fontSize = 13.sp)
                    }
                }
            }
        }
        when (pestana) {
            0 -> pestanaVigilancia(state, vm)
            1 -> pestanaBackend(state, vm)
            2 -> pestanaPush(state, vm)
            else -> pestanaDiagnostico(state, vm)
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.pestanaVigilancia(
    state: UiState, vm: CryptoViewModel
) {
    val servidor = state.servidor
    item {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(
                    Icons.Filled.Shield,
                    if (servidor != null) Verde else Ambar, 54
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (servidor != null) "VIGILANCIA ACTIVA"
                        else "SIN SERVIDOR CONECTADO",
                        color = if (servidor != null) Verde else Ambar,
                        fontSize = 17.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (servidor != null) {
                            "Tu servidor ${state.ajustes.tipoServidor.lowercase()} " +
                                "comprueba fuentes y reglas 24/7."
                        } else {
                            "Conecta tu servidor Casa o Rentado en la " +
                                "pestaña Backend. Mientras tanto solo " +
                                "vigila WorkManager local (cada 15 min " +
                                "como mínimo, y Android puede retrasarlo)."
                        },
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                AnilloPuntuacion(
                    if (servidor != null) 100 else 0,
                    if (servidor != null) Verde else Ambar, 58
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                EstadisticaReferencia(
                    Icons.Filled.Shield,
                    (servidor?.reglasServidor ?: state.reglas.count { it.activa })
                        .toString(), "Reglas vigiladas", Cian,
                    Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.Sync,
                    (servidor?.seguidosServidor
                        ?: state.ajustes.seguidosExtra.size).toString(),
                    "Activos seguidos", Verde, Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.NotificationsActive,
                    state.alertasServidor.size.toString(),
                    "Alertas servidor", Ambar, Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Última sincronización: " +
                    if (state.ajustes.ultimaSincronizacionEn > 0) {
                        horaMexico(state.ajustes.ultimaSincronizacionEn) +
                            " · " + antigüedad(
                                state.ajustes.ultimaSincronizacionEn,
                                System.currentTimeMillis()
                            )
                    } else "nunca",
                color = TextoSuave, fontSize = 12.sp
            )
            Text(
                "Última comprobación local: " +
                    if (state.ultimaActualizacion > 0) {
                        horaMexico(state.ultimaActualizacion)
                    } else "sin dato",
                color = TextoSuave, fontSize = 12.sp
            )
        }
    }
    item {
        Text("ACTIVIDAD DEL MERCADO", color = Cian, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
    }
    val conVelas = state.quotes.values
        .filter { it.velas.isNotEmpty() }
        .sortedByDescending { kotlin.math.abs(it.variacion24h) }
        .take(5)
    if (conVelas.isEmpty()) {
        item {
            Tarjeta {
                Text(
                    "Aún sin velas en caché. Actualiza desde Inicio y " +
                        "aquí verás la actividad real con velas.",
                    color = TextoSuave, fontSize = 13.sp
                )
            }
        }
    }
    items(conVelas.size) { i ->
        val q = conVelas[i]
        val def = ACTIVOS.firstOrNull { it.id == q.assetId }
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivoCircular(def?.simbolo ?: q.assetId.uppercase(), 44)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("${def?.simbolo ?: q.assetId.uppercase()}/USDT", color = Texto,
                        fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(def?.nombre ?: q.fuente, color = TextoSuave, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$" + formatoPrecio(q.precio, def?.decimales ?: 2),
                        color = Texto, fontWeight = FontWeight.Bold)
                    Text(
                        formatoVariacion(q.variacion24h),
                        color = if (q.variacion24h >= 0) Verde else Rojo,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                MiniVelas(q.velas, Modifier.size(width = 64.dp, height = 34.dp))
            }
        }
    }
    item {
        Text("ALERTAS DEL SERVIDOR", color = Cian, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
    }
    if (state.alertasServidor.isEmpty()) {
        item {
            Tarjeta {
                Text(
                    if (servidor == null) {
                        "Sin servidor no hay alertas del servidor. Las " +
                            "locales siguen en la pestaña Alertas."
                    } else {
                        "Tu servidor aún no ha generado alertas."
                    },
                    color = TextoSuave, fontSize = 13.sp
                )
            }
        }
    }
    items(state.alertasServidor.size) { i ->
        val a = state.alertasServidor[i]
        val color = when (a.nivel.uppercase()) {
            "CRITICO", "CRÍTICO" -> Rojo
            "ALTO" -> Ambar
            "MODERADO" -> Cian
            else -> Verde
        }
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivoCircular(a.simbolo.ifBlank { "?" }, 44)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.titulo, color = Texto,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(a.detalle, color = TextoSuave, fontSize = 12.sp)
                    Text(
                        horaMexico(a.creadaEn) + " · " +
                            antigüedad(a.creadaEn, System.currentTimeMillis()),
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
                AnilloPuntuacion(a.puntuacion, color, 52)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChipRelieve(a.nivel, color)
                if (!a.confirmada) {
                    BotonCristal("CONFIRMAR") {
                        vm.confirmarAlertaServidor(a.id)
                    }
                } else {
                    ChipRelieve("CONFIRMADA", Verde)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.pestanaBackend(
    state: UiState, vm: CryptoViewModel
) {
    item { FormularioServidor(state, vm) }
    val servidor = state.servidor
    item {
        Tarjeta {
            Text("MOTOR DE ESCANEO", color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            if (servidor == null) {
                Text(
                    "Sin servidor conectado. El backend viene en la " +
                        "carpeta backend/ del repositorio: FastAPI + " +
                        "PostgreSQL con Docker Compose para Casa o " +
                        "Rentado. Manual paso a paso en backend/README.md.",
                    color = TextoSuave, fontSize = 13.sp
                )
            } else {
                Row(Modifier.fillMaxWidth()) {
                    EstadisticaReferencia(
                        Icons.Filled.Speed, "${servidor.latenciaMs} ms",
                        "Latencia", Cian, Modifier.weight(1f)
                    )
                    EstadisticaReferencia(
                        Icons.Filled.Dns, servidor.version, "Versión",
                        Verde, Modifier.weight(1f)
                    )
                    EstadisticaReferencia(
                        Icons.Filled.Dns,
                        if (servidor.baseDatosOk) "OK" else "ERROR",
                        "Base de datos",
                        if (servidor.baseDatosOk) Verde else Rojo,
                        Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Comprobado: ${horaMexico(servidor.comprobadoEn)} · " +
                        "Push FCM en servidor: " +
                        if (servidor.fcmConfigurado) "configurado"
                        else "sin credenciales Firebase (alertas en cola)",
                    color = TextoSuave, fontSize = 12.sp
                )
                Text(
                    "Alertas pendientes: ${servidor.alertasPendientes}" +
                        " · En cola push: ${servidor.alertasEnCola}",
                    color = TextoSuave, fontSize = 12.sp
                )
            }
        }
    }
    item {
        Text("TAREAS PROGRAMADAS DEL SERVIDOR", color = Cian,
            fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
    val tareas = servidor?.tareas ?: emptyList()
    if (tareas.isEmpty()) {
        item {
            Tarjeta {
                Text(
                    "Sin datos de tareas: conecta tu servidor para ver " +
                        "fuentes, alertas, anomalías y calendario con " +
                        "su última ejecución real.",
                    color = TextoSuave, fontSize = 13.sp
                )
            }
        }
    }
    items(tareas.size) { i ->
        val t = tareas[i]
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(
                    Icons.Filled.Dns,
                    if (t.ok) Verde else Rojo, 44
                )
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(t.nombre, color = Texto,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(t.detalle, color = TextoSuave, fontSize = 12.sp)
                    Text(
                        "Última: " + horaMexico(t.ultimaEn) +
                            " · ${t.latenciaMs} ms",
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
                BotonCristal("EJECUTAR") { vm.ejecutarTareaServidor(t.nombre) }
            }
        }
    }
}

@Composable
private fun FormularioServidor(state: UiState, vm: CryptoViewModel) {
    val context = LocalContext.current
    var url by remember(state.ajustes.urlServidor) {
        mutableStateOf(state.ajustes.urlServidor)
    }
    var token by remember { mutableStateOf("") }
    var mostrarPrevia by remember { mutableStateOf(false) }
    Tarjeta {
        Text("TU SERVIDOR CASA / RENTADO", color = Cian, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(
                "CASA" to Icons.Filled.Home,
                "RENTADO" to Icons.Filled.Cloud
            ).forEach { (tipo, icono) ->
                val sel = state.ajustes.tipoServidor == tipo
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(
                            if (sel) Verde.copy(alpha = 0.18f)
                            else MotorDiseno.tarjetaTranslucida
                        )
                        .border(
                            1.2.dp, if (sel) Verde else Borde,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            vm.guardarAjustes(
                                state.ajustes.copy(tipoServidor = tipo)
                            )
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icono, null,
                            tint = if (sel) Verde else TextoSuave,
                            modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(tipo, color = if (sel) Verde else TextoSuave,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        CampoClon(
            url, { url = it }, "URL de tu servidor",
            "HTTPS obligatorio. HTTP solo en tu red local (Casa)."
        )
        val errorUrl = if (url.isBlank()) null else validarUrlServidor(url)
        if (errorUrl != null) {
            Text(errorUrl, color = Ambar, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        CampoClon(
            token, { token = it }, "Token de tu servidor",
            if (state.hayTokenServidor) {
                "Ya hay un token guardado cifrado. Escribe uno nuevo " +
                    "solo si quieres cambiarlo."
            } else {
                "Se guarda cifrado con Android Keystore. Nunca se " +
                    "muestra ni se envía a otro sitio."
            },
            secreto = true
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            BotonNeon(
                if (state.servidorCargando) "COMPROBANDO…"
                else "GUARDAR Y COMPROBAR",
                Modifier.weight(1f)
            ) {
                vm.guardarAjustes(
                    state.ajustes.copy(urlServidor = url.trim())
                )
                if (token.isNotBlank()) {
                    vm.guardarTokenServidor(token)
                    token = ""
                }
                vm.comprobarServidor()
            }
            if (state.hayTokenServidor) {
                BotonCristal("BORRAR TOKEN") { vm.borrarTokenServidor() }
            }
        }
        Spacer(Modifier.height(10.dp))
        FilaInterruptor(
            Icons.Filled.Shield, Verde, "Vigilancia en servidor",
            "Tu servidor evalúa tus reglas aunque la app esté cerrada",
            state.ajustes.vigilanciaServidorActiva
        ) { activa ->
            vm.guardarAjustes(
                state.ajustes.copy(vigilanciaServidorActiva = activa)
            )
        }
        Spacer(Modifier.height(6.dp))
        BotonNeon("SINCRONIZAR REGLAS Y SEGUIDOS", Modifier.fillMaxWidth()) {
            vm.guardarAjustes(state.ajustes.copy(urlServidor = url.trim()))
            if (token.isNotBlank()) {
                vm.guardarTokenServidor(token)
                token = ""
            }
            mostrarPrevia = true
        }
        Text(
            "Antes de enviar nada verás la vista previa exacta y " +
                "tendrás que autorizar esta URL. El token del servidor " +
                "y las claves de IA nunca se sincronizan.",
            color = TextoSuave, fontSize = 11.sp,
            modifier = Modifier.padding(top = 7.dp)
        )
    }
    if (mostrarPrevia) {
        val urlDestino = url.trim()
        AlertDialog(
            onDismissRequest = { mostrarPrevia = false },
            containerColor = MotorDiseno.tarjeta,
            title = {
                Text("Vista previa de sincronización", color = Texto,
                    fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("Destino: $urlDestino", color = Cian,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(vm.vistaPreviaSincronizacion(),
                        color = TextoSuave, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.guardarAjustes(
                        state.ajustes.copy(
                            urlServidor = urlDestino,
                            consentimientoServidor = urlDestino
                        )
                    )
                    mostrarPrevia = false
                    vm.sincronizarServidor()
                }) {
                    Text("AUTORIZAR Y SINCRONIZAR", color = Verde,
                        fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarPrevia = false }) {
                    Text("CANCELAR", color = TextoSuave)
                }
            }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.pestanaPush(
    state: UiState, vm: CryptoViewModel
) {
    item { TarjetaPush(state, vm) }
}

@Composable
private fun TarjetaPush(state: UiState, vm: CryptoViewModel) {
    val context = LocalContext.current
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val ultima = state.alertasServidor.firstOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(
                    Icons.Filled.NotificationsActive,
                    if (state.fcmTokenRegistrado) Verde else Ambar, 54
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (state.fcmTokenRegistrado) "PUSH FCM REGISTRADO"
                        else "PUSH FCM SIN ACTIVAR",
                        color = if (state.fcmTokenRegistrado) Verde else Ambar,
                        fontSize = 16.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (state.fcmTokenRegistrado) {
                            "Token registrado en este teléfono; se envía " +
                                "a tu servidor al sincronizar."
                        } else {
                            state.fcmError ?: "Falta tu proyecto Firebase."
                        },
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                BotonNeon("COMPROBAR TOKEN FCM", Modifier.weight(1f)) {
                    vm.refrescarTokenFcm()
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    BotonCristal("PERMISO") {
                        lanzadorPermiso.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }
            }
            Text(
                "Para push real necesitas: 1) tu servidor Casa/Rentado " +
                    "en marcha, 2) tu proyecto Firebase con " +
                    "google-services.json en la app y la credencial del " +
                    "servidor en tu backend. Sin eso, las alertas " +
                    "llegan por WorkManager local con sus límites.",
                color = TextoSuave, fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Tarjeta {
            Text("PREFERENCIAS DE NOTIFICACIÓN", color = Cian,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            FilaInterruptor(
                Icons.Filled.Error, Rojo, "Alertas críticas inmediatas",
                "Nivel crítico al instante, incluso en silencio nocturno",
                state.ajustes.pushCriticasInmediatas
            ) { v ->
                val a = state.ajustes.copy(pushCriticasInmediatas = v)
                vm.guardarAjustes(a); guardarPushPrefs(context, a)
            }
            FilaInterruptor(
                Icons.Filled.NotificationsActive, Cian, "Resumen diario",
                "A las ${state.ajustes.pushResumenHora}:00 (México), " +
                    "si tu servidor lo envía",
                state.ajustes.pushResumenDiario
            ) { v ->
                val a = state.ajustes.copy(pushResumenDiario = v)
                vm.guardarAjustes(a); guardarPushPrefs(context, a)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6, 8, 9, 12, 20).forEach { h ->
                    val sel = state.ajustes.pushResumenHora == h
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (sel) Cian.copy(alpha = 0.22f)
                                else MotorDiseno.tarjetaTranslucida
                            )
                            .border(
                                1.dp, if (sel) Cian else Borde,
                                RoundedCornerShape(50)
                            )
                            .clickable {
                                vm.guardarAjustes(
                                    state.ajustes.copy(pushResumenHora = h)
                                )
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        Text("$h:00",
                            color = if (sel) Cian else TextoSuave,
                            fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            FilaInterruptor(
                Icons.Filled.Shield, Ambar, "Silencio nocturno",
                "22:00–08:00 (México) sin push, salvo críticas si así " +
                    "lo dejas arriba",
                state.ajustes.pushSilencioNocturno
            ) { v ->
                val a = state.ajustes.copy(pushSilencioNocturno = v)
                vm.guardarAjustes(a); guardarPushPrefs(context, a)
            }
        }
        Tarjeta {
            Text("NIVELES DE PRIORIDAD", color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            val activas = state.ajustes.pushPrioridades.split(",")
                .map { it.trim() }.toSet()
            listOf(
                Triple("CRITICA", "Crítica", Rojo),
                Triple("ALTA", "Alta", Ambar),
                Triple("MEDIA", "Media", Cian),
                Triple("BAJA", "Baja", Verde)
            ).forEach { (clave, nombre, color) ->
                FilaInterruptor(
                    Icons.Filled.Speed, color, "Prioridad $nombre",
                    if (clave in activas) "Se notifica por push"
                    else "Solo dentro de la app",
                    clave in activas
                ) { v ->
                    val nuevas = if (v) activas + clave else activas - clave
                    val a = state.ajustes.copy(
                        pushPrioridades = nuevas.joinToString(",")
                    )
                    vm.guardarAjustes(a); guardarPushPrefs(context, a)
                }
            }
        }
        Tarjeta {
            Text(
                if (ultima != null) "ÚLTIMA ALERTA DEL SERVIDOR"
                else "EJEMPLO DE NOTIFICACIÓN",
                color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(9.dp))
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MotorDiseno.flotante)
                    .border(1.dp, Borde, RoundedCornerShape(16.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoActivoCircular(ultima?.simbolo ?: "BTC", 42)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        ultima?.titulo ?: "BTC · Alerta crítica (ejemplo)",
                        color = Texto, fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        ultima?.detalle
                            ?: "Así se verá el push de tu servidor. " +
                            "Es un ejemplo, no una alerta real.",
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                AnilloPuntuacion(ultima?.puntuacion ?: 92, Rojo, 50)
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.pestanaDiagnostico(
    state: UiState, vm: CryptoViewModel
) {
    item { TarjetaDiagnostico(state, vm) }
    items(state.diagnosticos.size) { i ->
        val d = state.diagnosticos[i]
        val (color, icono) = when (d.estado) {
            "OPERATIVA" -> Verde to Icons.Filled.CheckCircle
            "DEGRADADA" -> Ambar to Icons.Filled.Warning
            "CON ERRORES" -> Rojo to Icons.Filled.Error
            else -> TextoSuave to Icons.Filled.Cloud
        }
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(icono, color, 46)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.nombre, color = Texto,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(d.detalle, color = TextoSuave, fontSize = 12.sp)
                    Text(
                        "Comprobado " + horaMexico(d.comprobadoEn) +
                            (if (d.latenciaMs > 0) " · ${d.latenciaMs} ms"
                            else ""),
                        color = TextoSuave, fontSize = 11.sp
                    )
                }
                ChipRelieve(d.estado, color)
            }
            if (d.latenciaMs > 0) {
                Spacer(Modifier.height(8.dp))
                BarraNeon(
                    (d.latenciaMs / 3000f).coerceIn(0.02f, 1f), color
                )
            }
        }
    }
}

@Composable
private fun TarjetaDiagnostico(state: UiState, vm: CryptoViewModel) {
    val context = LocalContext.current
    val salud = if (state.diagnosticos.isEmpty()) null else {
        val puntos = state.diagnosticos.sumOf {
            when (it.estado) {
                "OPERATIVA" -> 100
                "DEGRADADA" -> 55
                "SIN COMPROBAR" -> 0
                else -> 0
            }
        }
        (puntos / state.diagnosticos.size).coerceIn(0, 100)
    }
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { vm.ejecutarDiagnostico() }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoHexagonoDetalle(
                    Icons.Filled.HealthAndSafety,
                    when {
                        salud == null -> TextoSuave
                        salud >= 80 -> Verde
                        salud >= 50 -> Ambar
                        else -> Rojo
                    },
                    56
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("SALUD GENERAL", color = Cian, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(
                        salud?.let { "$it %" } ?: "Sin medir aún",
                        color = Texto, fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (state.diagnosticoEn > 0) {
                            "Último diagnóstico: " +
                                horaMexico(state.diagnosticoEn)
                        } else {
                            "Pulsa el botón para medir cada fuente " +
                                "de verdad."
                        },
                        color = TextoSuave, fontSize = 12.sp
                    )
                }
                AnilloPuntuacion(salud ?: 0, Verde, 62)
            }
            Spacer(Modifier.height(11.dp))
            Row(Modifier.fillMaxWidth()) {
                EstadisticaReferencia(
                    Icons.Filled.CheckCircle,
                    state.diagnosticos.count {
                        it.estado == "OPERATIVA"
                    }.toString(), "Operativas", Verde,
                    Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.Warning,
                    state.diagnosticos.count {
                        it.estado == "DEGRADADA"
                    }.toString(), "Degradadas", Ambar,
                    Modifier.weight(1f)
                )
                EstadisticaReferencia(
                    Icons.Filled.Error,
                    state.diagnosticos.count {
                        it.estado == "CON ERRORES"
                    }.toString(), "Con errores", Rojo,
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(11.dp))
            BotonNeon(
                if (state.diagnosticoCargando) "MIDIENDO FUENTES…"
                else "EJECUTAR DIAGNÓSTICO AHORA",
                Modifier.fillMaxWidth()
            ) { vm.ejecutarDiagnostico() }
        }
        Tarjeta {
            Text("REPARACIONES", color = Cian, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                BotonCristal("NOTIFICACIONES") {
                    if (Build.VERSION.SDK_INT >= 33) {
                        lanzadorPermiso.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    } else {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(
                                    Settings.EXTRA_APP_PACKAGE,
                                    context.packageName
                                )
                        )
                    }
                }
                BotonCristal("BATERÍA") {
                    val pm = context.getSystemService(
                        Context.POWER_SERVICE
                    ) as PowerManager
                    if (!pm.isIgnoringBatteryOptimizations(
                            context.packageName
                        )
                    ) {
                        context.startActivity(
                            Intent(
                                Settings
                                    .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    } else {
                        context.startActivity(
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        )
                    }
                }
                BotonCristal("AJUSTES APP") {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }
            }
            Text(
                "Cada botón abre el ajuste real de Android. La app no " +
                    "puede concederse permisos a sí misma.",
                color = TextoSuave, fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
