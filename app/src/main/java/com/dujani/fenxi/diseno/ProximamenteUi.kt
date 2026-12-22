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
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Fase 19 (orden 2026-12-18 20:29): todo botón/menú/opción sin
// función real lleva «PRÓXIMAMENTE» en rojo debajo del nombre,
// presente y pulsable (no desactivado), y arriba dentro de su
// pantalla el motivo exacto. Sin leyenda si la función es real; al
// conectar la función, la leyenda se retira.

/** Leyenda roja bajo el nombre de lo aún no conectado. */
@Composable
fun LeyendaProximamente() {
    Text(
        "PRÓXIMAMENTE", color = Rojo, fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp
    )
}

