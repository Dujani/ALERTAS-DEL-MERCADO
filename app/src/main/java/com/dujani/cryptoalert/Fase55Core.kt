package com.dujani.cryptoalert

/** Fase 55: ventana compacta, huella automatica, SOL en Inicio,
 *  Secciones (Manual abajo centrado) e icono completo. */
object Fase55Core {
    // Ventana de actualizacion: 60 % menos alta que a pantalla
    // completa; tope duro en dp y novedades con scroll.
    const val ventanaAltoMaxDp = 430
    const val novedadesAltoMaxDp = 110
    // Secciones: Auto/Seguridad mismo alto que Senales/Mercado.
    const val botonSeccionAltoDp = 158
    const val manualAltoDp = 110
    // Icono principal/escritorio: simbolo al 50 % del lienzo,
    // completo con fondo industrial (antes 61 % sin fondo).
    const val iconoFraccion = 0.50f
    val seccionesSinManual = setOf("001", "006", "038", "041")
}
