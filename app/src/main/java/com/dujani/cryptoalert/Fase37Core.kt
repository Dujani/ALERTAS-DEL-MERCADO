package com.dujani.cryptoalert

// Fase 37: inventario de las imagenes fase02 del ZIP (1008x2240) y
// recreacion total de fase01-inicio. Colores HEX medidos de pixeles:
// fondo #000C18, panel #071826/#0C2432, cian #22C8EE, verde #22F05E,
// rojo #FF2E35, ambar #FFC02E, naranja #FF7A00, azul #2E9BFF.
// Entra: Centro de Alertas (niveles/puntuacion/resumen/activas),
// Reglas (precio/variacion/volumen/enfriamiento), Detalle (grafico/
// evidencias/desglose) y Seguimiento (linea de tiempo 6 hitos).
// Sale de Inicio: globo 3D y cuadro negro (no estan en la imagen).
val IMAGENES_FASE37 = listOf(
    "fase01-inicio", "fase02-alertas", "fase02-reglas",
    "fase02-detalle-alerta", "fase02-seguimiento"
)

fun etiquetaHito37(minutos: Int): String = when {
    minutos < 60 -> "+$minutos MINUTOS"
    minutos == 60 -> "+60 MINUTOS"
    minutos < 1440 -> "+${minutos / 60} HORAS"
    else -> "+24 HORAS"
}

fun estadoHito37(s: SeguimientoEntity, ahora: Long): String = when {
    s.precio != null -> "COMPLETADO"
    ahora >= s.programadaPara -> "EN CURSO"
    else -> "PENDIENTE"
}
