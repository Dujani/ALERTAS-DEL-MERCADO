package com.dujani.cryptoalert

/** Fase 51: radar sin contorno con el fondo ampliado a todo
 *  el panel y campana de alertas funcional. */
object Fase51Core {
    val puntos = listOf(
        "CONTAGIO CON EL MISMO DISENO DE RADAR QUE ANOMALIAS",
        "RADAR SIN CONTORNO DEL CIRCULO EN CONTAGIO Y ANOMALIAS",
        "FONDO DEL RADAR AMPLIADO A TODO EL CONTORNO DEL PANEL",
        "CAMPANA DE ALERTAS FUNCIONAL PARA VER LAS DISPARADAS",
        "ALERTAS DISPARADAS LISTADAS Y TOCABLES EN ALERTAS",
        "FIREBASE INTEGRADO PROYECTO ALERTAS DE MERCADO",
        "NOMBRE ALERTAS DEL MERCADO"
    )
    const val radarSinContorno = true
    const val fondoAmpliadoAlPanel = true
    const val destinoCampana = "006"

    /** La insignia de la campana cuenta alertas disparadas;
     *  esas mismas deben verse en la pantalla de alertas. */
    fun insigniaCampana51(disparadas: Int): Int = disparadas.coerceAtLeast(0)

    fun disparadasVisibles51(filtro: String): Boolean =
        filtro == "Todas" || filtro == "Disparadas"
}
