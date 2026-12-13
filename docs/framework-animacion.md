# Framework de animación (paquete `mercadito.animacion`)

La idea es que el algoritmo se ejecuta **una vez** y va guardando "fotos" (pasos). Después el controlador las reproduce como un video. No se simula nada aparte.

## Piezas y firmas
| Pieza | Qué es | Firma |
|---|---|---|
| `PasoAnimacion` | Contrato que implementa tu paso | `interface PasoAnimacion { val descripcion: String; val lineaCodigo: Int; val esHito: Boolean get() = false }`. `lineaCodigo` cuenta desde 1 |
| `ControladorAnimacion<T>` | Reproductor con estado observable | `pasos`, `indice`, `reproduciendo`, `velocidadMs` (100–2000, por defecto 700), `pasoActual: T?`, `hayPasos`, `esUltimo`. Métodos: `cargar(nuevosPasos, reproducir = true)`, `reproducir()`, `pausar()`, `alternar()`, `siguiente()`, `anterior()`, `irAlInicio()`, `irAlFinal()`, `irA(i)`, `siguienteHito()`, `anteriorHito()` |
| `rememberControladorAnimacion` | Crea el controlador y lo hace avanzar solo | `@Composable fun <T : PasoAnimacion> rememberControladorAnimacion(): ControladorAnimacion<T>` |
| `PlantillaVisualizacion` | Pantalla completa: título, leyenda, lienzo, código, descripción y controles | `PlantillaVisualizacion(controlador, titulo, lineasCodigo: List<String>, leyenda: List<ItemLeyenda>, modifier = Modifier, anchoPanelLateral: Dp = 380.dp, panelExtra: (@Composable (T?) -> Unit)? = null, lienzo: @Composable (T?) -> Unit)` |
| `ColoresAnimacion` | Colores comunes | `ACTUAL` azul, `ACEPTADO` verde, `DESCARTADO` rojo, `PARCIAL` ámbar, `INACTIVO` gris, `CAMINO` morado, `TEXTO`, `BORDE`, `FONDO_LIENZO` |
| `ItemLeyenda` / `LeyendaColores` | Leyenda de colores | `data class ItemLeyenda(val color: Color, val texto: String)`, `LeyendaColores(items, modifier = Modifier)` |
| `PanelCodigo`, `PanelDescripcion`, `BarraControlesAnimacion` | Piezas que ya usa la plantilla; normalmente no se llaman directo | `PanelCodigo(lineas, lineaActiva: Int?, modifier)`, `PanelDescripcion(pasoActual, anteriores, modifier)`, `BarraControlesAnimacion(controlador, modifier)` |

Reglas: el paso es un `data class` **inmutable** (copia las listas con `toList()`). El algoritmo recibe `pasos: MutableList<PasoX>? = null` y devuelve el mismo resultado con o sin pasos. `lienzo` también se llama con `null` antes de la primera ejecución, así que puedes dibujar el estado inicial.

## Ejemplo completo
```kotlin
// 1) El paso: una foto inmutable del estado.
data class PasoSuma(
    val arreglo: List<Int>, val i: Int, val suma: Int,
    override val descripcion: String, override val lineaCodigo: Int, override val esHito: Boolean = false,
) : PasoAnimacion

val LINEAS_SUMA = listOf("var suma = 0", "for (i in a.indices)", "    suma += a[i]", "return suma")

// 2) El algoritmo real genera los pasos (archivo sin imports de Compose).
fun sumar(a: List<Int>, pasos: MutableList<PasoSuma>? = null): Int {
    var suma = 0
    pasos?.add(PasoSuma(a.toList(), -1, suma, "Empezamos con suma = 0", 1))
    for (i in a.indices) {
        suma += a[i]
        pasos?.add(PasoSuma(a.toList(), i, suma, "Sumamos a[$i] = ${a[i]} → suma = $suma", 3))
    }
    pasos?.add(PasoSuma(a.toList(), -1, suma, "Resultado: $suma", 4, esHito = true))
    return suma
}

// 3) La pantalla.
@Composable
fun VistaSuma(arreglo: List<Int>) {
    val controlador = rememberControladorAnimacion<PasoSuma>()
    val medidor = rememberTextMeasurer()
    Column {
        Button(onClick = {
            val pasos = mutableListOf<PasoSuma>()
            sumar(arreglo, pasos)
            controlador.cargar(pasos)            // vuelve al paso 0 y reproduce
        }) { Text("Sumar") }
        PlantillaVisualizacion(
            controlador = controlador, titulo = "Suma de un arreglo", lineasCodigo = LINEAS_SUMA,
            leyenda = listOf(ItemLeyenda(ColoresAnimacion.ACTUAL, "Actual")),
            modifier = Modifier.weight(1f),
            panelExtra = { paso -> Text("suma = ${paso?.suma ?: 0}") },
        ) { paso ->
            Canvas(Modifier.fillMaxSize()) {
                arreglo.forEachIndexed { k, valor ->
                    val esquina = Offset(40f + k * 90f, 60f)
                    val color = if (paso?.i == k) ColoresAnimacion.ACTUAL else ColoresAnimacion.INACTIVO
                    drawRect(color, esquina, Size(80f, 80f))
                    val texto = medidor.measure("$valor", TextStyle(fontSize = 22.sp, color = Color.White))
                    drawText(texto, topLeft = esquina + Offset(40f - texto.size.width / 2, 40f - texto.size.height / 2))
                }
            }
        }
    }
}
```
Ejemplo real funcionando: `src/main/kotlin/mercadito/inventario/VistaSegmentTree.kt` (lienzo con Canvas + drawText, panelExtra y `anchoPanelLateral`).
Si la plantilla está dentro de un `verticalScroll`, dale una altura fija (`Modifier.height(640.dp)`).
