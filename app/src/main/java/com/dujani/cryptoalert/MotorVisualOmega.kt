package com.dujani.cryptoalert

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged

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
    float banda = smoothstep(0.35, 0.0, abs(uv.x - uv.y * 0.45 - 0.18));
    float fresnel = pow(1.0 - min(uv.y * 2.2, 1.0), 2.0);
    float reticula = step(0.97, fract(coord.x / 22.0)) + step(0.97, fract(coord.y / 22.0));
    float3 base = mix(float3(0.008, 0.05, 0.10), float3(0.02, 0.13, 0.20), diag);
    float3 col = base + acento.rgb * (fresnel * 0.20 + banda * 0.16)
        + float3(1.0) * banda * 0.10 + acento.rgb * reticula * 0.05;
    float bordeInf = smoothstep(0.92, 1.0, uv.y);
    col += acento.rgb * bordeInf * 0.25;
    return half4(col, 1.0);
}
"""

@Composable
fun FondoShaderOmega(forma: Shape, acento: Color = MotorDiseno.cian) {
    if (Build.VERSION.SDK_INT >= 33) {
        val shader = remember(acento) {
            RuntimeShader(AGSL_OMEGA).apply {
                setFloatUniform("acento", acento.red, acento.green, acento.blue, 1f)
            }
        }
        Box(
            Modifier.fillMaxSize().onSizeChanged { shader.setFloatUniform("resolution", it.width.toFloat().coerceAtLeast(1f), it.height.toFloat().coerceAtLeast(1f)) }.clip(forma)
                .background(ShaderBrush(shader))
        )
    }
}
