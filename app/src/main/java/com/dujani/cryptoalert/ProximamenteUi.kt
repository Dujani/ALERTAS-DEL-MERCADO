package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

/** Aviso superior dentro de la pantalla pendiente, con motivo exacto. */
@Composable
fun BannerProximamente(titulo: String, motivo: String) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Rojo.copy(alpha = 0.10f))
            .border(1.dp, Rojo.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            "PRÓXIMAMENTE · $titulo", color = Rojo, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(motivo, color = Texto, fontSize = 12.sp, lineHeight = 16.sp)
    }
}
