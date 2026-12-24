// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados

import com.dujani.fenxi.*
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Fase 88: listas de mercados en todos los apartados, como la
 * imagen: 5 alcistas y 5 bajistas, rotando cada 10 segundos
 * por TODOS los activos con cotizacion real, sin importar el
 * porcentaje (no solo los extremos: la rotacion recorre la
 * lista completa ordenada, pagina de 5 en 5). Mismo diseno de
 * filas de acciones (FilaActivo43, placas, relieve y colores).
 * Sin cotizacion no se inventa: ese activo no entra.
 */
object Listas88 {
    const val ROTACION_MS = 10_000L
    const val POR_PAGINA = 5

    // Fase 123: la direccion de la lista es la MISMA que
    // muestra la tarjeta (senalIA39: COMPRA/LARGO alcista,
    // VENTA/CORTO bajista), no solo la variacion 24 h. Antes
    // un activo con variacion negativa pero senal alcista
    // (captura MSTR -15.02 % COMPRA/LARGO) salia en BAJISTAS.
    // Ahora BAJISTAS trae solo bajistas y ALCISTAS solo
    // alcistas, ordenados por fuerza y confianza reales.
    private fun conSenal(defs: List<AssetDef>,
                 quotes: Map<String, Quote>) =
        defs.distinctBy { it.simbolo.uppercase() }
            .mapNotNull { def ->
                com.dujani.fenxi.ia.senalIA39(def, quotes[def.id])
                    ?.let { def to it } }

    fun alcistas(defs: List<AssetDef>,
                 quotes: Map<String, Quote>): List<AssetDef> =
        conSenal(defs, quotes).filter { it.second.alcista }
            .sortedWith(compareByDescending<Pair<AssetDef,
                com.dujani.fenxi.ia.SenalIA39>> { it.second.fuerza }
                .thenByDescending { it.second.confianza })
            .map { it.first }

    fun bajistas(defs: List<AssetDef>,
                 quotes: Map<String, Quote>): List<AssetDef> =
        conSenal(defs, quotes).filter { !it.second.alcista }
            .sortedWith(compareByDescending<Pair<AssetDef,
                com.dujani.fenxi.ia.SenalIA39>> { it.second.fuerza }
                .thenByDescending { it.second.confianza })
            .map { it.first }

    /** Pagina rotando: recorre todos, sin importar el %. */
    fun pagina(lista: List<AssetDef>, paso: Int): List<AssetDef> {
        if (lista.isEmpty()) return emptyList()
        val paginas = (lista.size + POR_PAGINA - 1) / POR_PAGINA
        val indice = ((paso % paginas) + paginas) % paginas
        return lista.drop(indice * POR_PAGINA).take(POR_PAGINA)
    }
}

@Composable
fun ListasAlcistasBajistas88(
    titulo: String,
    defs: List<AssetDef>,
    quotes: Map<String, Quote>,
    alTocar: (AssetDef) -> Unit
) {
    var paso by remember(titulo) { mutableIntStateOf(0) }
    LaunchedEffect(titulo) {
        while (true) { delay(Listas88.ROTACION_MS); paso++ }
    }
    // Fase 97: rotacion 5+5 al momento sin recalcular todo
    // en cada recomposicion; solo al cambiar cotizaciones.
    val alc = remember(defs.size, quotes) {
        Listas88.alcistas(defs, quotes) }
    val baj = remember(defs.size, quotes) {
        Listas88.bajistas(defs, quotes) }
    if (alc.isEmpty() && baj.isEmpty()) return
    Etiqueta43(titulo + " · 5 ALCISTAS + 5 BAJISTAS · ROTA 10 S",
        Ambar41, 12)
    if (alc.isNotEmpty()) {
        Text("▲ ALCISTAS (" + alc.size + " CON COTIZACION REAL)",
            color = Verde43, fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold)
        Listas88.pagina(alc, paso).forEach { def ->
            TarjetaMercado97(def, quotes[def.id]) { alTocar(def) }
        }
    }
    if (baj.isNotEmpty()) {
        Text("▼ BAJISTAS (" + baj.size + " CON COTIZACION REAL)",
            color = Rojo43, fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold)
        Listas88.pagina(baj, paso).forEach { def ->
            TarjetaMercado97(def, quotes[def.id]) { alTocar(def) }
        }
    }
    Spacer(Modifier.height(2.dp))
}
