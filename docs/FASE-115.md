# Fase 115: Rust puntos 1 a 4 (2026-12-24)

Aprobado por Dujani: si del uno al cuatro. Sin cambiar pantalla,
diseno, apartados ni informacion; la interfaz se queda Android.

1. Algoritmos de mercado y noticias: media/desviacion de series
   de Algoritmos31 calculan en Rust (rust/fenxi-core).
2. Calculos, senales y riesgo: correlacion, serie EMA y RSI
   (IaHibrida, MACD usa la serie EMA) calculan en Rust.
3. Filtrado de noticias: RelevanciaNoticias114 busca palabras
   con frontera en Rust, mismas listas y mismas reglas.
4. Vigilancia y alertas: puntuacion Z y media/desviacion de
   anomalias (AnomaliasFlujos, usado por la vigilancia) en Rust.

Puente MotorRust115 (nucleo) con respaldo Kotlin de la misma
matematica si la libreria no carga; sin dato, null declarado.
CI compila libfenxi_rust.so ARM64 y x86_64 con NDK y corre
cargo test antes de las pruebas Android. Version 1.2.0 vc117.
