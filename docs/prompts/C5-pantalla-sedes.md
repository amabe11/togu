# C5 · Pantalla de sedes y ruta más corta
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: lun 14/12, 16:30–20:00
Adjuntar: @src/main/kotlin/mercadito/sedes/SedesRepositorio.kt @src/main/kotlin/mercadito/sedes/ModelosSedes.kt @src/main/kotlin/mercadito/sedes/VistaGrafo.kt @src/main/kotlin/mercadito/sedes/Dijkstra.kt

---

Reemplaza src/main/kotlin/mercadito/sedes/PantallaSedes.kt por la pantalla real del módulo Sedes. Debe seguir existiendo @Composable fun PantallaSedes().

DISEÑO EN DOS COLUMNAS
- Columna izquierda (~35%, con scroll):
  - "Sedes":
    - Lista con el nombre y botones Renombrar y Eliminar (con confirmación).
    - Botón "Agregar sede": activa el modo "haz clic en el mapa para ubicarla" y después un diálogo pide el nombre.
  - "Rutas":
    - Lista del estilo "Sede Norte — Sede Centro: 5 km", con Eliminar.
    - Formulario para agregar una ruta: dos selectores de sede (DropdownMenu) y una distancia entera > 0.
  - "Ruta más corta":
    - Selectores Origen y Destino y botón "Calcular".
    - Resultado: "Almacén Central → Sede Este: 11 km", y el camino con nombres: "Almacén Central → Sede Sur → Sede Norte → Sede Centro → Sede Este".
    - Si no hay camino: "No existe ruta entre esas sedes".
    - Tabla "Distancias desde el origen": sede, dist (∞ si es Int.MAX_VALUE) y predecesor (p, con nombre).
- Columna derecha (~65%):
  - TabRow con 3 pestañas: "Grafo", "Animación" y "Matriz". Las dos últimas, por ahora, con un texto provisional ("se hace en C6" y "se hace en C7").
  - La pestaña Grafo muestra VistaGrafo con el grafo actual:
    - Se pueden arrastrar las sedes; al soltar, se guarda con SedesRepositorio.moverSede.
    - El camino resultante se resalta en ColoresAnimacion.CAMINO, con aristas más gruesas.

COMPORTAMIENTO
- Después de cada cambio, recarga SedesRepositorio.cargarGrafo().
- El cálculo usa Dijkstra(grafo.G, grafo.nombres).dijkstra(indiceOrigen, pasos) y reconstruirCamino(indiceDestino).
- Guarda la lista de pasos en un estado, para la animación de C6.
- Errores con Snackbar.

Si no puedes editar archivos, entrega el archivo completo. Al final, explícame el flujo desde el botón "Calcular" hasta que se resalta el camino.
