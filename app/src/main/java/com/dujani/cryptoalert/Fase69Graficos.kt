// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

/**
 * Fase 69, graficos con Clonacion pro universal desde la
 * primera imagen de Dujani (marco de cobre con tornillos,
 * rejilla tenue, velas brillantes verdes/rojas con mecha,
 * linea de media cobre y botones 5M 15M 30M 1H 4H 1D 1S
 * 1MES). Mismo diseno de barras en tarjetas y al abrir un
 * activo, completo, en todos los apartados con graficas.
 *
 * Sincronizacion: la ultima barra es la del tiempo elegido
 * en curso segun la hora real del mercado; crece con la
 * fraccion transcurrida de ese tiempo y cambia a la
 * siguiente barra al completarse (5M a los 5 minutos, 15M a
 * los 15, y asi con cada tiempo; 1MES = 30 dias).
 */
object Fase69GrafCore {
    val tiempos = listOf("5M", "15M", "30M", "1H", "4H", "1D", "1S", "1MES")

    fun duracionMs69(tiempo: String): Long = when (tiempo.uppercase()) {
        "5M" -> 5 * 60_000L
        "15M" -> 15 * 60_000L
        "30M" -> 30 * 60_000L
        "1H" -> 60 * 60_000L
        "4H" -> 4 * 60 * 60_000L
        "1D" -> 24 * 60 * 60_000L
        "1S" -> 7 * 24 * 60 * 60_000L
        "1MES" -> 30 * 24 * 60 * 60_000L
        else -> 15 * 60_000L
    }

    /** Inicio de la barra en curso, alineado a la hora real. */
    fun inicioBarra69(ahoraMs: Long, tiempo: String): Long {
        val d = duracionMs69(tiempo)
        return ahoraMs - Math.floorMod(ahoraMs, d)
    }

    /** Fraccion 0-1 transcurrida de la barra en curso. */
    fun fraccionBarra69(ahoraMs: Long, tiempo: String): Float {
        val d = duracionMs69(tiempo)
        return (Math.floorMod(ahoraMs, d).toFloat() / d).coerceIn(0f, 1f)
    }

    /** Milisegundos para que la barra se complete y cambie. */
    fun restanteMs69(ahoraMs: Long, tiempo: String): Long =
        duracionMs69(tiempo) - Math.floorMod(ahoraMs, duracionMs69(tiempo))
}
