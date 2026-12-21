package com.dujani.cryptoalert

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
    float3 base = mix(float3(0.030, 0.026, 0.022), float3(0.105, 0.088, 0.070), diag);
    float3 col = base + acento.rgb * (fresnel * 0.34 + banda * 0.22 + foco * 0.30)
        + float3(0.95, 0.55, 0.18) * focoInf * 0.14
        + float3(1.0) * banda * 0.14 + acento.rgb * reticula * 0.07
        + acento.rgb * puntos * 0.10;
    col *= 0.55 + 0.45 * vineta;
    float bordeInf = smoothstep(0.90, 1.0, uv.y);
    col += acento.rgb * bordeInf * 0.38;
    float bordeSup = smoothstep(0.06, 0.0, uv.y);
    col += float3(1.0) * bordeSup * 0.18 + acento.rgb * bordeSup * 0.25;
    return half4(col, 0.94);
}
"""

// Fase 49: UN solo RuntimeShader compartido para toda la app.
// Antes cada placa creaba el suyo (decenas por pantalla) y al
// entrar a varias secciones la app se detenia en el RedMagic.
private val shaderCompartido49: RuntimeShader? by lazy {
    if (Build.VERSION.SDK_INT >= 33) runCatching {
        RuntimeShader(AGSL_OMEGA).apply {
            setFloatUniform("resolution", 512f, 512f)
            setFloatUniform("acento", 0.91f, 0.52f, 0.20f, 1f)
        }
    }.getOrNull() else null
}

@Composable
fun FondoShaderOmega(forma: Shape, acento: Color = MotorDiseno.cian) {
    val shader = shaderCompartido49
    if (Build.VERSION.SDK_INT >= 33 && shader != null) {
        Box(Modifier.fillMaxSize().clip(forma)
            .background(ShaderBrush(shader)))
    }
}
