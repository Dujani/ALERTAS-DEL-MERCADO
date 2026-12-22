// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Fase 54: iconos de campana con el mismo diseño industrial
 *  de la aplicacion en todas partes (cabecera, barra inferior,
 *  Secciones y filas de alertas): placa octogonal de metal
 *  oscuro, textura de acero, marco mecanizado con hebillas y
 *  tornillos, contorno del tema y campana ambar con relieve.
 *  Nada de campana plana generica. */
@Composable
fun CampanaIndustrial54(tam: Int = 40, activa: Boolean = true) {
    Box(Modifier.tamanoContorno69(tam)
        .shadow(7.dp, forma42Chica, spotColor = Color.Black.copy(alpha = .85f))
        .clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.superficieElevada,
            IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.7f)
        MarcoMetal44(forma42Chica)
        // Relieve: sombra de la campana desplazada y campana ambar.
        Icon(Icons.Filled.Notifications, null,
            tint = Color.Black.copy(alpha = .65f),
            modifier = Modifier.size((tam * .58f).dp))
        Icon(Icons.Filled.Notifications, "ALERTAS",
            tint = if (activa) Color(0xFFFFB35C) else Suave43,
            modifier = Modifier.size((tam * .54f).dp))
    }
}
