# A2 · Framework común de animación
Responsable: A · Herramienta: Claude Code · Cuándo: sáb 12/12, 14:30–18:30
Adjuntar: nada extra (CLAUDE.md ya importa AGENTS.md)

---

Lee AGENTS.md. Implementa el framework común de animación en src/main/kotlin/mercadito/animacion/. PasoAnimacion.kt ya existe: NO cambies su contrato. Lo van a usar los 3 módulos, y B y C trabajan con un asistente de contexto limitado, así que debe ser simple y estar bien documentado.

ARCHIVOS
1. ControladorAnimacion.kt
   - class ControladorAnimacion<T : PasoAnimacion> con estado observable de Compose (mutableStateOf):
     - pasos: List<T>
     - indice: Int
     - reproduciendo: Boolean
     - velocidadMs: Long, entre 100 y 2000, por defecto 700
   - Propiedades derivadas: pasoActual: T?, hayPasos, esUltimo.
   - cargar(nuevosPasos: List<T>, reproducir: Boolean = true): vuelve al paso 0.
   - Controles: reproducir(), pausar(), alternar(), siguiente(), anterior(), irAlInicio(), irAlFinal().
   - irA(i): limita i al rango válido.
   - siguienteHito() y anteriorHito(): saltan al paso siguiente o anterior con esHito = true.
   - Al llegar al último paso, se pausa solo.
   - @Composable fun <T : PasoAnimacion> rememberControladorAnimacion(): ControladorAnimacion<T>. Crea el controlador con remember y lanza un LaunchedEffect que, mientras reproduciendo sea true, espera velocidadMs y avanza un paso.
2. BarraControlesAnimacion.kt
   - Botones con icono Material y tooltip: Inicio, Hito anterior, Anterior, Reproducir/Pausar, Siguiente, Hito siguiente, Final.
   - Slider de progreso arrastrable y el texto "Paso i de n".
   - Slider de velocidad, de Lento a Rápido.
   - Botones deshabilitados cuando no hay pasos.
3. PanelCodigo.kt
   - Líneas de código en fuente monoespaciada, con número de línea.
   - La línea activa lleva fondo resaltado y una barra lateral de color.
   - Auto-scroll suave a la línea activa (LazyColumn + animateScrollToItem).
4. PanelDescripcion.kt: tarjeta con la descripción del paso actual en texto grande y, debajo, los 3 pasos anteriores en gris.
5. ColoresAnimacion.kt
   - object ColoresAnimacion con ACTUAL (azul), ACEPTADO (verde), DESCARTADO (rojo), PARCIAL (ámbar), INACTIVO (gris), CAMINO (morado), TEXTO, BORDE y FONDO_LIENZO. Colores legibles en proyector.
   - data class ItemLeyenda(val color: Color, val texto: String) y @Composable LeyendaColores(items: List<ItemLeyenda>).
6. PlantillaVisualizacion.kt
   - Firma:
     @Composable fun <T : PasoAnimacion> PlantillaVisualizacion(
         controlador: ControladorAnimacion<T>, titulo: String, lineasCodigo: List<String>,
         leyenda: List<ItemLeyenda>, modifier: Modifier = Modifier,
         panelExtra: (@Composable (T?) -> Unit)? = null, lienzo: @Composable (T?) -> Unit)
   - Arriba van el título y la leyenda.
   - A la izquierda va el lienzo, ocupando el espacio disponible, y debajo panelExtra si existe.
   - A la derecha, con ~380 dp de ancho, va PanelCodigo arriba y PanelDescripcion abajo.
   - Abajo de todo va BarraControlesAnimacion.
   - Si no hay pasos, muestra "Ejecuta una operación para ver la animación".
7. DemoAnimacion.kt (provisional)
   - Un PasoDemo y una animación simple: recorrer un arreglo de 8 números buscando el máximo, resaltando el actual y el máximo, con 6 líneas de código.
   - Muéstrala en PantallaInicio, debajo de las tarjetas, con un botón "Probar animación".
   - Sirve para validar el framework. Se quita en A6.
8. docs/framework-animacion.md: guía para B y C de 1 página como máximo. Debe incluir:
   - qué es cada pieza;
   - la firma de cada función pública;
   - un ejemplo completo de uso: definir un PasoX, generar los pasos desde el algoritmo, rememberControladorAnimacion<PasoX>(), controlador.cargar(pasos) y PlantillaVisualizacion con un lienzo Canvas que use drawText con rememberTextMeasurer().

TESTS
src/test/kotlin/mercadito/animacion/ControladorAnimacionTest.kt, solo con la lógica pura:
- cargar reinicia a 0;
- siguiente, anterior e irA no salen del rango;
- siguienteHito salta al hito correcto;
- al llegar al final, reproduciendo queda en false.

VERIFICACIÓN
.\gradlew.bat build y .\gradlew.bat test (no ejecutes run).

Al final, explícame cómo funciona el LaunchedEffect que avanza los pasos y por qué guardamos fotos (snapshots inmutables) en vez de referencias a listas mutables.
