package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*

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
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fase 51: panel de radar a sangre. El fondo del radar se
 *  amplia a la totalidad del contorno del panel (sin el
 *  relleno interior de Placa43) y el circulo del radar no
 *  tiene contorno/aro exterior. La cabecera va encima. */
@Composable
fun PanelRadar51(state: UiState, etiqueta: String, derecha: String,
                 colorDerecha: Color = Ambar41,
                 vm: CryptoViewModel? = null) {
    // Fase 54: todos los radares 30 % menos ancho y alto,
    // centrados en su apartado.
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    Box(Modifier.fillMaxWidth(RadarAjustesCore.escalaRadar)
        // Fase 68: ALTURA DE CONTORNOS tambien en el radar.
        .height(AlturaContornosCore.altura68(RadarAjustesCore.altoRadarDp.toFloat(),
            LocalTema48.current.alturaContornos).dp)
        .clip(forma42)
        .background(Brush.radialGradient(listOf(
            Color(0xFF0B120B), Color(0xFF050805), Color(0xFF020302))))
        // Fase 64: radar clonado de la tercera imagen de
        // Dujani: marco metalico oscuro con relieve, fondo de
        // matriz de puntos y disco circular verde.
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)) {
        Radar43(state, Modifier.fillMaxSize(),
            margenChipsTop = RadarAjustesCore.margenChipsRadarDp, vm = vm)
        // Fase 66: en todos los radares fuera la palabra RADAR
        // EN VIVO en azul de arriba a la izquierda y SONDEO /
        // EN VIVO de arriba a la derecha (EN VIVO va abajo, en
        // el lugar de ALCANCE 360). Las demas etiquetas con
        // informacion (contagio, umbral, vigilancia) se quedan.
        val mostrarEtiqueta66 = etiqueta != "RADAR EN VIVO"
        val mostrarDerecha66 = !derecha.contains("SONDEO") &&
            !derecha.contains("EN VIVO")
        if (mostrarEtiqueta66 || mostrarDerecha66) {
            Row(Modifier.align(Alignment.TopStart).fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (mostrarEtiqueta66)
                    Etiqueta43(etiqueta,
                        Color(RadarVerdeCore.cianEtiquetaRadar), 12)
                Spacer(Modifier.weight(1f))
                if (mostrarDerecha66)
                    Text(derecha.uppercase(), color = colorDerecha,
                        fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        MarcoMetal44()
    }
    }
}

/** Fase 51: estado compartido de actualizacion entre la
 *  ventana de aviso y el apartado Actualizacion (039).
 *  Detecta Alpha, Beta, Release y Estable sin excepcion.
 *  Avisarme desactivado: no avisa hasta comprobar a mano. */
object Actualizacion51 {
    var release by mutableStateOf<ReleaseRepo?>(null)
    var progreso by mutableIntStateOf(-1)
    var mensaje by mutableStateOf<String?>(null)
    var comprobando by mutableStateOf(false)
    var avisarme by mutableStateOf(true)
    var cargado by mutableStateOf(false)

    fun cargar(ctx: Context) {
        if (cargado) return
        avisarme = ctx.getSharedPreferences("actualizacion51", Context.MODE_PRIVATE)
            .getBoolean("avisarme", true)
        cargado = true
        // Fase 57: progreso persistido y reanudacion en fondo.
        Descarga57.restaurar(ctx)
    }

    fun guardarAvisarme(ctx: Context, valor: Boolean) {
        avisarme = valor
        ctx.getSharedPreferences("actualizacion51", Context.MODE_PRIVATE)
            .edit().putBoolean("avisarme", valor).apply()
    }
}

/** Fase 51: lista de links con API/docs y clave cifrada
 *  donde la API la pide. Sin clave: PRÓXIMAMENTE rojo. */
@androidx.compose.runtime.Composable
fun Enlaces51(lista: List<RadarSinContornoCore.Enlace51>) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    lista.forEach { e ->
        var abierto by androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(false) }
        var clave by androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf("") }
        val guardada = if (e.pideClave) BovedaProveedores.leer(ctx, e.id) else null
        Placa43(Modifier.fillMaxWidth()) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(e.nombre.uppercase(), color = Crema42, fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text((e.tipo + " · " + e.aporta).uppercase(),
                        color = Suave43, fontSize = 11.sp)
                    Text(when {
                            !e.pideClave -> "LINK PUBLICO · API/DOCS"
                            guardada != null -> "CLAVE GUARDADA ····" + guardada.takeLast(4)
                            else -> "PRÓXIMAMENTE · FALTA TU CLAVE API"
                        },
                        color = if (e.pideClave && guardada == null) Rojo43 else Ambar41,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Chip43("VER", elegido = abierto) { abierto = !abierto }
            }
            if (abierto) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip43("ABRIR LINK", modifier = Modifier.weight(1f)) {
                        runCatching { ctx.startActivity(android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(e.link))) }
                    }
                    Chip43("API / DOCS", modifier = Modifier.weight(1f)) {
                        runCatching { ctx.startActivity(android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(e.api))) }
                    }
                }
                if (e.pideClave) {
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = clave, onValueChange = { clave = it },
                        label = { Text("CLAVE API DE " + e.nombre.uppercase()) },
                        singleLine = true,
                        visualTransformation =
                            androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip43("GUARDAR CLAVE", modifier = Modifier.weight(1f)) {
                            if (clave.isNotBlank()) {
                                BovedaProveedores.guardar(ctx, e.id, clave)
                                clave = ""; abierto = false
                            }
                        }
                        if (guardada != null)
                            Chip43("BORRAR", modifier = Modifier.weight(1f)) {
                                BovedaProveedores.borrar(ctx, e.id)
                                abierto = false
                            }
                    }
                }
            }
        } }
    }
}
