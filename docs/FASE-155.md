<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 155 — SEC EDGAR 8-K, resultados XBRL y Congreso

Versión 1.5.9 Alfa, versionCode 156. Rama
`fase155-sec-congreso` desde fase 154 (`db1077e`).

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

6. Resultados oficiales de la SEC, formularios 8-K por empresa y rastreador del Congreso en Noticias, ficha del activo y Ballenas, complementados con la IA y con todos los algoritmos — En Noticias va a aparecer el formulario 8-K de cada empresa seguida con su código de apartado y su importancia declarada para resultados, cambio de directivo, deterioro, exclusión de bolsa, cuentas anteriores no fiables, bancarrota e incidente cibernético, junto al titular atado al ticker exacto como fuente declarada, sin repetir lo ya visto y marcando el movimiento fuerte aunque no haya titular, y en la ficha del activo de la empresa que reporta a la SEC van a aparecer los resultados oficiales XBRL trimestre a trimestre con ingresos, márgenes bruto, operativo y neto y beneficio por acción comparado contra el mismo trimestre del año anterior y los últimos doce meses, con el comunicado oficial enlazado y declarando sin esa fuente donde la empresa no reporte a la SEC sin inventar cifras, complementándose con la IA y con todos los algoritmos de noticias para medir el impacto real de cada publicación, relacionarla con el activo correcto, mostrar si el precio y el volumen reaccionaron y explicar en palabras claras qué cambió, y al final en Ballenas y Noticias el rastreador del Congreso va a leer los informes públicos de la House Clerk mostrando quién operó, la acción, el ticker, compra o venta, opciones con strike y vencimiento, fecha de la operación, rango de importe tal como se declara y cuántos días tardó en declararlo, avisando una vez por informe nuevo solamente si toca un activo seguido, complementándose también con la IA y los algoritmos de noticias para medir su impacto real y declarando en cada fila el atraso de hasta cuarenta y cinco días, como contexto y nunca como señal al instante ni información privilegiada.

Identificación EDGAR dedicada (decisión expresa de
Dujani): nombre de contacto FENXI y correo dedicado de
contacto, usado solo como identificación SEC EDGAR
(User-Agent) y nunca repetido en informes visibles,
notas públicas, commits, releases, documentos ni
memoria. Va cifrado y ofuscado dentro de la
aplicación sin subirlo en claro al repositorio
público ni dejarlo en código fuente público, logs o
artefactos CI: el código público solo lee un activo
cifrado opcional si existe (sin él, PRÓXIMAMENTE rojo
con motivo, y las pruebas pasan sin él); la inyección
se hace fuera del árbol público en Termux antes de
zipalign/firmar, con activo cifrado con clave
derivada de paquete más certificado de firma y
ofuscación, generado por script en Termux que lee el
correo de un archivo privado de claves sin imprimirlo
nunca, verificando que no aparezca en claro en repo,
strings evidentes de la APK, notas ni CI logs.
Honesto en pantalla y aquí: la aplicación debe
descifrarlo para enviarlo a la SEC, así que una copia
alterada podría extraerlo. Límites SEC respetados:
máximo 10 peticiones por segundo según la SEC; la
aplicación usa mucho menos (una cada 250 ms como
mínimo, caché en el teléfono y un solo reintento ante
429/503, sin abuso), con User-Agent de nombre y
correo de contacto.

Verificación EDGAR obligatoria hecha en vivo el
2026-12-25 con la identificación dedicada, sin
mostrar el correo, uno por uno:

1. Consultar EDGAR con la identificación dedicada:
   company_tickers.json respondió 200 (789.602 bytes)
   y resolvió NVDA a CIK 0001045810 NVIDIA CORP, AAPL
   a CIK 0000320193 Apple Inc. y MSFT a CIK
   0000789019 MICROSOFT CORP.
2. Documentos oficiales reales de empresas seguidas:
   submissions respondió 200 para las tres empresas.
3. Aviso oficial 8-K por empresa, fecha, hecho
   importante e importancia: NVDA 2026-12-09 apartado
   5.02 cambio de directivo importancia 7/10
   (accession 0001045810-26-000100, documento
   nvda-20261207.htm), NVDA 2026-11-17 apartado 2.02
   resultados importancia 9/10; AAPL 2026-11-02
   apartado 2.02 resultados importancia 9/10; MSFT
   2026-11-05 apartado 5.02 importancia 7/10 y
   2026-10-28 apartado 8.01.
4. Resultados oficiales XBRL: NVDA trimestre hasta
   2026-10-25 ingresos 115.844 millones, bruto
   86.676 millones, operativo 77.520 millones, neto
   65.287 millones y beneficio por acción diluido
   2,70 (concepto Revenues; el concepto
   RevenueFromContractWithCustomerExcludingAssessedTax
   no trae trimestres de NVDA y por eso se elige el
   concepto con el trimestre más reciente); AAPL
   trimestre hasta 2026-06-27 ingresos 109.417
   millones y beneficio por acción 2,02; MSFT
   trimestre hasta 2026-09-30 ingresos 92.279
   millones y beneficio por acción 4,92.
5. Enlace al documento en Noticias y ficha del
   activo: Archives/edgar/data con CIK, accession sin
   guiones y documento principal en el 8-K, e índice
   del comunicado en la ficha XBRL.
6. Solo entonces se quita PRÓXIMAMENTE: en la copia
   firmada con el activo cifrado inyectado el panel
   sale OPERATIVO con documentos reales; sin activo
   inyectado o si EDGAR falla, bloquea, limita o no
   devuelve documento real, queda PRÓXIMAMENTE o el
   error real en rojo con el motivo, sin fingir.

Dónde quedó, sin resumir:

- `noticias/SecCongreso155.kt`: núcleo, red con
  caché y límites SEC, identificación cifrada
  opcional y los tres paneles industriales de placas
  con relieve y colores existentes (Placa43,
  Boton43/Chip43, Verde43/Rojo43/Ambar41/Crema42/
  Suave43), títulos 15 y descripciones/números 12.
- Noticias (P010): panel SEC EDGAR 8-K de cada
  empresa seguida (acciones seguidas del universo,
  máximo 8 por consulta para respetar límites) con
  código de apartado e importancia declarada
  (2.02 resultados 9/10, 5.02 cambio de directivo
  7/10, 2.06 deterioro 8/10, 3.01 exclusión de bolsa
  9/10, 4.02 cuentas anteriores no fiables 10/10,
  1.03 bancarrota 10/10, 1.05 incidente cibernético
  8/10; otro apartado se declara con su código e
  importancia 5/10 sin inventar), titular Yahoo
  atado al ticker exacto por el RSS por símbolo de
  Yahoo Finance como fuente declarada (verificado en
  vivo para NVDA el 2026-12-25), sin repetir lo ya
  visto (accession marcados vistos en el teléfono,
  NUEVO solo la primera vez) y MOVING marcado con
  movimiento fuerte del 3 % o más desde el cierre
  anterior real de velas aunque no haya titular ni
  8-K; sin cierre anterior real se declara SIN DATO.
  Cada 8-K enlaza su documento oficial en
  Archives/edgar/data y se complementa con la IA
  (señal IA39 e IA reciente del activo) y con todos
  los algoritmos (complemento conjunto existente:
  indicadores de la gráfica, 31 algoritmos de
  mercado, internos y de noticias hasta 50, noticias,
  IA, aprendizaje y miedo/codicia) para medir el
  impacto real, relacionarlo con el activo correcto,
  mostrar si precio y volumen reaccionaron (variación
  24 h y volumen frente a su media, medidos) y
  explicar en palabras claras qué cambió, declarando
  que la reacción es medida y no causalidad
  demostrada.
- Ficha del activo (P004): resultados oficiales XBRL
  trimestre a trimestre (duración de unos tres meses
  en 10-Q/10-K, un punto por fin de trimestre con el
  último presentado si rehízo cuentas) con ingresos,
  márgenes bruto, operativo y neto calculados sobre
  ingresos del mismo trimestre, beneficio por acción
  diluido (o básico declarado por el concepto),
  comparación contra el mismo trimestre del año
  anterior y últimos doce meses como suma de los
  cuatro últimos trimestres reales (sin cuatro, SIN
  DATO), comunicado oficial enlazado al índice del
  accession en Archives/edgar/data, y declaración sin
  esa fuente donde la empresa no reporte a la SEC
  (activo que no es acción o ticker ausente del
  registro oficial company_tickers.json) sin inventar
  cifras. Conceptos XBRL con alternativas reales
  (ingresos RevenueFromContractWithCustomerExcludingAssessedTax,
  Revenues, SalesRevenueNet y
  RevenueFromContractWithCustomerIncludingAssessedTax;
  bruto GrossProfit; operativo OperatingIncomeLoss;
  neto NetIncomeLoss o ProfitLoss; beneficio por
  acción EarningsPerShareDiluted o
  EarningsPerShareBasic) eligiendo el concepto con el
  trimestre más reciente, porque una empresa puede
  cambiar de concepto y el viejo queda congelado.
  Complemento IA y todos los algoritmos igual que en
  Noticias, con reacción de precio y volumen medida.
- Ballenas (P013) y Noticias (P010): rastreador del
  Congreso que lee el índice anual oficial de la
  House Clerk (ZIP anual con XML, solo informes PTR
  FilingType P; verificado en vivo el 2026-12-25:
  índice 2026 con 536 informes PTR) y el PDF público
  de cada informe reciente (12 últimos), parseando
  las filas reales del texto del PDF (fuentes CID
  Type0 con mapa ToUnicode bfchar/bfrange y
  fragmentos agrupados por línea; sin texto
  extraíble se declara y no se inventan filas):
  quién operó, titular, acción, ticker, compra o
  venta (parcial declarado), opciones con strike y
  vencimiento del detalle D:, fecha de la operación,
  rango de importe tal como se declara (incluido
  cuando baja a la línea siguiente) y cuántos días
  tardó en declararlo entre operación y notificación.
  Filas reales verificadas el 2026-12-25: Josh
  Gottheimer venta CBZ y compra/venta MSFT con
  opciones call strike $340 vencimiento 2/19/2027 y
  rango $250,001 - $500,000 con 23 días de atraso;
  Dwight Evans venta NVDA $1,001 - $15,000 operada
  12/11/2026 y declarada 12/14/2026 con 3 días.
  Aviso una vez por informe nuevo solamente si toca
  un activo seguido, persistente sin repetir
  (informes marcados en el teléfono; la primera vez
  solo avisan los presentados en los últimos 7 días y
  los anteriores quedan como base vista), con la
  tarjeta de notificación completa ya existente.
  Complemento IA y algoritmos de noticias en las
  filas que tocan seguidos, atraso de hasta cuarenta
  y cinco días declarado en cada fila, como contexto
  y nunca como señal al instante ni información
  privilegiada.
- Catálogo de APIs: SEC EDGAR ya no dice solo
  catálogo; declara 8-K y XBRL en Noticias y ficha
  desde la fase 155 con identificación dedicada
  cifrada, y que no alimenta mini ventanas (la lista
  de conectadas a mini ventanas de la fase 151 no
  cambia).
- Prueba nueva `Fase155Test` con respuestas reales
  grabadas limpiadas EDGAR/House Clerk y fallos
  (tickers NVDA/AAPL/MSFT, 8-K real NVDA con enlace
  Archives, importancia de los siete apartados, XBRL
  NVDA con márgenes, año anterior y doce meses y sin
  doce meses inventados, concepto más reciente,
  MOVING y titular Yahoo, índice House con solo PTR,
  filas PTR reales Gottheimer con opciones y Evans
  NVDA, aviso una vez solo si toca seguido y no
  vuelve, PDF sin texto y fallos sin filas
  inventadas, activo cifrado con correo de prueba que
  descifra solo con paquete y certificado correctos y
  no aparece en claro, cableado y versión). Pruebas
  heredadas que fijan versión actualizadas a
  versionCode 156 y `1.5.9-fase155`.
- Atribución MIT: Jakeschincariol/day-trader-skill,
  MIT, copyright 2026 Jake Schincariol, en las
  licencias de terceros dentro de la aplicación
  (`ajustes/AcercaDe.kt`, ya desde la fase 149) y en
  este documento. El código es propio.

Honesto: no perfecto ni 1:1; falta su comprobación
en el RedMagic (8-K reales de sus empresas seguidas
con importancia y documento oficial, titular Yahoo y
MOVING, XBRL trimestre a trimestre en la ficha de
NVDA y de una empresa sin esa fuente, Congreso en
Noticias y Ballenas con filas reales y aviso una vez
si toca un seguido, y detección de la actualización)
y su captura manda. Sin ejecutor de órdenes reales.
