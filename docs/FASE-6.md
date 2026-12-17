# Fase 6 (0.6.0-fase6): IA híbrida Local/Online/Nube/Automático

Sección **Análisis IA** con cuatro vistas clon de las imágenes aprobadas
`fase06-*.webp`. Todo el mercado sin excepción ni preferencia: cualquier
activo seguido o encontrado en el buscador se puede analizar igual.

## Modos

1. **Local** — motor determinista en el teléfono, sin red y siempre
   disponible. Indicadores calculados de series reales con fórmula
   visible: RSI de Wilder (14), EMA 21, media de 50 días, MACD 12/26/9,
   volatilidad diaria, soporte/resistencia de 60 días. Puntúa evidencias
   con reglas abiertas (puntuación −100..+100), confianza como estimación
   según acuerdo entre evidencias, riesgos e invalidación con nivel
   medido. Sin serie suficiente lo dice y baja la confianza.
2. **Online** — proveedor con la clave del propio usuario. Verificados en
   su documentación oficial el **2026-12-17**:

   | Proveedor | Modelo de partida | Entrada USD/MTok | Salida USD/MTok | Cuota |
   |---|---|---|---|---|
   | OpenAI | `gpt-6-luna` | 0,10 | 0,50 | Sin nivel gratuito de API; créditos prepagados |
   | Anthropic (Claude) | `claude-haiku-5-5` | 0,10 | 0,50 | Sin nivel gratuito; precio en prompts ≤100 000 tokens (encima 0,50/2,50) |
   | Google Gemini | `gemini-3.8-flash` | 0,75 | 3,75 | Nivel gratuito con límites (Google puede usar ese contenido para mejorar sus productos); el precio de pago sube a 1,50/7,50 el 2027-01-01 |
   | Compatible con OpenAI | el del usuario | desconocido | desconocido | Endpoint y modelo del usuario; coste declarado desconocido |

   El modelo es editable. Fuentes: `developers.openai.com/api/docs/pricing`,
   `platform.claude.com/docs/es/about-claude/pricing` y la página de
   precios de la Gemini Developer API, consultadas el 2026-12-17.
3. **Nube** — servidor propio Casa/Rentado con endpoint compatible con
   OpenAI (`chat/completions`) y modelo configurables. El coste se
   declara desconocido porque lo paga el servidor del usuario.
4. **Automático** — reglas visibles en pantalla: sin conexión o sin
   clave/servidor responde Local; análisis complejo con servidor propio
   responde Nube; con clave y presupuesto responde Online; si el coste
   estimado supera el límite mensual responde Local. El historial dice
   qué modo respondió en cada análisis.

## Contexto real y evidencias

Antes de analizar se reúne solo dato real ya medido por la app, con
fuente y hora de cada evidencia: precio y variación, velas e indicadores
locales, anomalía de la fase 5 si la hay, correlaciones de 30 días de la
fase 4 (correlación no es causalidad), expedientes verificados y
declaraciones clasificadas de la fase 3/0.4.2 enlazados al original,
ballenas medidas, eventos macro próximos de la fase 5 y miedo/codicia.
La conclusión lleva evidencias a favor/en contra/contexto, confianza
calibrada como estimación («No es una recomendación»), riesgos,
invalidación con condición clara y escenarios alcista/neutral/bajista
sin certeza. La respuesta remota no sustituye las cifras medidas: su
texto íntegro se guarda y se muestra como tal.

## Clave cifrada, vista previa, consentimiento y gasto

- La clave se cifra con **AES-256-GCM** y una llave en **Android
  Keystore**; en disco solo queda texto cifrado. Nunca va en código,
  repositorio ni registros, y en pantalla solo se muestra enmascarada
  (últimos 4 caracteres).
- Antes de enviar se muestra la **vista previa exacta**: destino,
  coste estimado y el texto íntegro que se enviará, nada más. La primera
  vez hacia un destino (o si cambia proveedor/modelo/endpoint) hace
  falta **consentimiento** expreso.
- **Límite de gasto mensual** editable en USD con contador de gasto y
  tokens del mes, aviso al llegar al 80 % y bloqueo del envío si el
  coste estimado supera el límite. Estimación declarada: ~4 caracteres
  por token de entrada y máximo 700 de salida; el coste real se calcula
  con los tokens que devuelve el proveedor.
- Sin clave, Local sigue funcionando y Online dice qué falta. Sin
  conexión, Local y el historial guardado (Room v7, migración desde v6)
  siguen disponibles con su antigüedad.

## Inventario de etiquetas contra las imágenes fase06

- `fase06-analisis-ia`: «FASE 6 · ANÁLISIS IA», «IA ACTIVA»,
  «Análisis IA», «SESGO ALCISTA/BAJISTA/NEUTRAL», precio y variación,
  «Actualización hace…», «Resumen», «EMA 21», «VOLUMEN»,
  «Evidencias» + «n señales», «Confianza» + % + nivel + «0%»/«100%»,
  «Riesgos», «Invalidación», «GENERAR ANÁLISIS». Valores reales medidos
  en vez de los de ejemplo.
- `fase06-modos-ia`: «FASE 6 · MODOS DE IA», «Elige cómo quieres que la
  IA analice el mercado.», «MODO DE ANÁLISIS», «4 MODOS DISPONIBLES»,
  Local «EN TU DISPOSITIVO» (Privado · Sin conexión · Más batería),
  Online «CONEXIÓN A INTERNET» (Datos en vivo · Rápido · Actualización
  continua), Nube «SERVIDORES IA» (Alta potencia · Análisis profundo ·
  24/7), Automático «RECOMENDADO»/«ACTIVO» (Selección inteligente ·
  Optimizado · Siempre activo), «Modo actual: …», «Cambia según tu
  entorno en tiempo real.». Descripciones tal cual la imagen.
- `fase06-clave-limite-gasto`: «FASE 6 · CLAVE CIFRADA Y LÍMITE DE
  GASTO», «Seguridad y control de tu gasto en alertas», «Seguridad»,
  «Protege tu conexión», «ACTIVA», «Clave API», «Cifrada en el
  dispositivo», «AES-256 · Solo en tu móvil», «Límite mensual»,
  «Controla tu gasto en alertas IA», «+ Ajustable», «Gasto usado»,
  «Quedan …», «Se reinicia…», «Aviso antes de pagar», «Te avisaremos al
  llegar al 80% del límite», «Guardar», «Cambiar clave». Diferencias
  honestas: la moneda es USD (los proveedores cobran en USD, no en
  euros como el ejemplo) y el texto de la clave aclara que solo viaja
  en la cabecera hacia el destino consentido.
- `fase06-evidencias-confianza-riesgos`: «FASE 6 · EVIDENCIAS, CONFIANZA
  Y RIESGOS», activo y precio con mini-velas, «A favor», «En contra»,
  «Confianza calibrada», «Probabilidad estimada según evidencias
  actuales. No es una recomendación.», sesgo/nivel/actualizado,
  «Riesgos» + nivel, «Invalidación», «CONDICIÓN CLARA».

## Límites honestos

- Local es determinista y transparente, no un modelo de lenguaje: no
  entiende texto libre ni predice; puntúa indicadores y evidencias.
- Online/Nube dependen de la clave/servidor del usuario y de su cuota;
  sin ellos no se promete respuesta remota.
- La confianza es una estimación del acuerdo entre evidencias, no una
  probabilidad medida de acierto (eso llega en la fase 9).
- Ningún modo da señales de compra/venta como certezas.
