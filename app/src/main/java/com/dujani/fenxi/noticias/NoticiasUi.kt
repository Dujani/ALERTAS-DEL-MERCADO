// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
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
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color

fun colorEstado(estado: EstadoVerificacion): Color = when (estado) {
    EstadoVerificacion.CONFIRMADA -> Verde
    EstadoVerificacion.PARCIAL -> Cian
    EstadoVerificacion.EN_DESARROLLO -> Ambar
    EstadoVerificacion.NO_VERIFICADA -> TextoSuave
    EstadoVerificacion.DESMENTIDA -> Rojo
}

/** Reacción medida del primer activo enlazado con serie en caché. */
fun reaccionDeExpediente(state: UiState, e: Expediente): Double? {
    val noticiaEn = e.items.minOfOrNull {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    } ?: return null
    for (assetId in e.activos) {
        val velas = state.quotes[assetId]?.velas ?: continue
        if (velas.size < 2) continue
        val serie = velas.map { PuntoGrafico(it.tiempoEn, it.cierre) }
        reaccionPrecio(serie, noticiaEn)?.let { return it }
    }
    return null
}

