# Fase 58 — Tres administradores independientes de IA

Versión: Alertas de mercados v1.1.43 Alfa (`1.1.43-fase58`, vc60),
rama `fase58-administradores-ia` desde fase 57 `ca99bfe`.

## Ubicación y orden en Ajustes

Orden general: **Seguridad**, **Actualización**, Administración de
APIs, Administrador de APIs Gratuitas (intacto) y, inmediatamente
debajo, en este orden:

1. **Administrador de APIs IA**
2. **Administrador de IA Gratuita**
3. **Administrador de IA Local**

**Acerca de** queda al final de Ajustes. Sin cuarto administrador ni
detector independiente. Diseño industrial de la app (placas, relieve
y colores) en filas y paneles.

## Infraestructura compartida

- Registro central de conexiones: `BovedaProveedores` con cifrado
  individual AES-256-GCM y llave propia en Android Keystore por
  conexión (`ia-<proveedor>`, `repo-<repositorio>`); borrar la clave
  borra su llave. Sin duplicar credenciales entre administradores.
- Catálogo normalizado de modelos con procedencia (proveedor, origen,
  modalidad LOCAL/REMOTO, fecha), persistido sin secretos.
- Selección principal/respaldo persistida y ruta activa que nunca usa
  una conexión pausada, detenida o desconectada.
- Estados reales: CONECTADO, EN EJECUCIÓN, PAUSADO, DETENIDO,
  AUTENTICACIÓN REQUERIDA, SIN MODELOS, ERROR, NO COMPATIBLE,
  PRÓXIMAMENTE.

## Administrador de APIs IA

Proveedores oficiales reconocidos: OpenAI, Google Gemini, Anthropic,
DeepSeek, Groq, Mistral AI, xAI, Cohere, Together AI, Fireworks AI y
Hugging Face Inference Providers. Clave cifrada individual, verificar /
actualizar modelos contra el endpoint real del proveedor con la clave
del usuario (catálogo dinámico de su cuenta; Sonnet/Haiku/Opus solo si
la cuenta los devuelve, sin listas fijas ni modelos inventados),
buscador por modelo/familia, elegir modelo, principal/respaldo, probar
modelo con inferencia real («Di OK»), controles INICIAR / PAUSAR /
REANUDAR / DETENER por proveedor (pausar/detener bloquean pruebas y
ruta), docs oficiales y borrado de clave. Sin clave: PRÓXIMAMENTE rojo.

## Administrador de IA Gratuita

Sin introducir API Keys manualmente y **sin Hugging Face** (pertenece
a IA Local). Proveedores con nivel gratuito/freemium: Gemini AI
Studio, Groq, OpenRouter, Cerebras, Mistral y Pollinations. Ninguno
ofrece hoy OAuth/Google/correo oficial de inferencia sin clave
verificado: se declara **PRÓXIMAMENTE · NO COMPATIBLE CON ESTA
MODALIDAD** en rojo con la causa, botón de sesión que abre la página
oficial y verificar que registra el estado real. No se extraen cookies
ni sesiones ni se simula autenticación.

## Administrador de IA Local

- Catálogo Hugging Face real (`huggingface.co/api/models`,
  text-generation, ordenado por descargas) con buscador: autor,
  descargas, licencia declarada, archivos GGUF y aviso de modelo con
  condiciones. Descarga GGUF real a almacenamiento privado con
  progreso, cancelar conservando el parcial, reanudación Range y
  SHA-256 al terminar. Memoria libre/total del teléfono visible.
- Un modelo descargado **no** se marca ejecutable: el motor local de
  ejecución queda PRÓXIMAMENTE en rojo hasta integrar y probar un
  motor real de inferencia en el teléfono.
- Repositorios externos de IA: detectar URL (GitHub = código fuente,
  no servidor; compatible con OpenAI / FreeLLMAPI = servidor), clave
  opcional cifrada individual, `GET /v1/models` real, elegir modelo,
  principal/respaldo, probar con inferencia real, controles
  INICIAR/PAUSAR/REANUDAR/DETENER y eliminar.

## Pruebas

`Fase58Test`: proveedores reconocidos y únicos, IA Gratuita sin
Hugging Face, parseo de modelos reales (OpenAI/Gemini) sin inventar,
detección de repositorios, parseo del catálogo HF y cabeceras de
autenticación por proveedor. La verificación con claves reales y la
descarga de un modelo quedan pendientes de la comprobación de Dujani
en su RedMagic; nada instalado por Muse.
