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
// Fase 44: acabado realista metalico. Inventario de detalle
// medido en la imagen 001 cobre (1152x2048) y aplicado a las 48.
object AcabadoMetalicoCore {
    val detalle001 = listOf(
        "fondo negro #050403 con resplandor ambar superior",
        "panel interior #1B1918 con textura metal exacta de 001",
        "doble bisel: luz superior #FFE2B8, sombra inferior negra",
        "hebillas en L en esquinas con tornillo cupula y ranura",
        "velocimetro 50 segmentos rojo-ambar-verde con glow y aros",
        "aguja ambar con filo blanco y buje tornillo",
        "monedas BTC/ETH/SOL exactas recortadas de 001",
        "boton ambar #FD8B29 con especular y marco metalico",
        "titulo metalico degradado crema-cobre con sombra ambar"
    )
    val motores = listOf(
        "Textura exacta 001" to "textura_metal44 en cada placa",
        "AGSL RuntimeShader" to "FondoShaderOmega en cada placa",
        "Haze 1.7.0" to "cristal/blur paneles (Escena3DOmega)",
        "SceneView 4.18.0 + Filament" to "3D PBR dentro de la APK",
        "Canvas relieve" to "bisel, hebilla, tornillo, especular"
    )
    val salio = listOf("contornos planos fase43", "superficie plana sin textura",
        "botones planos", "velocimetro de 5 bloques planos", "fondo marron")
    val entro = listOf("acabado metalico realista en las 48 pantallas",
        "fondo negro", "hebillas y tornillos realistas",
        "velocimetro segmentado con relieve")
}
