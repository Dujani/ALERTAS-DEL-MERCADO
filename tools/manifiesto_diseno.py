#!/usr/bin/env python3
"""Manifiesto por diseño: mide cada imagen de referencia (HEX dominantes,
geometría, glow, sombras y material estimado) y escribe el manifiesto."""
import os, sys
import numpy as np
from PIL import Image

def hexc(rgb):
    return "#%02X%02X%02X" % tuple(int(round(c)) for c in rgb)

def medir(ruta):
    im = Image.open(ruta).convert("RGB")
    w, h = im.size
    small = im.resize((min(w, 360), max(1, int(h * min(w, 360) / w))))
    a = np.asarray(small).astype(np.float32)
    px = a.reshape(-1, 3)
    # Colores dominantes por cuantización a 32 niveles por canal
    q = (px // 32).astype(int)
    claves, conteos = np.unique(q, axis=0, return_counts=True)
    orden = np.argsort(-conteos)
    dominantes = []
    for i in orden[:6]:
        mascara = np.all(q == claves[i], axis=1)
        dominantes.append((hexc(px[mascara].mean(axis=0)),
                           round(100 * conteos[i] / len(px), 1)))
    lum = px.mean(axis=1)
    glow = round(100 * float((lum > 180).mean()), 2)          # píxeles brillantes
    sombra = round(100 * float((lum < 18).mean()), 2)         # píxeles casi negros
    satur = (px.max(axis=1) - px.min(axis=1))
    neon = round(100 * float(((satur > 90) & (lum > 60)).mean()), 2)
    # Geometría: caja del contenido no-fondo (lum > 25) en % del lienzo
    gris = a.mean(axis=2)
    ys, xs = np.where(gris > 25)
    if len(xs):
        geo = (round(100*xs.min()/a.shape[1],1), round(100*ys.min()/a.shape[0],1),
               round(100*xs.max()/a.shape[1],1), round(100*ys.max()/a.shape[0],1))
    else:
        geo = (0, 0, 100, 100)
    material = ("cristal neón con glow" if neon > 2 and glow > 1 else
                "cristal oscuro" if sombra > 40 else "superficie oscura mate")
    return w, h, dominantes, glow, sombra, neon, geo, material

def main(carpeta, salida):
    archivos = sorted(f for f in os.listdir(carpeta)
                      if f.lower().endswith((".webp", ".png", ".jpg", ".jpeg")))
    lineas = ["# Manifiesto por diseño — medición de cada imagen de referencia",
              "",
              "Generado por `tools/manifiesto_diseno.py`: cada imagen medida en "
              "píxeles (HEX dominantes con % de superficie, geometría del contenido, "
              "glow = % píxeles brillantes, sombra = % casi negros, neón = % píxeles "
              "saturados brillantes, material estimado por esas mediciones).",
              f"Imágenes medidas: {len(archivos)}.", ""]
    for f in archivos:
        w, h, dom, glow, sombra, neon, geo, material = medir(os.path.join(carpeta, f))
        cols = ", ".join(f"{c} ({p}%)" for c, p in dom)
        lineas += [f"## {f}", f"- Dimensiones: {w}×{h} px",
                   f"- HEX dominantes: {cols}",
                   f"- Geometría contenido (% lienzo): x {geo[0]}–{geo[2]}, y {geo[1]}–{geo[3]}",
                   f"- Glow: {glow}% · Sombra: {sombra}% · Neón: {neon}%",
                   f"- Material: {material}", ""]
    with open(salida, "w", encoding="utf-8") as fh:
        fh.write("\n".join(lineas))
    print(f"{len(archivos)} imágenes -> {salida}")

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
