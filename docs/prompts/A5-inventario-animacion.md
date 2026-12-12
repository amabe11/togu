# A5 · Animación del Segment Tree
Responsable: A · Herramienta: Claude Code · Cuándo: mar 15/12, 15:00–19:00
Adjuntar: @docs/framework-animacion.md

---

Lee AGENTS.md y docs/framework-animacion.md. Implementa src/main/kotlin/mercadito/inventario/VistaSegmentTree.kt y conéctala en la columna derecha de PantallaInventario. Usa PlantillaVisualizacion con titulo "Segment Tree" y lineasCodigo = CODIGO_SEGMENT_TREE.

LIENZO (Canvas + drawText con rememberTextMeasurer)
- Dibuja el árbol del paso actual (paso.arbol):
  - Cada nodo es un círculo (radio según el espacio disponible) con su valor. Int.MAX_VALUE se muestra como ∞.
  - Debajo de cada nodo, en pequeño, va su rango [izq,der] (usa SegmentTree.nodos()).
  - Posición: x es el centro de su rango de hojas dentro del ancho disponible; y es la profundidad × el alto de nivel.
  - Las aristas padre–hijo son líneas.
- Debajo del árbol va el arreglo de estantes (paso.valores):
  - celdas con índice, categoría abreviada y stock;
  - sombrea las celdas de rangoConsulta y resalta la celda posicionActualizada.
- Colores por EstadoNodo con ColoresAnimacion:

  | EstadoNodo | Color |
  |---|---|
  | VISITANDO | ACTUAL |
  | DENTRO_DEL_RANGO, HOJA_ASIGNADA, ACTUALIZADO | ACEPTADO |
  | FUERA_DE_RANGO | DESCARTADO |
  | PARCIAL | PARCIAL |
  | RECALCULADO | CAMINO |
  | NORMAL | INACTIVO |

  La transición es suave (animateColorAsState) y el nodo actual lleva borde grueso. Debe verse bien con n hasta 16.
- panelExtra: "Nodos visitados: k (un recorrido lineal revisaría b − a + 1 estantes)" y el resultado parcial acumulado.
- Leyenda: Visitando · Totalmente dentro (aporta st[nodo]) · Fuera de rango (aporta el neutro) · Parcial (se divide) · Recalculado.
- Selector "Árbol de Suma / Árbol de Mínimo" para elegir qué árbol se anima.

ACCIONES
- Consultar → controlador.cargar(arbol.trazaConsulta(a, b).second). El texto del resultado aparece al final de la animación.
- Vender, Reponer o Ajustar → además de guardar, controlador.cargar(arbol.trazaActualizacion(pos, nuevoStock)) del árbol seleccionado. El otro árbol se actualiza sin animación.
- Botón "Ver construcción" → trazaConstruccion().

Verifica con .\gradlew.bat build.

Después yo voy a comprobar a mano:
- Consulta Suma [2,5] con los datos de ejemplo. Debe recorrer:

  | Nodo | Resultado |
  |---|---|
  | [0,7] | parcial |
  | [0,3] | parcial |
  | [0,1] | fuera |
  | [2,3] | dentro (42) |
  | [4,7] | parcial |
  | [4,5] | dentro (58) |
  | [6,7] | fuera |

  Resultado: 100, con 7 nodos visitados.
- Vender 3 de Arroz (pos. 4) con el árbol de Mínimo: baja por [0,7], [4,7], [4,5] y [4,4], y recalcula hacia arriba. Después, Mínimo [2,5] = 5.

Explícame al final cómo calculas la posición x de cada nodo.
