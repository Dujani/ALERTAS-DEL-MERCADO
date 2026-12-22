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

