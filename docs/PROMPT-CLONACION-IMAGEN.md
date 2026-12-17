# PROMPT MAESTRO DE CLONACIÓN REAL DE IMÁGENES DE REFERENCIA

Aplica este prompt a la imagen o imágenes de referencia adjuntas, sean 1, 20, 40 o un ZIP completo, para implementar su diseño tal cual en la aplicación existente. La imagen determina el diseño. No diseñes algo parecido, no reinterpretes, no modernices, no simplifiques y no elimines componentes.

## 1. Entrada y clasificación
1. Acepta imagen individual, varias imágenes, carpeta o ZIP. Extrae el ZIP, inventaría todas las imágenes con dimensiones, detecta duplicados y no omitas ninguna. No ejecutes archivos desconocidos.
2. Agrupa las imágenes por aplicación y pantalla. No mezcles identidades visuales de aplicaciones distintas ni crees una app por imagen.
3. Conserva los originales y un manifiesto de progreso: recibidas, clasificadas, analizadas, reconstruidas, pendientes y errores.

## 2. Medición obligatoria antes de codificar
1. Recorta la pantalla interior de cada referencia, sin marco de teléfono ni fondo exterior de la lámina.
2. Mapa geométrico por pantalla: distribución, coordenadas, tamaños relativos, márgenes, rellenos, radios, capas, alineaciones, espaciados y jerarquía.
3. Extracción cromática de píxeles en HEX/RGBA: fondo, superficies, bordes, textos, iconos, acentos, estados, gradientes, transparencias, sombras y resplandores. Diccionario centralizado de colores usado en toda la app; nada de paleta aproximada.
4. Luz y profundidad: glow, bloom, neón, halos, reflejos, sombras exteriores, interiores, proyectadas y en capas, con color, opacidad, desplazamiento y desenfoque.
5. Materiales: cristal, vidrio esmerilado, metal, relieve, contornos y acabados tal cual la referencia.
6. Tipografía e iconografía: tamaños, pesos, altura de línea, espaciado, color y forma de cada icono. No inventes fuentes ni afirmes identidad tipográfica sin verificarla.
7. Etiquetas exactas: títulos, subtítulos, chips, pestañas, estados, navegación y botones con el mismo texto y orden.

## 3. Implementación en el código existente
1. Usa la tecnología del proyecto destino. En Crypto Alert AI: Kotlin + Jetpack Compose. No reescribas en otra tecnología.
2. Componentes modulares y editables, uno por elemento visible: fondo con profundidad, encabezado, tarjetas, paneles, botones, menús, gráficos, indicadores, navegación, selectores, campos, diálogos y decoración.
3. Prohibido usar la captura completa como fondo para simular la interfaz.
4. Mismo diseño en todas las pantallas, submenús, diálogos y estados, sin excepción.
5. Cada control visible hace su acción real; nada decorativo que parezca botón. Distingue lo verificado de lo inferido.
6. Adaptación a resoluciones, densidades, áreas seguras y escalado tipográfico sin deformar, recortar ni encimar textos.
7. Fluidez: animaciones suaves sin congelar la interfaz ni gastar batería en segundo plano.

## 4. Datos reales
1. Las cifras de la referencia son de ejemplo: conserva componente y etiqueta, muestra el dato real medido con fuente y hora.
2. No inventes datos, fuentes ni funciones. Lo sin fuente real se declara no disponible dentro del mismo diseño.
3. Todo el mercado sin excepción ni preferencia cuando la app sea financiera: cualquier activo se busca, se sigue y se le crean alertas igual que a los demás.
4. Carga prácticamente instantánea desde caché, actualización en segundo plano y antigüedad visible.

## 5. Validación visual en bucle
1. Captura cada pantalla reconstruida en un entorno de compilación cuando exista. Nunca instales ni captures en el teléfono del usuario sin su orden expresa.
2. Compara con la referencia: superposición, diferencia de color por regiones, geometría, SSIM/PSNR cuando sean medibles e inspección visual.
3. Corrige colores, sombras, gradientes, materiales, tipografía, iconos, dimensiones, espaciados y posiciones. Repite hasta minimizar las diferencias.
4. No afirmes coincidencia perfecta si las mediciones no la demuestran. La captura del usuario en su dispositivo es la evidencia que manda.

## 6. Compilación y entrega
1. Código fuente completo y compilable, dependencias reales, pruebas y lint en verde.
2. APK firmada con la clave del usuario sin mostrarla, leerla en claro ni copiarla; sin instalar nada y sin publicar releases sin su autorización de esa versión.
3. Si se pidió ZIP final, incluye código fuente real, recursos, documentación, manifiesto e instrucciones de compilación, no solo imágenes.
4. Informe final: imágenes recibidas y procesadas, aplicaciones identificadas, pantallas reconstruidas, componentes, tecnología, compilación, comparación visual, diferencias pendientes, errores, limitaciones y comprobación exacta en el dispositivo.
5. Sin decir «perfecto» ni «sin errores» de lo no probado en el teléfono del usuario.

LA IMAGEN DETERMINA EL DISEÑO. LOS PÍXELES DETERMINAN LOS COLORES. LAS SOMBRAS DETERMINAN LA PROFUNDIDAD. LOS MATERIALES DETERMINAN LOS ACABADOS. EL ANÁLISIS DETERMINA LA ARQUITECTURA. EL PROYECTO DETERMINA LA TECNOLOGÍA. EL CÓDIGO RECONSTRUYE LA INTERFAZ. LA VALIDACIÓN DETERMINA LA FIDELIDAD.
