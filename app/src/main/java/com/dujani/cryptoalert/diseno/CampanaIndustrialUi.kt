package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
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
