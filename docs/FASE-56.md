# Fase 56 — Alertas de mercados v1.1.41 Alfa (vc58)

1. Nuevo apartado independiente en Ajustes: ADMINISTRADOR DE APIs GRATUITAS, coexistiendo con Administración de APIs (fase 55) sin reemplazarla ni duplicar credenciales: mismo catálogo y misma bóveda cifrada AES-256-GCM + Keystore.
2. Paneles con diseño industrial (placas, relieve y colores): Resumen, Descubrimiento, Catálogo gratuito, Comparador, Cambios de tarifas, Optimización, Ahorro potencial e Historial.
3. Clasificación de gratuidad honesta por proveedor (sin clave / con registro / con límites / freemium / pago / desconocido); lo no verificado se muestra DESCONOCIDO, sin inventar precios ni límites.
4. Prueba real de conexión (HTTP, latencia, código, fecha), incorporación solo con aprobación de Dujani al administrador universal, descubrimiento de proveedor nuevo solo HTTPS validada y sin activación automática.
5. Detector de cambios: huella SHA-256 de la página oficial; si cambia, avisa y registra en historial para revisar precios/cuotas/límites.
6. Optimización persistida: caché inteligente (0–120 min) y eliminación de consultas duplicadas; alternativas compatibles sin combinar datos incompatibles ni eludir límites.
7. Calculadora de ahorro potencial con cifras de Dujani (costo de pago y equivalencia %): mensual/anual como estimación, nunca ahorro realizado.
8. Noticias: Sentimiento (análisis IA y sentimiento del mercado) y Activar alertas quedan debajo de la lista de noticias.


## Anadido: Moneda, todas las divisas

La fila Moneda de Ajustes abre la lista industrial completa ISO 4217 (nombre en espanol, simbolo, busqueda) con tasas reales gratuitas sin clave de open.er-api.com cacheadas en el telefono. La divisa elegida persiste y convierte las cifras monetarias de toda la app (formatoPrecio central, precio43, dinero52, formatoUsdGrande, dinero39); cantidades de monedas, indices en puntos y el par USD/MXN no se convierten. Sin tasa verificada se sigue en USD y se declara.


## Anadido: fondo icono escritorio industrial metalico

Fondo del icono de escritorio (adaptive icon y mipmaps heredados) industrial metalico: acero grafito cepillado con brillo diagonal, placa octogonal con marco cobre/ambar en relieve dentro de la zona segura y tornillos en las esquinas; el simbolo queda completo y mas pequeno sobre la placa.


## Anadido: ancho de controles, sincronia corregida

Causa: el deslizador se escalaba en Y con el propio ancho que se arrastraba, el estado local con clave peleaba con la recomposicion y DataStore emitia valores intermedios que revertian la UI. Correccion: altura real de layout sin autoescala, pasos enteros 0-100, deslizador leyendo de state.ajustes como unica fuente de verdad y guardado coalescido (solo el ultimo valor) sin que el flujo revierta un guardado mas nuevo en curso. Pulgar, numero y ancho aplicado coinciden al momento y persisten.


## Anadido: sensibilidad y siglas completas

Sensibilidad sin la letra suelta: la letra del nivel cambia al mover el deslizador (MUY SENSIBLE/SENSIBLE/NORMAL/POCO SENSIBLE), aplica al momento y persiste en Ajustes y Calibracion. Siglas completas y funcionales en Detalle y Divergencias con barra amplia industrial: RSI Indice de Fuerza Relativa, MACD Convergencia y Divergencia de Medias Moviles, ATR Rango Verdadero Medio (Wilder, velas reales), EMA 21 Media Movil Exponencial, SMA Media Movil Simple, BB Bandas de Bollinger 20/2 sobre cierres reales; Simple; VWAP Precio Medio Ponderado por Volumen en PRÓXIMAMENTE rojo porque las velas actuales no traen volumen por vela.


## Anadido: senal destacada mas fuerte

La senal destacada de Inicio ya no es BTC fija: es la mas fuerte entre los activos seguidos con cotizacion real (fuerza y, en empate, confianza) y cambia sola cuando otra la supera, con su icono, nombre y precio. En el panel de senal, AUTO · MAS FUERTE es el modo por defecto y tocar una criptomoneda la fija.


## Anadido: Acerca de

Apartado Acerca de debajo de Seguridad en Ajustes: cabecera centrada con icono industrial, nombre y version real instalada, y licencias (AndroidX/Compose, Kotlin, OkHttp, Firebase, ML Kit, Haze, SceneView/Filament, iconos Material y fuentes de datos) con texto justificado en placas industriales con relieve y colores.


## Anadido: icono Inteligencia IA

Icono de Inteligencia IA (pantalla 023): lupa industrial con lente de cristal, aro cobre en relieve, mango mecanizado y cerebro centrado en el centro optico de la lente, sobre fondo de circuitos industriales (pistas ortogonales, nodos y vias cobre/ambar/cian detras de la lupa). Verificacion con captura real del emulador de CI de la pantalla 023.


## Anadido: calibracion IA aprendizaje progresivo real

Cada caso cerrado real actualiza la correccion de confianza de su tramo con contraccion n/(n+10): pocos casos corrigen poco, muchos casi todo el error medido. Panel en Calibracion y Aprendizaje con correccion por tramo y error Brier antes/despues en muestra declarado. La confianza calibrada se aplica de verdad en la senal destacada de Inicio. Sin casos cerrados no se corrige nada. Pantalla de calibracion con texto centrado, error medio real centrado ademas del estado y boton CALIBRAR en rojo / CALIBRADO en verde.


## Anadido: deteccion universal y cifrado individual

Deteccion universal compartida por Administracion de APIs y Administrador de APIs Gratuitas, sin tercer modulo: reconoce por host oficial (95 %), por nombre (85 %) y por prefijo de clave con confianza baja declarada (40 %), todo local sin enviar ni guardar la clave; lo no reconocido queda proveedor desconocido y puede agregarse como personalizada. Cifrado individual por API: llave AES-256-GCM propia en Android Keystore por proveedor con su id como AAD; borrar la clave borra su llave y las claves anteriores se leen y migran al volver a guardarlas. Diseno industrial.
