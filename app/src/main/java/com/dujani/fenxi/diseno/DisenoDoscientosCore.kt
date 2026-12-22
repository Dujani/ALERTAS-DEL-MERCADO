// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
// Fase 40 opcion 3: imagenes 200% 001-048 pixel por pixel con assets
// exactos, mismo fondo/relieve/cristal/graficas/animaciones.
// HEX medidos de pixeles 001-inicio (1152x2048): fondo #000617/#00091A,
// panel #000C1F, cian #22C8EE, verde #22F05E, rojo #FF2E35.
object DisenoDoscientosCore {
    val pantallas200 = listOf(
        "001-inicio","002-radar","003-mercados","004-detalle-activo","005-senal-ia",
        "006-alertas","007-reglas-alerta","008-detalle-alerta","009-seguimiento",
        "010-noticias","011-expediente","012-declaraciones","013-ballenas",
        "014-proveedores-ballenas","015-intermercado","016-matriz-correlaciones",
        "017-divergencias","018-contagio","019-riesgos","020-anomalias","021-flujos",
        "022-calendario","023-ia","024-modos-ia","025-evidencias-ia","026-escenarios",
        "027-oportunidades","028-simulador","029-evaluacion","030-aciertos-fallos",
        "031-calibracion","032-aprendizaje","033-vigilancia","034-backend",
        "035-push-fcm","036-autodiagnostico","037-fuentes","038-ajustes",
        "039-actualizacion","040-seguridad","041-manual","042-consolidacion",
        "043-secciones","044-ia-en-la-nube","045-flujo-etf","046-regiones-sentimiento",
        "047-calendario-banxico-bls-inegi","048-marca-botones-extra"
    )
    // Salida/entrada opcion 3
    val salio = listOf("fondo plano anterior", "paneles sin glow 200%")
    val entro = listOf(
        "textura exacta mapa/circuito de 001", "globo exacto de 001",
        "fondo animado particulas/barrido", "cristal con borde luminoso 200%"
    )
}
