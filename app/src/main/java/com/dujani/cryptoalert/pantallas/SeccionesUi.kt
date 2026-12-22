package com.dujani.cryptoalert.pantallas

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
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 46: submenu con nombre de cada apartado. Sin numeros:
// cada opcion, funcion, menu y submenu en el apartado que le
// corresponde segun el diseno de su imagen.
fun icono46(numero: String): ImageVector = when (numero) {
    "001" -> Icons.Filled.Home; "002" -> Icons.Filled.Radar
    "003" -> Icons.Filled.CandlestickChart; "004" -> Icons.Filled.ShowChart
    "005" -> Icons.Filled.Psychology; "006" -> Icons.Filled.Notifications
    "007" -> Icons.Filled.Tune; "008" -> Icons.Filled.NotificationsActive
    "009" -> Icons.Filled.TrackChanges; "010" -> Icons.Filled.Newspaper
    "011" -> Icons.Filled.FolderOpen; "012" -> Icons.Filled.Campaign
    "013" -> Icons.Filled.Waves; "014" -> Icons.Filled.Key
    "015" -> Icons.Filled.Hub; "016" -> Icons.Filled.GridOn
    "017" -> Icons.Filled.CallSplit; "018" -> Icons.Filled.Coronavirus
    "019" -> Icons.Filled.Warning; "020" -> Icons.Filled.Sensors
    "021" -> Icons.Filled.WaterfallChart; "022" -> Icons.Filled.CalendarMonth
    "023" -> Icons.Filled.SmartToy; "024" -> Icons.Filled.SettingsSuggest
    "025" -> Icons.Filled.FactCheck; "026" -> Icons.Filled.AltRoute
    "027" -> Icons.Filled.Lightbulb; "028" -> Icons.Filled.Science
    "029" -> Icons.Filled.Assessment; "030" -> Icons.Filled.History
    "031" -> Icons.Filled.Tune; "032" -> Icons.Filled.ModelTraining
    "033" -> Icons.Filled.Radar; "034" -> Icons.Filled.Dns
    "035" -> Icons.Filled.Notifications; "036" -> Icons.Filled.MonitorHeart
    "037" -> Icons.Filled.Source; "038" -> Icons.Filled.Settings
    "039" -> Icons.Filled.SystemUpdate; "040" -> Icons.Filled.Security
    "041" -> Icons.Filled.MenuBook; "042" -> Icons.Filled.Compress
    "043" -> Icons.Filled.GridView; "044" -> Icons.Filled.Cloud
    "045" -> Icons.Filled.AccountBalance; "046" -> Icons.Filled.Public
    "047" -> Icons.Filled.Event; "049" -> Icons.Filled.SmartToy
    "050" -> Icons.Filled.BugReport; "051" -> Icons.Filled.PieChart
    "052" -> Icons.Filled.AccountBalance; "053" -> Icons.Filled.PieChart
    "054" -> Icons.Filled.SwapHoriz; "055" -> Icons.Filled.HomeWork
    "056" -> Icons.Filled.AccountBalance; "057" -> Icons.Filled.Public
    else -> Icons.Filled.Bolt
}

/** Submenu del apartado: sus funciones por nombre, sin la actual. */
@Composable
fun Submenu46(apartadoNumero: String, nav: Nav43) {
    val apartado = ApartadosCore.apartados.firstOrNull { it.numero == apartadoNumero }
        ?: return
    // Fase 57: en Ajustes no repetir Actualizacion ni
    // Seguridad, que ya tienen su fila principal.
    val funciones = apartado.funciones.filter {
        FormatoActualizacionCore.mostrarEnSubmenu57(apartadoNumero, it.numero) &&
            EnviarCopiarSenalesCore.mostrarEnSubmenu70(apartadoNumero, it.numero) }
    if (funciones.isEmpty()) return
    Etiqueta43("FUNCIONES DE ${apartado.titulo.uppercase()}", TemaAjustesCore.naranja, 13)
    funciones.forEach { f ->
        Fila43(icono46(f.numero), f.nombre, f.detalle,
            if (f.proximamente) "PRÓXIMAMENTE" else "",
            if (f.proximamente) Rojo43 else Ambar41,
            alTocar = { nav.ir(f.numero) })
    }
}

/**
 * Botón de Secciones con el MISMO diseño de la barra inferior
 * (orden Dujani fase 52): misma forma octogonal, mismo fondo
 * degradado metalOscuro -> fondoSecundario, mismo contorno
 * 1.4 dp bordeMetalico, misma textura acero al 70 % y mismo
 * marco mecanizado con hebillas/tornillos que da el relieve.
 * Sin shader ni degradados distintos de la barra.
 */
@Composable
fun BotonSeccion52(modifier: Modifier = Modifier, alTocar: () -> Unit,
                   contenido: @Composable () -> Unit) {
    Box(modifier.clip(forma42)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro,
            IndustrialRetrofuturistaCore.superficieElevada,
            IndustrialRetrofuturistaCore.fondoSecundario)))
        // Fase 78: contorno naranja como las demas opciones.
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno),
            TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
        .clickable { alTocar() }) {
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        MarcoMetal44()
        Box(Modifier.padding(horizontal = 13.dp).rellenoContorno69(11f)) { contenido() }
    }
}

/** Secciones 043 tal cual su imagen: 8 apartados, 2 columnas. */
@Composable
fun Secciones46(nav: Nav43) {
    Cuerpo43 {
        ApartadosCore.apartados.filter { it.numero !in setOf("001", "006", "038", "041") }.chunked(2).forEach { par ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                par.forEach { a ->
                    // Fase 52: mismo diseño que la barra inferior.
                    BotonSeccion52(Modifier.weight(1f).altoContorno69(158f),
                        alTocar = { nav.ir(a.numero) }) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()) {
                            IconoIndustrial55(icono46(a.numero))
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(a.titulo.uppercase(), color = Crema42, fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                Text(a.subtitulo.uppercase(), color = Suave43, fontSize = 11.sp,
                                    maxLines = 2)
                            }
                            Text("›", color = Ambar41, fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        // Fase 52: Auto Trading y Seguridad activados.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSeccion52(Modifier.weight(1f).altoContorno69(158f),
                alTocar = { nav.ir("049") }) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()) {
                    IconoIndustrial55(Icons.Filled.SmartToy)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("AUTO TRADING", color = Crema42, fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("PAPER PRIMERO · REAL BLOQUEADO", color = Suave43,
                            fontSize = 11.sp, maxLines = 2)
                    }
                    Text("›", color = Ambar41, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
            BotonSeccion52(Modifier.weight(1f).altoContorno69(158f),
                alTocar = { nav.ir("040") }) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()) {
                    IconoIndustrial55(Icons.Filled.Security)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("SEGURIDAD", color = Crema42, fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("HUELLA · PIN · COPIA CIFRADA", color = Suave43,
                            fontSize = 11.sp, maxLines = 2)
                    }
                    Text("›", color = Ambar41, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        // Fase 55: Manual debajo de Auto y Seguridad, centrado
        // con el icono del librito.
        BotonSeccion52(Modifier.fillMaxWidth().altoContorno69(110f),
            alTocar = { nav.ir("041") }) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()) {
                IconoIndustrial55(Icons.Filled.MenuBook)
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MANUAL", color = Crema42, fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text("GUÍA DE USO", color = Suave43, fontSize = 11.sp,
                        maxLines = 1)
                }
                Spacer(Modifier.width(12.dp))
                Text("›", color = Ambar41, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Fase 55: icono de Secciones con diseno industrial de la app:
 *  placa octogonal, textura de acero, marco mecanizado con
 *  tornillos (relieve) y colores cobre/ambar, sin excepcion. */
@Composable
fun IconoIndustrial55(icono: ImageVector, tam: Int = 58) {
    Box(Modifier.tamanoContorno69(tam).clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.superficieElevada, IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(1.2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.65f)
        MarcoMetal44(forma42Chica)
        Icon(icono, null, tint = TemaAjustesCore.naranja,
            modifier = Modifier.size((tam * 0.62f).dp))
    }
}
