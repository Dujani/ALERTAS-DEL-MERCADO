#!/usr/bin/env python3
"""Comparación visual captura (emulador CI) vs imagen de referencia.

Recorta el interior del teléfono de la referencia (sin marco ni fondo
exterior), redimensiona la captura a ese tamaño y mide SSIM, PSNR y
diferencia de color media por regiones (rejilla 4x6). Genera imagen de
superposición/diferencia y un informe JSON + Markdown. No afirma clon
perfecto: los datos reales difieren de los de ejemplo y la captura en
el RedMagic de Dujani es la prueba final.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

# Interior aproximado del teléfono en las láminas fase-por-fase
# (fracciones de ancho/alto, medido sobre las referencias).
RECORTE = (0.145, 0.055, 0.865, 0.945)


def cargar_referencia(ruta):
    img = Image.open(ruta).convert("RGB")
    w, h = img.size
    caja = (int(w * RECORTE[0]), int(h * RECORTE[1]),
            int(w * RECORTE[2]), int(h * RECORTE[3]))
    return img.crop(caja)


def ssim(a, b):
    a = a.astype(np.float64); b = b.astype(np.float64)
    c1, c2 = (0.01 * 255) ** 2, (0.03 * 255) ** 2
    mu_a, mu_b = a.mean(), b.mean()
    var_a, var_b = a.var(), b.var()
    cov = ((a - mu_a) * (b - mu_b)).mean()
    return float(((2 * mu_a * mu_b + c1) * (2 * cov + c2)) /
                 ((mu_a ** 2 + mu_b ** 2 + c1) * (var_a + var_b + c2)))


def psnr(a, b):
    mse = float(((a.astype(np.float64) - b.astype(np.float64)) ** 2).mean())
    return float("inf") if mse == 0 else 10 * math.log10(255 ** 2 / mse)


def comparar(captura_ruta, referencia_ruta, salida_dir, nombre):
    ref = cargar_referencia(referencia_ruta)
    cap = Image.open(captura_ruta).convert("RGB").resize(ref.size)
    a = np.asarray(cap); b = np.asarray(ref)
    gris_a = a.mean(axis=2); gris_b = b.mean(axis=2)
    # Diferencia de color media por regiones 4 columnas x 6 filas.
    regiones = []
    alto, ancho = gris_a.shape
    for fila in range(6):
        for col in range(4):
            y0, y1 = fila * alto // 6, (fila + 1) * alto // 6
            x0, x1 = col * ancho // 4, (col + 1) * ancho // 4
            dif = np.abs(a[y0:y1, x0:x1].astype(float) -
                         b[y0:y1, x0:x1].astype(float)).mean()
            regiones.append(round(float(dif), 2))
    # Superposición 50 % + diferencia amplificada lado a lado.
    mezcla = Image.blend(cap, ref, 0.5)
    dif_img = Image.fromarray(
        np.clip(np.abs(a.astype(int) - b.astype(int)) * 3, 0, 255).astype(np.uint8))
    lienzo = Image.new("RGB", (ref.width * 3, ref.height))
    lienzo.paste(cap, (0, 0)); lienzo.paste(mezcla, (ref.width, 0))
    lienzo.paste(dif_img, (ref.width * 2, 0))
    os.makedirs(salida_dir, exist_ok=True)
    lienzo.save(os.path.join(salida_dir, f"{nombre}-comparacion.jpg"), quality=88)
    return {
        "pantalla": nombre,
        "ssim": round(ssim(gris_a, gris_b), 4),
        "psnr_db": round(psnr(a, b), 2),
        "dif_color_media": round(float(np.abs(a.astype(float) - b.astype(float)).mean()), 2),
        "dif_por_regiones_4x6": regiones,
        "region_peor": max(regiones),
    }


def main():
    # Uso: comparar_visual.py <dir_capturas> <dir_referencias> <dir_salida>
    cap_dir, ref_dir, salida = sys.argv[1], sys.argv[2], sys.argv[3]
    mapa = {
        "INICIO": "fase01-inicio", "ALERTAS": "fase02-alertas",
        "NOTICIAS": "fase03-noticias", "INTERMERCADO": "fase04-intermercado",
        "RIESGOS": "fase05-anomalias", "IA": "fase06-analisis-ia",
        "VIGILANCIA": "fase07-vigilancia-24-7",
        "OPORTUNIDADES": "fase08-escenarios",
        "EVALUACION": "fase09-evaluacion",
        "CONSOLIDACION": "fase10-consolidacion",
    }
    resultados = []
    for seccion, ref_nombre in mapa.items():
        captura = os.path.join(cap_dir, f"{seccion}.png")
        referencia = os.path.join(ref_dir, f"{ref_nombre}.webp")
        if not os.path.exists(captura):
            resultados.append({"pantalla": seccion, "error": "sin captura"})
            continue
        resultados.append(comparar(captura, referencia, salida, seccion))
    os.makedirs(salida, exist_ok=True)
    with open(os.path.join(salida, "informe-visual.json"), "w") as f:
        json.dump(resultados, f, indent=2, ensure_ascii=False)
    lineas = ["# Comparación visual CI (emulador, nunca el teléfono de Dujani)", "",
              "| Pantalla | SSIM | PSNR dB | Dif. color media | Región peor |",
              "|---|---:|---:|---:|---:|"]
    for r in resultados:
        if "error" in r:
            lineas.append(f"| {r['pantalla']} | — | — | {r['error']} | — |")
        else:
            lineas.append(f"| {r['pantalla']} | {r['ssim']} | {r['psnr_db']} | "
                          f"{r['dif_color_media']} | {r['region_peor']} |")
    lineas += ["", "Datos reales frente a cifras de ejemplo de la referencia: "
               "SSIM/PSNR miden parecido, no perfección. La captura en el "
               "RedMagic es la prueba final."]
    with open(os.path.join(salida, "informe-visual.md"), "w") as f:
        f.write("\n".join(lineas) + "\n")
    print("\n".join(lineas))


if __name__ == "__main__":
    main()
