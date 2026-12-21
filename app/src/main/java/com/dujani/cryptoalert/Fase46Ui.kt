package com.dujani.cryptoalert

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    else -> Icons.Filled.Bolt
}

/** Submenu del apartado: sus funciones por nombre, sin la actual. */
@Composable
fun Submenu46(apartadoNumero: String, nav: Nav43) {
    val apartado = Fase46Core.apartados.firstOrNull { it.numero == apartadoNumero }
        ?: return
    val funciones = apartado.funciones.filter { it.numero != apartadoNumero }
    if (funciones.isEmpty()) return
    Etiqueta43("FUNCIONES DE ${apartado.titulo.uppercase()}", Fase48Core.naranja, 13)
    funciones.forEach { f ->
        Fila43(icono46(f.numero), f.nombre, f.detalle,
            if (f.proximamente) "PRÓXIMAMENTE" else "",
            if (f.proximamente) Rojo43 else Ambar41,
            alTocar = { nav.ir(f.numero) })
    }
}

/** Secciones 043 tal cual su imagen: 8 apartados, 2 columnas. */
@Composable
fun Secciones46(nav: Nav43) {
    Cuerpo43 {
        Fase46Core.apartados.chunked(2).forEach { par ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                par.forEach { a ->
                    val destacada = a.titulo == "Señales"
                    // Fase 48: mismo naranja/negro-gris, sin azul.
                    Placa43(Modifier.weight(1f).height(158.dp),
                        acento = Fase48Core.naranja,
                        alTocar = { nav.ir(a.numero) }) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()) {
                            Icon(icono46(a.numero), null,
                                tint = Fase48Core.naranja,
                                modifier = Modifier.size(46.dp))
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
            Placa43(Modifier.weight(1f).height(120.dp),
                acento = Fase48Core.naranja, alTocar = { nav.ir("049") }) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Filled.SmartToy, null, tint = Fase48Core.naranja,
                        modifier = Modifier.size(46.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text("AUTO TRADING", color = Crema42, fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text("PAPER PRIMERO · REAL BLOQUEADO", color = Suave43,
                            fontSize = 11.sp, maxLines = 2)
                    }
                    Text("›", color = Ambar41, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
            }
            Placa43(Modifier.weight(1f).height(120.dp),
                acento = Fase48Core.naranja, alTocar = { nav.ir("040") }) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Filled.Security, null, tint = Fase48Core.naranja,
                        modifier = Modifier.size(46.dp))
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
    }
}
