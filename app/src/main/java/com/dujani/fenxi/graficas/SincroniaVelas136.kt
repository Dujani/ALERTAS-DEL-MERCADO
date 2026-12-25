// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import com.dujani.fenxi.UiState
import com.dujani.fenxi.ballenas.TipoMovimiento
import com.dujani.fenxi.nucleo.AssetDef

/**
 * Fase 136: informacion sincronizada en TODAS las velas.
 * Noticias y ballenas reales se colocan en la vela de su
 * hora real (pasada o principal); la IA reciente del
 * activo va en la vela activa. Algoritmos y aprendizaje
 * se calculan en segundo plano en Grafico43 y entran por
 * la misma via. Sin fuente real no se inventa: fondos/ETF
 * y derivados siguen sin dato hasta que una fuente los de,
 * y cartera fria solo si la fuente lo declara en texto.
 */
object SincroniaVelas136 {

    /** Vela a la que pertenece una hora real, o null si
     *  cae fuera del tramo visible (no se desplaza a otra
     *  vela inventando la pertenencia). */
    fun indiceVelaParaHora(
        velas: List<VelaOHLCV>, horaEn: Long
    ): Int? {
        if (velas.isEmpty() || horaEn <= 0) return null
        if (horaEn < velas.first().tiempoEn) return null
        val duracion = if (velas.size >= 2)
            (velas.last().tiempoEn -
                velas[velas.size - 2].tiempoEn)
                .takeIf { it > 0 } ?: 0L
        else 0L
        if (duracion > 0 &&
            horaEn >= velas.last().tiempoEn + duracion)
            return null
        return velas.indices.lastOrNull {
            velas[it].tiempoEn <= horaEn }
    }

    fun externasDesdeEstado(
        estado: UiState?, def: AssetDef?,
        velas: List<VelaOHLCV>
    ): List<BotonesFlotantes130.SenalExterna130> {
        if (estado == null || def == null ||
            velas.isEmpty()) return emptyList()
        val senales =
            mutableListOf<BotonesFlotantes130.SenalExterna130>()
        // Compra/venta por noticia: expedientes reales del
        // activo, tono real y hora real de publicacion.
        estado.expedientes.filter { e ->
            def.id in e.activos ||
                e.titulo.contains(def.simbolo, true) ||
                e.titulo.contains(def.nombre, true)
        }.forEach { e ->
            val tipo = when (e.tono) {
                "Positivo" ->
                    BotonesFlotantes130.Tipo.NOTICIA_COMPRA
                "Negativo" ->
                    BotonesFlotantes130.Tipo.NOTICIA_VENTA
                else -> null
            } ?: return@forEach
            val hora = e.items.maxOfOrNull { it.publicadoEn }
                ?.takeIf { it > 0 }
                ?: e.ultimaPublicacionEn
            val indice = indiceVelaParaHora(velas, hora)
                ?: return@forEach
            senales += BotonesFlotantes130.SenalExterna130(
                tipo, indice,
                "noticia " + e.fuentes.joinToString(", "))
        }
        // Ballenas reales ya cargadas por la aplicacion:
        // compra/venta grande, hacia/desde exchange y
        // cartera fria solo declarada por la fuente.
        estado.flujos?.movimientos.orEmpty()
            .filter { it.assetId == def.id }
            .forEach { m ->
                val texto = listOfNotNull(m.origen, m.destino,
                    m.detalle).joinToString(" ").lowercase()
                val fria = "cartera fría" in texto ||
                    "cartera fria" in texto ||
                    "billetera fría" in texto ||
                    "billetera fria" in texto ||
                    "cold wallet" in texto
                val tipo = when {
                    fria && (m.tipo ==
                        TipoMovimiento.DESDE_EXCHANGE ||
                        m.tipo ==
                        TipoMovimiento.TRANSFERENCIA) ->
                        BotonesFlotantes130.Tipo
                            .BALLENA_A_CARTERA_FRIA
                    fria && m.tipo ==
                        TipoMovimiento.HACIA_EXCHANGE ->
                        BotonesFlotantes130.Tipo
                            .BALLENA_SALE_CARTERA_FRIA
                    m.tipo == TipoMovimiento.COMPRA_GRANDE ->
                        BotonesFlotantes130.Tipo.COMPRA_BALLENA
                    m.tipo == TipoMovimiento.VENTA_GRANDE ->
                        BotonesFlotantes130.Tipo.VENTA_BALLENA
                    m.tipo == TipoMovimiento.HACIA_EXCHANGE ->
                        BotonesFlotantes130.Tipo
                            .BALLENA_A_EXCHANGE
                    m.tipo == TipoMovimiento.DESDE_EXCHANGE ->
                        BotonesFlotantes130.Tipo
                            .BALLENA_SALE_EXCHANGE
                    else -> null
                } ?: return@forEach
                val indice = indiceVelaParaHora(velas, m.horaEn)
                    ?: return@forEach
                senales += BotonesFlotantes130.SenalExterna130(
                    tipo, indice, "ballenas " + m.fuente)
            }
        // IA disponible reciente de este activo, en la vela
        // activa; sin analisis reciente no se inventa.
        estado.iaAnalisis?.takeIf {
            it.assetId == def.id &&
                System.currentTimeMillis() - it.generadoEn <
                    2L * 3600_000
        }?.let { ia ->
            val tipo = when {
                ia.puntuacion >= 18 ->
                    BotonesFlotantes130.Tipo.IA_COMPRA
                ia.puntuacion <= -18 ->
                    BotonesFlotantes130.Tipo.IA_VENTA
                else -> null
            }
            if (tipo != null) senales +=
                BotonesFlotantes130.SenalExterna130(
                    tipo, velas.lastIndex,
                    "IA " + ia.proveedor + " " + ia.modelo)
        }
        return senales.distinctBy {
            it.indiceVela to it.tipo }
    }
}
