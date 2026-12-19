#!/usr/bin/env python3
"""Comparación visual de precisión captura CI vs referencia.

Mide por pantalla: SSIM, PSNR, diferencia de color RGB y LAB (ΔE CIE76)
media y por regiones 4x6, HEX dominantes de ambas, geometría del
contenido, degradados (energía de gradiente), glow/sombras/neón,
densidad de bordes (proxy de tipografía/iconografía) y superposición
1:1 a la resolución de la captura. No afirma 100%: reporta diferencias
restantes. Datos de ejemplo solo en captura de comparación si se
inyectan; en uso real la app muestra datos reales.
"""
import json, math, os, sys
import numpy as np
from PIL import Image

# Fase 11: cada lamina es una maqueta con marco y fondo exterior que
# NO forman parte de la interfaz. Recorte calibrado por referencia al
# rectangulo de pantalla (x0, y0, x1, y1 en fracciones), medido sobre
# los bordes del telefono en cada imagen. Comparar contra la maqueta
# entera hundia el SSIM con margenes negros ajenos a la app.
RECORTES = {
    "fase01-inicio": (0.198, 0.148, 0.801, 0.855),
    "fase02-alertas": (0.144, 0.080, 0.849, 0.938),
    "fase03-noticias": (0.150, 0.082, 0.850, 0.933),
    "fase04-intermercado": (0.134, 0.104, 0.863, 0.900),
    "fase05-anomalias": (0.150, 0.087, 0.849, 0.918),
    "fase06-analisis-ia": (0.202, 0.090, 0.796, 0.905),
    "fase07-vigilancia-24-7": (0.139, 0.068, 0.859, 0.931),
    "fase08-escenarios": (0.159, 0.071, 0.843, 0.938),
    "fase09-evaluacion": (0.189, 0.058, 0.812, 0.944),
    "fase10-consolidacion": (0.150, 0.133, 0.838, 0.893),
    "fase18-inicio": (0.0, 0.0, 1.0, 1.0),
}
RECORTE = (0.14, 0.07, 0.86, 0.95)

def cargar_referencia(ruta, tamano):
    img = Image.open(ruta).convert("RGB")
    w, h = img.size
    nombre = os.path.splitext(os.path.basename(ruta))[0]
    r = RECORTES.get(nombre, RECORTE)
    caja = (int(w*r[0]), int(h*r[1]), int(w*r[2]), int(h*r[3]))
    return img.crop(caja).resize(tamano)  # 1:1 con la captura

def _media_ventana(x, v=11):
    # Media movil v x v con suma integral (bordes recortados).
    integral = np.pad(x, ((1, 0), (1, 0))).cumsum(0).cumsum(1)
    suma = (integral[v:, v:] - integral[:-v, v:]
            - integral[v:, :-v] + integral[:-v, :-v])
    return suma / (v * v)

def ssim(a, b):
    # SSIM local estandar: ventana 11x11, media del mapa. El SSIM
    # global de fase 10 no era comparable con la literatura.
    a = a.astype(np.float64); b = b.astype(np.float64)
    c1, c2 = (0.01*255)**2, (0.03*255)**2
    ma, mb = _media_ventana(a), _media_ventana(b)
    va = _media_ventana(a*a) - ma*ma
    vb = _media_ventana(b*b) - mb*mb
    cov = _media_ventana(a*b) - ma*mb
    mapa = ((2*ma*mb+c1)*(2*cov+c2)) / ((ma**2+mb**2+c1)*(va+vb+c2))
    return float(mapa.mean())

def psnr(a, b):
    mse = float(((a.astype(np.float64)-b.astype(np.float64))**2).mean())
    return float("inf") if mse == 0 else 10*math.log10(255**2/mse)

def rgb_a_lab(rgb):
    x = rgb.astype(np.float64)/255.0
    x = np.where(x > 0.04045, ((x+0.055)/1.055)**2.4, x/12.92)
    m = np.array([[0.4124,0.3576,0.1805],[0.2126,0.7152,0.0722],
                  [0.0193,0.1192,0.9505]])
    xyz = x @ m.T
    xyz = xyz / np.array([0.95047, 1.0, 1.08883])
    f = np.where(xyz > 0.008856, np.cbrt(xyz), 7.787*xyz + 16/116)
    lab = np.empty_like(f)
    lab[...,0] = 116*f[...,1]-16
    lab[...,1] = 500*(f[...,0]-f[...,1])
    lab[...,2] = 200*(f[...,1]-f[...,2])
    return lab

def dominantes(a, n=5):
    px = a[::4, ::4].reshape(-1, 3).astype(np.float32)
    q = (px//32).astype(int)
    claves, conteos = np.unique(q, axis=0, return_counts=True)
    orden = np.argsort(-conteos)[:n]
    salida = []
    for i in orden:
        mascara = np.all(q == claves[i], axis=1)
        c = px[mascara].mean(axis=0)
        salida.append("#%02X%02X%02X" % tuple(int(round(v)) for v in c))
    return salida

def metricas_material(a):
    lum = a.mean(axis=2)
    satur = a.max(axis=2) - a.min(axis=2)
    gy, gx = np.gradient(lum)
    grad = np.sqrt(gx**2 + gy**2)
    ys, xs = np.where(lum > 25)
    geo = [round(100*xs.min()/a.shape[1],1), round(100*ys.min()/a.shape[0],1),
           round(100*xs.max()/a.shape[1],1), round(100*ys.max()/a.shape[0],1)] \
        if len(xs) else [0,0,100,100]
    return {
        "glow_pct": round(100*float((lum > 180).mean()), 2),
        "sombra_pct": round(100*float((lum < 18).mean()), 2),
        "neon_pct": round(100*float(((satur > 90) & (lum > 60)).mean()), 2),
        "energia_degradado": round(float(grad.mean()), 2),
        "densidad_bordes_pct": round(100*float((grad > 40).mean()), 2),
        "geometria_contenido_pct": geo,
        "hex_dominantes": dominantes(a),
    }

def clasificar(ssim_v, delta_e):
    """A-E basada en métricas medidas, no en opinión."""
    if ssim_v >= 0.98 and delta_e <= 2: return "A"
    if ssim_v >= 0.95 and delta_e <= 5: return "B"
    if ssim_v >= 0.90 and delta_e <= 10: return "C"
    if ssim_v >= 0.80 and delta_e <= 20: return "D"
    return "E"

def comparar(captura_ruta, referencia_ruta, salida_dir, nombre):
    cap = Image.open(captura_ruta).convert("RGB")
    ref = cargar_referencia(referencia_ruta, cap.size)
    a, b = np.asarray(cap), np.asarray(ref)
    ga, gb = a.mean(axis=2), b.mean(axis=2)
    lab_a, lab_b = rgb_a_lab(a), rgb_a_lab(b)
    delta_e = np.sqrt(((lab_a-lab_b)**2).sum(axis=2))
    regiones_rgb, regiones_lab = [], []
    alto, ancho = ga.shape
    for fila in range(6):
        for col in range(4):
            y0,y1 = fila*alto//6, (fila+1)*alto//6
            x0,x1 = col*ancho//4, (col+1)*ancho//4
            regiones_rgb.append(round(float(np.abs(
                a[y0:y1,x0:x1].astype(float)-b[y0:y1,x0:x1].astype(float)).mean()),2))
            regiones_lab.append(round(float(delta_e[y0:y1,x0:x1].mean()),2))
    mezcla = Image.blend(cap, ref, 0.5)
    dif = Image.fromarray(np.clip(
        np.abs(a.astype(int)-b.astype(int))*3, 0, 255).astype(np.uint8))
    lienzo = Image.new("RGB", (cap.width*3, cap.height))
    lienzo.paste(cap,(0,0)); lienzo.paste(mezcla,(cap.width,0))
    lienzo.paste(dif,(cap.width*2,0))
    os.makedirs(salida_dir, exist_ok=True)
    lienzo.save(os.path.join(salida_dir, f"{nombre}-comparacion.jpg"), quality=88)
    # Mapa de calor: azul sin diferencia -> rojo diferencia máxima.
    calor = np.clip(delta_e / 60.0, 0, 1)
    mapa_calor = np.zeros((*calor.shape, 3), dtype=np.uint8)
    mapa_calor[..., 0] = (calor * 255).astype(np.uint8)
    mapa_calor[..., 2] = ((1 - calor) * 255).astype(np.uint8)
    Image.fromarray(mapa_calor).save(
        os.path.join(salida_dir, f"{nombre}-mapa-calor.jpg"), quality=88)
    return {
        "pantalla": nombre, "resolucion_captura": list(cap.size),
        "ssim": round(ssim(ga,gb),4), "psnr_db": round(psnr(a,b),2),
        "dif_color_media_rgb": round(float(np.abs(a.astype(float)-b.astype(float)).mean()),2),
        "delta_e_lab_medio": round(float(delta_e.mean()),2),
        "mae_rgb": round(float(np.abs(a.astype(float)-b.astype(float)).mean()),2),
        "rmse_rgb": round(float(np.sqrt(((a.astype(float)-b.astype(float))**2).mean())),2),
        "clasificacion": clasificar(ssim(ga,gb), float(delta_e.mean())),
        "delta_e_lab_p95": round(float(np.percentile(delta_e,95)),2),
        "dif_regiones_4x6_rgb": regiones_rgb,
        "delta_e_regiones_4x6": regiones_lab,
        "region_peor_lab": max(regiones_lab),
        "pixeles_distintos_pct": round(100*float((delta_e > 10).mean()), 2),
        "pixeles_identicos_pct": round(100*float((delta_e <= 2.3).mean()), 2),
        "captura": metricas_material(a), "referencia": metricas_material(b),
    }

def main():
    cap_dir, ref_dir, salida = sys.argv[1], sys.argv[2], sys.argv[3]
    mapa = {
        "INICIO":"fase18-inicio","BALLENAS":"fase05-ballenas","ALERTAS":"fase02-alertas",
        "NOTICIAS":"fase03-noticias","INTERMERCADO":"fase04-intermercado",
        "RIESGOS":"fase05-anomalias","IA":"fase06-analisis-ia",
        "VIGILANCIA":"fase07-vigilancia-24-7",
        "OPORTUNIDADES":"fase08-escenarios",
        "EVALUACION":"fase09-evaluacion",
        "CONSOLIDACION":"fase10-consolidacion",
        "ESTADOS":"fase10-consolidacion",
    }
    resultados = []
    for seccion, ref_nombre in mapa.items():
        captura = os.path.join(cap_dir, f"{seccion}.png")
        referencia = os.path.join(ref_dir, f"{ref_nombre}.webp")
        if not os.path.exists(captura):
            resultados.append({"pantalla":seccion,"error":"sin captura"}); continue
        try:
            resultados.append(comparar(captura, referencia, salida, seccion))
        except Exception as e:
            # Captura corrupta del emulador CI: se declara, no tumba
            # la comparación de las demás pantallas.
            resultados.append({"pantalla":seccion,
                               "error":f"captura no válida: {e}"})
    os.makedirs(salida, exist_ok=True)
    with open(os.path.join(salida,"informe-visual.json"),"w") as f:
        json.dump(resultados,f,indent=2,ensure_ascii=False)
    lineas = ["# Comparación visual de precisión CI (emulador, nunca el teléfono de Dujani)","",
        "| Pantalla | SSIM | PSNR dB | % píxeles distintos (ΔE>10) | % casi idénticos (ΔE≤2,3) | MAE | RMSE | ΔE LAB medio | ΔE p95 | Región peor ΔE | Clase A-E |",
        "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|:---:|"]
    for r in resultados:
        if "error" in r:
            lineas.append(f"| {r['pantalla']} | — | — | — | — | — | — | {r['error']} | — | — | — |")
        else:
            lineas.append(f"| {r['pantalla']} | {r['ssim']} | {r['psnr_db']} | "
                          f"{r['pixeles_distintos_pct']} | {r['pixeles_identicos_pct']} | "
                          f"{r['mae_rgb']} | {r['rmse_rgb']} | "
                          f"{r['delta_e_lab_medio']} | {r['delta_e_lab_p95']} | "
                          f"{r['region_peor_lab']} | {r['clasificacion']} |")
    lineas += ["",
        "Superposición 1:1 a la resolución de la captura en cada "
        "`*-comparacion.jpg` (captura | mezcla 50% | diferencia x3) y mapa "
        "de calor `*-mapa-calor.jpg` (azul igual, rojo distinto).",
        "HEX dominantes, geometría, degradados, glow, sombras, neón y "
        "densidad de bordes (proxy tipografía/iconografía) de captura y "
        "referencia en `informe-visual.json`.",
        "Fuente: no identificada en las referencias; se usa la del sistema, "
        "sin afirmar identidad tipográfica. Iconos originales no "
        "disponibles; se usan los del motor de diseño.",
        "No se afirma 100% sin medición que lo demuestre: SSIM/PSNR/ΔE "
        "miden parecido y las diferencias restantes quedan arriba. La "
        "captura en el RedMagic de Dujani es la prueba final."]
    with open(os.path.join(salida,"informe-visual.md"),"w") as f:
        f.write("\n".join(lineas)+"\n")
    print("\n".join(lineas))

if __name__ == "__main__":
    main()
