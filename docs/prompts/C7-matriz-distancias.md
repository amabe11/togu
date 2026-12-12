# C7 · Matriz de distancias (Dijkstra desde cada sede)
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: mié 16/12, 14:00–17:30
Adjuntar: @src/main/kotlin/mercadito/sedes/Dijkstra.kt @src/main/kotlin/mercadito/sedes/PantallaSedes.kt @docs/framework-animacion.md

---

Crea src/main/kotlin/mercadito/sedes/VistaMatriz.kt y úsala en la pestaña "Matriz" de PantallaSedes. El archivo tiene 4 partes:

1. data class PasoMatriz(val filas: List<List<Int>>, val filaActual: Int?, override val descripcion: String, override val lineaCodigo: Int, override val esHito: Boolean = true) : PasoAnimacion
   - y fun pasosMatriz(G: List<List<Pair<Int, Int>>>, nombres: List<String>): List<PasoMatriz>
   - Ejecuta Dijkstra desde cada sede, con la clase Dijkstra.
   - Genera un paso por cada fila calculada, por ejemplo "Ejecutando Dijkstra desde Sede Norte (2 de 6)".
2. @Composable VistaMatriz, con PlantillaVisualizacion
   - lineasCodigo = las 3 líneas de matrizDistancias más un resumen de dijkstra.
   - Muestra la tabla V×V con los nombres abreviados en filas y columnas, y ∞ cuando no hay camino.
   - La fila actual va resaltada; las ya calculadas, en negro.
   - Botón "Calcular matriz" que carga los pasos en el controlador.
3. Al hacer clic en una celda (i, j):
   - debajo aparece "Sede X → Sede Y: d km por A → B → C" (ejecuta Dijkstra desde i y luego reconstruirCamino(j));
   - y un botón "Ver animación desde Sede X" que cambia a la pestaña Animación con ese origen.
4. Texto fijo: "Complejidad: V ejecuciones × O((V + E) · log V) = O(V · (V + E) · log V). Floyd–Warshall sería O(V³)."

Si no puedes editar archivos, entrega los archivos completos. Después yo verificaré con los datos de ejemplo que la fila de Sede Centro sea [8, 5, 6, 0, 3, 2].
