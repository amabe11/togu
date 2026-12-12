# C6 · Animación de Dijkstra
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: mar 15/12, 14:00–19:30
Adjuntar: @docs/framework-animacion.md @src/main/kotlin/mercadito/animacion/PlantillaVisualizacion.kt @src/main/kotlin/mercadito/sedes/Dijkstra.kt @src/main/kotlin/mercadito/sedes/VistaGrafo.kt @src/main/kotlin/mercadito/sedes/PantallaSedes.kt

---

Crea src/main/kotlin/mercadito/sedes/VistaDijkstra.kt y úsala en la pestaña "Animación" de PantallaSedes:
- PlantillaVisualizacion(controlador, "Dijkstra desde <origen>", CODIGO_DIJKSTRA, leyenda, panelExtra = { paso -> ... }) { paso -> ... }
- val controlador = rememberControladorAnimacion<PasoDijkstra>().
- Un botón "Animar" que hace controlador.cargar(pasos) con los pasos de Dijkstra desde el origen elegido.

LIENZO: reutiliza VistaGrafo con estos parámetros
- colorNodo:

  | Nodo | Color |
  |---|---|
  | actual | ACTUAL |
  | extraído (finalizado) | ACEPTADO |
  | en la cola | PARCIAL |
  | no alcanzado | INACTIVO |
  | del camino (al final) | CAMINO |
- colorArista y grosorArista:
  - aristaActual en ACTUAL y gruesa;
  - si paso.mejora == true, en ACEPTADO; si es false, en DESCARTADO;
  - aristas del árbol de predecesores (p[v], v) en ACEPTADO tenue;
  - camino final en CAMINO, grueso.
- etiquetaNodo: "d = 8" (o "d = ∞").

panelExtra (debajo del lienzo, en dos columnas)
1. "Cola de prioridad (set)":
   - los pares (distancia, nombre) en orden, con el primero marcado como "siguiente en salir";
   - si paso.parBorrado != null, ese par aparece tachado en rojo y el par nuevo en verde.
2. Tabla dist / p por sede: ∞ si es Int.MAX_VALUE y el predecesor por nombre. La fila que cambió en el paso va resaltada.

LEYENDA: nodo actual, finalizado, en la cola, no alcanzado, arista que se relaja, mejora, no mejora, camino final.

Si no puedes editar archivos, entrega los archivos completos. Al final, explícame qué representa cada color y cómo se ve en el panel de la cola el "decrease-key" (borrar el par viejo e insertar el nuevo).
