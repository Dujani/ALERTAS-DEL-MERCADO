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
        "NOMBRE ALERTAS DEL MERCADO",
        "REPOSITORIO ALERTAS-DEL-MERCADO",
        "ACTUALIZACION ALPHA BETA RELEASE ESTABLE SIN EXCEPCION",
        "SECCIONES INDUSTRIAL SIN AZUL VERDOSO"
    )
    const val radarSinContorno = true
    const val fondoAmpliadoAlPanel = true
    const val destinoCampana = "006"

    /** La insignia de la campana cuenta alertas disparadas;
     *  esas mismas deben verse en la pantalla de alertas. */
    fun insigniaCampana51(disparadas: Int): Int = disparadas.coerceAtLeast(0)

    fun disparadasVisibles51(filtro: String): Boolean =
        filtro == "Todas" || filtro == "Disparadas"

    /** Canal de la release, sin excepcion: Alpha, Beta,
     *  Release o Estable segun etiqueta, nombre o notas. */
    fun canal51(etiqueta: String, nombre: String = "", notas: String = ""): String {
        val t = "$etiqueta $nombre $notas".lowercase()
        return when {
            "alpha" in t || "alfa" in t -> "ALPHA"
            "beta" in t -> "BETA"
            "estable" in t || "stable" in t -> "ESTABLE"
            else -> "RELEASE"
        }
    }

    /** Tamano legible de la version nueva. */
    fun tamano51(bytes: Long): String = when {
        bytes <= 0 -> "SIN DATO"
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(java.util.Locale.US, "%.1f MB", bytes / 1048576.0)
    }

    /** Avisarme desactivado: no avisa hasta comprobar a mano. */
    fun debeAvisar51(avisarme: Boolean, comprobacionManual: Boolean): Boolean =
        avisarme || comprobacionManual
}
