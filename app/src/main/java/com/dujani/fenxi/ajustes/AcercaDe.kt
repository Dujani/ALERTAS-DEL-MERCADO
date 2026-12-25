// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*
import com.dujani.fenxi.R

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Fase 56 (anadido): ACERCA DE debajo de Seguridad en Ajustes.
 * Cabecera centrada con icono industrial, nombre y version real
 * instalada; licencias con texto justificado, placas, relieve y
 * colores industriales, sin excepcion.
 */
object AcercaDe56 {
    val licencias: List<Pair<String, String>> = listOf(
        "ANDROIDX Y JETPACK COMPOSE" to
            "Bibliotecas de interfaz, ciclo de vida, Room, DataStore y " +
            "WorkManager de Google, bajo licencia Apache 2.0. Se usan tal " +
            "cual, sin modificar su codigo fuente.",
        "KOTLIN Y CORRUTINAS" to
            "Lenguaje y concurrencia de JetBrains, bajo licencia Apache " +
            "2.0. Todo el codigo propio de la aplicacion esta escrito en " +
            "Kotlin con Jetpack Compose.",
        "OKHTTP" to
            "Cliente de red de Square para WebSocket y peticiones HTTP, " +
            "bajo licencia Apache 2.0.",
        "FIREBASE CLOUD MESSAGING" to
            "Notificaciones push de Google, bajo licencia Apache 2.0 y " +
            "las condiciones de uso de Firebase. Sin servidor emisor no " +
            "hay push con la aplicacion cerrada, y asi se declara.",
        "ML KIT DE GOOGLE" to
            "Traduccion e identificacion de idioma en el dispositivo, " +
            "bajo las condiciones de uso de Google ML Kit. El texto se " +
            "procesa en el telefono siempre que el modelo esta descargado.",
        "HAZE" to
            "Motor de cristal y desenfoque de Chris Banes, bajo licencia " +
            "Apache 2.0, usado en las placas industriales de la interfaz.",
        "SCENEVIEW Y FILAMENT" to
            "Motor de render 3D de SceneView sobre Filament de Google, " +
            "bajo licencia Apache 2.0, para el globo y los relieves.",
        "ICONOS MATERIAL" to
            "Iconografia Material Symbols de Google, bajo licencia " +
            "Apache 2.0, dentro de placas industriales con relieve.",
        "MOTORES IA LOCALES" to
            "llama.cpp (MIT), ONNX Runtime de Microsoft (MIT), " +
            "ExecuTorch de PyTorch (BSD) y catalogo MLC LLM de " +
            "mlc-ai (Apache 2.0), cada uno bajo su licencia. Los " +
            "modelos descargados (Phi, Qwen, Gemma, Llama, Mistral) " +
            "conservan la licencia de su creador.",
        "DAY-TRADER-SKILL (MIT)" to
            "La idea de la maquina del tiempo (simular la " +
            "entrada, el objetivo y el stop ya calculados " +
            "contra las sesiones anteriores del propio " +
            "activo) se inspira en " +
            "Jakeschincariol/day-trader-skill, licencia MIT, " +
            "copyright 2026 Jake Schincariol. El codigo de " +
            "FENXI es propio; se cita la atribucion MIT " +
            "como pide su licencia.",
        "FĒNXĪ" to
            "© 2026 Dujani. Todos los derechos reservados. Sin " +
            "permiso escrito de Dujani no se puede copiar, " +
            "modificar ni redistribuir esta aplicacion ni su codigo.",
        "DATOS Y FUENTES" to
            "Precios, noticias y tasas proceden de las fuentes publicas " +
            "y proveedores que la propia aplicacion identifica en cada " +
            "apartado, sujetos a sus condiciones de uso y limites. Ningun " +
            "dato se inventa: sin fuente verificada se muestra SIN DATO."
    )
}

@Composable
fun PanelAcercaDe56() {
    val ctx = LocalContext.current
    var licenciaAbierta by remember {
        mutableStateOf<Pair<String, String>?>(null) }
    val version = remember {
        runCatching {
            val p = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            "${p.versionName} · codigo ${p.longVersionCode}"
        }.getOrDefault("SIN DATO")
    }
    Placa43(Modifier.fillMaxWidth()) { Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Fase 85: icono zorro tal cual dentro de la app.
        Image(painterResource(R.drawable.icono_zorro85), null,
            Modifier.size(96.dp))
        Text("FĒNXĪ", color = Crema42, fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text("© 2026 DUJANI · TODOS LOS DERECHOS RESERVADOS", color = Ambar41, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("SEÑALES INTELIGENTES", color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("VERSIÓN $version", color = Suave43, fontSize = 12.sp,
            textAlign = TextAlign.Center)
        Text("Aplicacion de seguimiento de mercados con datos reales, " +
            "evidencias y riesgos declarados. Las senales son hipotesis " +
            "calculadas, nunca recomendaciones de compra o venta ni " +
            "certezas de resultado.",
            color = Suave43, fontSize = 12.sp, textAlign = TextAlign.Justify,
            modifier = Modifier.fillMaxWidth())
    } }
    Etiqueta43("LICENCIAS", Ambar41, 13)
    AcercaDe56.licencias.forEach { (nombre, texto) ->
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(nombre, color = Crema42, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(texto, color = Suave43, fontSize = 12.sp,
                textAlign = TextAlign.Justify, modifier = Modifier.fillMaxWidth())
            // Fase 62: cada licencia se abre en su ventana industrial.
            Chip43("VER LICENCIA EN VENTANA",
                modifier = Modifier.fillMaxWidth()) {
                licenciaAbierta = nombre to texto }
        } }
    }
    licenciaAbierta?.let { (nombre, texto) ->
        Dialog(onDismissRequest = { licenciaAbierta = null }) {
            Placa43(Modifier.fillMaxWidth()) { Column(
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(nombre, color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Text(texto, color = Suave43, fontSize = 13.sp,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth())
                Chip43("CERRAR", modifier = Modifier.fillMaxWidth()) {
                    licenciaAbierta = null }
            } }
        }
    }
}
