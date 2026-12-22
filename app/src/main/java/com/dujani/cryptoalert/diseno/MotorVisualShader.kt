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
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape

// Motor visual propio OMEGA (fase 17): shader AGSL real compilado en la
// APK (cristal/metal, fresnel, brillo especular, micro-retícula y glow).
// Android 13+ (RedMagic Android 16); en versiones anteriores respaldo
// seguro al relieve multicapa Compose. Sin dependencia externa: Haze
// 2.3 exige compileSdk 37.1 y el proyecto usa 36 (verificado en su
// changelog oficial 2026-12-16), por lo que no se descarga algo
// incompatible; este motor se implementa y se usa en PanelOmega.
private const val AGSL_OMEGA = """
uniform float2 resolution;
uniform float4 acento;
half4 main(float2 coord) {
    float2 uv = coord / resolution;
    float diag = smoothstep(0.0, 1.0, uv.x * 0.65 + (1.0 - uv.y) * 0.35);
    float banda = smoothstep(0.30, 0.0, abs(uv.x - uv.y * 0.45 - 0.16));
    float fresnel = pow(1.0 - min(uv.y * 2.4, 1.0), 2.0);
    float foco = smoothstep(0.85, 0.0, distance(uv, float2(0.22, 0.0)));
    float focoInf = smoothstep(0.9, 0.0, distance(uv, float2(0.85, 1.05)));
    float reticula = step(0.97, fract(coord.x / 22.0)) + step(0.97, fract(coord.y / 22.0));
    float puntos = step(0.93, fract(coord.x / 18.0)) * step(0.93, fract(coord.y / 18.0));
    float vineta = smoothstep(1.15, 0.35, distance(uv, float2(0.5, 0.45)));
    // Fase 61: interior gris/negro como antes, sin tinte naranja.
    // El naranja vive solo en el contorno de la placa (borde
    // Compose), nunca en el fondo: luz neutra gris azulada.
    float3 base = mix(float3(0.0, 0.0, 0.0), float3(0.018, 0.018, 0.020), diag); // Fase 75: negro brillante
    float3 luz = float3(0.85, 0.90, 0.95);
    float3 col = base + luz * (fresnel * 0.10 + banda * 0.09 + foco * 0.07)
        + luz * focoInf * 0.02
        + float3(1.0) * reticula * 0.015
        + float3(1.0) * puntos * 0.02;
    col *= 0.60 + 0.40 * vineta;
    float bordeInf = smoothstep(0.90, 1.0, uv.y);
    col += luz * bordeInf * 0.04;
    float bordeSup = smoothstep(0.06, 0.0, uv.y);
    col += float3(1.0) * bordeSup * 0.14;
    return half4(col, 1.0);
}
"""

// Fase 49: UN solo RuntimeShader compartido para toda la app.
// Antes cada placa creaba el suyo (decenas por pantalla) y al
// entrar a varias secciones la app se detenia en el RedMagic.
private val shaderCompartido49: RuntimeShader? by lazy {
    if (Build.VERSION.SDK_INT >= 33) runCatching {
        RuntimeShader(AGSL_OMEGA).apply {
            setFloatUniform("resolution", 512f, 512f)
            setFloatUniform("acento", 0.85f, 0.90f, 0.95f, 1f) // Fase 61: neutro
        }
    }.getOrNull() else null
}

@Composable
fun BoxScope.FondoShaderOmega(forma: Shape, acento: Color = MotorDiseno.cian) {
    val shader = shaderCompartido49
    if (Build.VERSION.SDK_INT >= 33 && shader != null) {
        // Fase 59: matchParentSize, nunca fillMaxSize: el fondo
        // no debe estirar la tarjeta ni la ventana de instalar
        // a todo el alto (quedaba recortada/vacia en la captura).
        Box(Modifier.matchParentSize().clip(forma)
            .background(ShaderBrush(shader)))
    }
}
