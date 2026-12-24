# Fase 119 — Copia clonada por cambio de paquete (v1.2.3 Alfa, vc120)

Dujani cambió el paquete de la aplicación para clonarla y no
apareció el cuadro COPIA ALTERADA DETECTADA.

Causa verificada en el código de la fase 117: la verificación
(`Proteccion106.firmaVerificada`) solo miraba la firma y solo se
llamaba dentro del panel INVÍTAME UNA CARIÑOSA. Al abrir la copia
clonada la aplicación arrancaba normal y el cuadro solo habría
salido entrando a donaciones. El paquete nunca se comprobaba.

Corrección:
- `Proteccion106.PAQUETE_ORIGINAL = "com.dujani.fenxi"` y
  `motivoCopiaAlterada(paquete, huella, depurable)`:
  paquete distinto cuenta siempre; firma distinta cuenta en la
  app instalada de verdad (release). En compilación de prueba
  depurable (emulador CI, firma de depuración, mismo paquete)
  no se marca por firma, pero el paquete se exige igual.
- `MainActivity` comprueba `copiaAlterada` al abrir: si es copia
  clonada no arranca vigilancia ni segundo plano ni la app;
  solo el cuadro COPIA ALTERADA / DETECTADA en rojo, desplazable,
  con fila PAQUETE encontrado, motivo real (paquete, firma o
  ambos) y donaciones impedidas.
- El panel de donaciones usa la misma comprobación completa
  (paquete + firma), no solo firma.

Límite honesto: un clon virtual que conserve paquete y firma
originales dentro de un contenedor no se distingue desde dentro
de la aplicación; lo que se detecta es la copia instalada con
paquete cambiado y/o firmada por otro, que es el caso reportado.
Aviso a Dujani desde otro teléfono sigue requiriendo servidor.

Sin release y sin instalar, por la orden vigente; APK firmada en
Termux entregada en el chat. Pendiente su comprobación: instalar
la v1.2.3 encima (abre normal) y repetir el clon con paquete
cambiado (debe salir el cuadro al abrir, sin entrar a donaciones).

Añadido en la misma fase, por orden de Dujani: mini gráficos en
vivo (la última vela sigue el precio real actual y repinta cada
3 s, con punto en vivo, en Inicio, Mercados, filas de activo,
Noticias y alertas) e iconos oficiales del mismo tamaño (48 en
toda la aplicación, también donaciones) y sin círculo (fuera el
aro interior que rodeaba la marca; quedan las marcas oficiales
centradas en su placa industrial).

Añadido en la misma fase: gráfica del detalle de activo para
todos (ETH, XRP, CSCO y demás). Antes una sola fuente según el
activo y sin reintento: si fallaba, la gráfica quedaba vacía.
Ahora cadena de fuentes reales en orden (Kraken por símbolo,
Yahoo con clave/símbolo/cripto-USD, CoinGecko) y reintento cada
15 s hasta tener velas reales, sin inventar velas.

Añadido en la misma fase, por el video de Dujani: en el detalle,
al cambiar de mercado (CSCO a XRP), el panel Análisis IA con el
resumen de noticia del selector se encimaba antes de la gráfica
y la gráfica quedaba debajo de todo ese panel, duplicado con el
Análisis IA de debajo de la gráfica. Ahora en detalle y señal el
selector no muestra ese panel encimado (el análisis sigue debajo
de la gráfica, sin quitar información) y el detalle vuelve
arriba al cambiar de mercado: selector, gráfica y análisis.

Añadido en la misma fase: la gráfica de miedo y codicia muestra
los meses de enero a diciembre (ENE a DIC) bajo las velas, según
la fecha real de cada valor diario de alternative.me, y por
defecto abre en 12 meses para ver el año completo enero a
diciembre. Los botones de 1 a 12 meses se conservan.
