package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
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
