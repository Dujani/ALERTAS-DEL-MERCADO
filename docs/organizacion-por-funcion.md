# Organización del código por función

Punto 3 de Limpiar y organizar código: archivos movidos de un paquete plano a subpaquetes por función y renombrados por función. Sin compilar, sin push, sin instalar en este punto.

| Antes | Ahora |
|---|---|
| `AlertasCore.kt` | `app/src/main/java/com/dujani/cryptoalert/alertas/ReglasAlerta.kt` |
| `AlertasUi.kt` | `app/src/main/java/com/dujani/cryptoalert/alertas/AlertasUi.kt` |
| `BallenasCore.kt` | `app/src/main/java/com/dujani/cryptoalert/ballenas/Ballenas.kt` |
| `BallenasIntegral.kt` | `app/src/main/java/com/dujani/cryptoalert/ballenas/BallenasIntegral.kt` |
| `Compartir78.kt` | `app/src/main/java/com/dujani/cryptoalert/compartir/CompartirUniversal.kt` |
| `Contornos75.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/Contornos.kt` |
| `Core.kt` | `app/src/main/java/com/dujani/cryptoalert/nucleo/ModelosBase.kt` |
| `Data.kt` | `app/src/main/java/com/dujani/cryptoalert/datos/BaseDatosLocal.kt` |
| `DistribucionReferencia.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/DistribucionReferencia.kt` |
| `EjemploPatronUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PatronEjemploUi.kt` |
| `EjemploUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PanelEjemploUi.kt` |
| `Escena3DOmega.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/Escena3dHaze.kt` |
| `Fase10Core.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/ActualizacionCore.kt` |
| `Fase10Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/ActualizacionUi.kt` |
| `Fase20Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PantallasBaseUi.kt` |
| `Fase21Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/OrdenCuerpoUi.kt` |
| `Fase22Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/DistribucionInternaUi.kt` |
| `Fase24Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/ComponentesPanelUi.kt` |
| `Fase25Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/EspecificacionPanelUi.kt` |
| `Fase26Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/CuerpoTarjetasUi.kt` |
| `Fase27Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/ComponentesUnificadosUi.kt` |
| `Fase28Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/SeccionInicialCore.kt` |
| `Fase29Core.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/NoticiasEstadosCore.kt` |
| `Fase30Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/CapturaDeterministaCore.kt` |
| `Fase31Core.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/OrdenNoticiasCore.kt` |
| `Fase32Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/DensidadCore.kt` |
| `Fase32Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PrimitivasDensasUi.kt` |
| `Fase34Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/InventarioDisenoZipCore.kt` |
| `Fase35Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/InicioReconstruidaCore.kt` |
| `Fase35Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/InicioReconstruidaUi.kt` |
| `Fase36Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/TokensRelieveCore.kt` |
| `Fase37Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/InventarioImagenesCore.kt` |
| `Fase38Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/ImagenesFuturistasCore.kt` |
| `Fase39ApartadosUi.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/ApartadosFaltantesUi.kt` |
| `Fase39Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/SenalDestacadaIa.kt` |
| `Fase40Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/DisenoDoscientosCore.kt` |
| `Fase41Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/CobreIndustrialCore.kt` |
| `Fase41Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/AcentosCobreUi.kt` |
| `Fase42Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/InventarioCobreCore.kt` |
| `Fase42Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PrimitivasCobreUi.kt` |
| `Fase43Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/InventarioPantallasCore.kt` |
| `Fase43Pantallas1.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/PantallasPrincipales.kt` |
| `Fase43Pantallas2.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/PantallasSecundarias.kt` |
| `Fase43Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PrimitivasPantallasUi.kt` |
| `Fase44Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/AcabadoMetalicoCore.kt` |
| `Fase44Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PlacasMetalicasUi.kt` |
| `Fase45Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PielPantallasCore.kt` |
| `Fase45Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PielPantallasUi.kt` |
| `Fase46Core.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/ApartadosCore.kt` |
| `Fase46Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/pantallas/SeccionesUi.kt` |
| `Fase47Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/IndustrialRetrofuturistaCore.kt` |
| `Fase47Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/MaterialesIndustrialesUi.kt` |
| `Fase48Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/TemaAjustesCore.kt` |
| `Fase49Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/IconosGraficaCore.kt` |
| `Fase50Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/MarcasOficialesCore.kt` |
| `Fase50Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/IconoOficialUi.kt` |
| `Fase51Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarSinContornoCore.kt` |
| `Fase51Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/RadarActualizacionUi.kt` |
| `Fase52Core.kt` | `app/src/main/java/com/dujani/cryptoalert/trading/AutoTradingCore.kt` |
| `Fase52Store.kt` | `app/src/main/java/com/dujani/cryptoalert/trading/AlmacenTrading.kt` |
| `Fase52Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/trading/AutoTradingUi.kt` |
| `Fase53Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadaresUnificadosCore.kt` |
| `Fase54Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarAjustesCore.kt` |
| `Fase54Fuentes.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/Fuentes.kt` |
| `Fase54Mercados.kt` | `app/src/main/java/com/dujani/cryptoalert/mercados/DiezMercadosPortafolio.kt` |
| `Fase54Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/CampanaIndustrialUi.kt` |
| `Fase55Apis.kt` | `app/src/main/java/com/dujani/cryptoalert/apis/CatalogoApis.kt` |
| `Fase55Core.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/VentanaActualizacionCore.kt` |
| `Fase56AcercaDe.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/AcercaDe.kt` |
| `Fase56ApisGratuitas.kt` | `app/src/main/java/com/dujani/cryptoalert/apis/ApisGratuitas.kt` |
| `Fase56Aprendizaje.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/AprendizajeProgresivo.kt` |
| `Fase56Indicadores.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/IndicadoresVwap.kt` |
| `Fase56Moneda.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/Moneda.kt` |
| `Fase57Core.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/FormatoActualizacionCore.kt` |
| `Fase57Descarga.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/DescargaActualizacion.kt` |
| `Fase57Idioma.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/Idioma.kt` |
| `Fase58Ia.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/AdministradoresIa.kt` |
| `Fase59EliminarAlerta.kt` | `app/src/main/java/com/dujani/cryptoalert/alertas/EliminarAlerta.kt` |
| `Fase5Core.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/AnomaliasFlujos.kt` |
| `Fase5Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/AnomaliasUi.kt` |
| `Fase60Core.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/DescargaEnVentanaCore.kt` |
| `Fase61Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/ContornoNaranjaCore.kt` |
| `Fase62Core.kt` | `app/src/main/java/com/dujani/cryptoalert/actualizacion/InstalacionFreellmapiCore.kt` |
| `Fase63Mayusculas.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/MayusculasTexto.kt` |
| `Fase64Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarVerdeCore.kt` |
| `Fase65Core.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/NoticiasUniversalesCore.kt` |
| `Fase66Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarBotonesCore.kt` |
| `Fase67Core.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/EtiquetadoNoticiasCore.kt` |
| `Fase67Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/EtiquetadoNoticiasUi.kt` |
| `Fase68Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ajustes/AlturaContornosCore.kt` |
| `Fase69Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/GraficosContornosCore.kt` |
| `Fase69Graficos.kt` | `app/src/main/java/com/dujani/cryptoalert/graficas/GraficosVelasCore.kt` |
| `Fase69Simulador.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/Simulador.kt` |
| `Fase6Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/IaHibrida.kt` |
| `Fase6Ia.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/ClaveRedIa.kt` |
| `Fase6Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/IaUi.kt` |
| `Fase70Core.kt` | `app/src/main/java/com/dujani/cryptoalert/senales/EnviarCopiarSenalesCore.kt` |
| `Fase70Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/senales/EnviarCopiarSenalesUi.kt` |
| `Fase71Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/RepositoriosIa.kt` |
| `Fase71Selector.kt` | `app/src/main/java/com/dujani/cryptoalert/mercados/SelectorMercado.kt` |
| `Fase72Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarRectangularCore.kt` |
| `Fase73Core.kt` | `app/src/main/java/com/dujani/cryptoalert/radar/RadarPuntitosCore.kt` |
| `Fase73Industrial.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/IndustrialGlobalUi.kt` |
| `Fase75Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/NegroBrillanteCore.kt` |
| `Fase76Core.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/NegroBrillanteTotalCore.kt` |
| `Fase77Core.kt` | `app/src/main/java/com/dujani/cryptoalert/graficas/TemporalidadVelasCore.kt` |
| `Fase78Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/SenalDestacadaCore.kt` |
| `Fase7Core.kt` | `app/src/main/java/com/dujani/cryptoalert/servidor/ServidorBackend.kt` |
| `Fase7Red.kt` | `app/src/main/java/com/dujani/cryptoalert/servidor/RedServidorPush.kt` |
| `Fase82Core.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/MotoresLocalesConexion.kt` |
| `Fase8Core.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/EscenariosRiesgos.kt` |
| `Fase8Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/EscenariosUi.kt` |
| `Fase9Core.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/EvaluacionAprendizaje.kt` |
| `Fase9Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/EvaluacionUi.kt` |
| `FuturistaUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/MiniVelasUi.kt` |
| `Graficos75.kt` | `app/src/main/java/com/dujani/cryptoalert/graficas/GraficosVelas.kt` |
| `IntermercadoCore.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/Intermercado.kt` |
| `IntermercadoUi.kt` | `app/src/main/java/com/dujani/cryptoalert/analisis/IntermercadoUi.kt` |
| `KrakenWs.kt` | `app/src/main/java/com/dujani/cryptoalert/datos/KrakenWebSocket.kt` |
| `MainActivity.kt` | `app/src/main/java/com/dujani/cryptoalert/MainActivity.kt` |
| `MercadoCore.kt` | `app/src/main/java/com/dujani/cryptoalert/mercados/CatalogoMercado.kt` |
| `MotorAlertas.kt` | `app/src/main/java/com/dujani/cryptoalert/alertas/MotoresVigilancia.kt` |
| `MotorDiseno.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/MotorDiseno.kt` |
| `MotorInterno78.kt` | `app/src/main/java/com/dujani/cryptoalert/ia/MotorInterno.kt` |
| `MotorVisualOmega.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/MotorVisualShader.kt` |
| `NoticiasCore.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/VerificacionNoticias.kt` |
| `NoticiasUi.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/NoticiasUi.kt` |
| `OmegaUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PrimitivasOmegaUi.kt` |
| `ProximamenteUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/ProximamenteUi.kt` |
| `Relieve1000Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/RelieveUi.kt` |
| `Seguridad52Ui.kt` | `app/src/main/java/com/dujani/cryptoalert/seguridad/SeguridadUi.kt` |
| `TimeframeController.kt` | `app/src/main/java/com/dujani/cryptoalert/graficas/ControlTemporalidad.kt` |
| `Traduccion.kt` | `app/src/main/java/com/dujani/cryptoalert/noticias/TraduccionNoticias.kt` |
| `VelasCore.kt` | `app/src/main/java/com/dujani/cryptoalert/graficas/VelasOhlc.kt` |
| `VisualClonUi.kt` | `app/src/main/java/com/dujani/cryptoalert/diseno/PrimitivasCristalUi.kt` |

## Símbolos renombrados

- `Compartir78` → `CompartirUniversal`
- `Compartir79Core` → `CompartirImagenCompletaCore`
- `Compartir82Core` → `CompartirFullHdCore`
- `Contornos75` → `Contornos`
- `Fase40Core` → `DisenoDoscientosCore`
- `Fase41Core` → `CobreIndustrialCore`
- `Fase42Core` → `InventarioCobreCore`
- `Fase43Core` → `InventarioPantallasCore`
- `Fase44Core` → `AcabadoMetalicoCore`
- `Fase45Core` → `PielPantallasCore`
- `Fase46Core` → `ApartadosCore`
- `Fase47Core` → `IndustrialRetrofuturistaCore`
- `Fase48Core` → `TemaAjustesCore`
- `Fase49Core` → `IconosGraficaCore`
- `Fase50Core` → `MarcasOficialesCore`
- `Fase51Core` → `RadarSinContornoCore`
- `Fase52Store` → `AlmacenTrading`
- `Fase53Core` → `RadaresUnificadosCore`
- `Fase54Core` → `RadarAjustesCore`
- `Fase55Apis` → `CatalogoApis`
- `Fase55Core` → `VentanaActualizacionCore`
- `Fase56Apis` → `ApisGratuitasCore`
- `Fase57Core` → `FormatoActualizacionCore`
- `Fase58Ia` → `AdministradoresIa`
- `Fase59Core` → `EliminarAlertaCore`
- `Fase60Core` → `DescargaEnVentanaCore`
- `Fase61Core` → `ContornoNaranjaCore`
- `Fase62Core` → `InstalacionFreellmapiCore`
- `Fase63Core` → `MayusculasCore`
- `Fase64Core` → `RadarVerdeCore`
- `Fase65Core` → `NoticiasUniversalesCore`
- `Fase66Core` → `RadarBotonesCore`
- `Fase67Core` → `EtiquetadoNoticiasCore`
- `Fase68Core` → `AlturaContornosCore`
- `Fase69Core` → `GraficosContornosCore`
- `Fase69GrafCore` → `GraficosVelasCore`
- `Fase69SimCore` → `SimuladorCore`
- `Fase70Store` → `AlmacenSenales`
- `Fase71Extra` → `RepositoriosIaExtra`
- `Fase71SelectorCore` → `SelectorMercadoCore`
- `Fase72Core` → `RadarRectangularCore`
- `Fase73Core` → `RadarPuntitosCore`
- `Fase73Industrial` → `IndustrialGlobalUi`
- `Fase75Core` → `NegroBrillanteCore`
- `Fase76Core` → `NegroBrillanteTotalCore`
- `Fase77Core` → `TemporalidadVelasCore`
- `Fase78Core` → `SenalDestacadaCore`
- `Graficos75` → `GraficosVelas`
- `MotorInterno78` → `MotorInterno`
- `ServicioDescarga57` → `ServicioDescarga`
- `UniversalAIManager` → `AdministradorUniversalIa`
