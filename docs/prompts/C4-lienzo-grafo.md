# C4 · Lienzo reutilizable del grafo
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: lun 14/12, 14:00–16:30
Adjuntar: @src/main/kotlin/mercadito/sedes/ModelosSedes.kt @src/main/kotlin/mercadito/animacion/ColoresAnimacion.kt

---

Crea src/main/kotlin/mercadito/sedes/VistaGrafo.kt con un lienzo reutilizable para dibujar el grafo de sedes (Compose Desktop, Canvas + drawText con rememberTextMeasurer):

@Composable fun VistaGrafo(
    grafo: GrafoSedes,
    modifier: Modifier = Modifier,
    colorNodo: (indice: Int) -> Color = { ColoresAnimacion.INACTIVO },
    colorArista: (a: Int, b: Int) -> Color = { _, _ -> ColoresAnimacion.INACTIVO },
    grosorArista: (a: Int, b: Int) -> Float = { _, _ -> 3f },
    etiquetaNodo: (indice: Int) -> String? = { null },        // p. ej. "d = 8" debajo del nombre
    nodoResaltado: Int? = null,
    onClickVacio: ((x: Double, y: Double) -> Unit)? = null,   // clic en zona vacía, coordenadas 0..1
    onClickNodo: ((indice: Int) -> Unit)? = null,
    onArrastrarNodo: ((indice: Int, x: Double, y: Double) -> Unit)? = null
)

DIBUJO
- Cada sede es un círculo de radio ~26 dp, ubicado en (x · ancho, y · alto) con un margen.
- El nombre va centrado debajo del círculo, y la etiqueta opcional debajo del nombre.
- Cada ruta es una línea entre sus dos sedes, con la distancia en un recuadro blanco en el punto medio.
- Fondo ColoresAnimacion.FONDO_LIENZO con bordes redondeados.

INTERACCIÓN (con pointerInput)
- detectTapGestures: un clic sobre un nodo (distancia al centro ≤ radio) llama a onClickNodo; un clic en zona vacía llama a onClickVacio.
- detectDragGestures: arrastra un nodo y, al soltarlo, llama a onArrastrarNodo con las coordenadas limitadas a 0..1.
- Si los callbacks son null, no hay interacción.

Si no puedes editar archivos, entrega el archivo completo. Al final, explícame cómo se convierten las coordenadas 0..1 a píxeles y al revés.
