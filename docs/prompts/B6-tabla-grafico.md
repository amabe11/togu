# B6 · Tabla de iteraciones y gráfico de monotonía
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: mar 15/12, 17:30–20:00
Adjuntar: @src/main/kotlin/mercadito/envios/CapacidadMinima.kt @src/main/kotlin/mercadito/envios/PantallaEnvios.kt

---

Crea src/main/kotlin/mercadito/envios/PanelIteraciones.kt con @Composable fun PanelIteraciones(paso: PasoBusqueda?, pesos: List<Int>, dias: Int). Este panel extra de la animación tiene 3 partes:

1. TABLA DE ITERACIONES (paso.iteraciones)
   - Columnas: It., izq, der, mid, días necesarios y ¿factible? (✔/✘ con color).
   - La fila de la iteración actual va resaltada.
2. GRÁFICO "DÍAS NECESARIOS VS. CAPACIDAD" (Canvas, ~160 dp de alto)
   - Para las capacidades de A = max a B = sum, dibuja la función escalonada diasNecesarios(c). Calcúlala una sola vez con remember.
   - Una línea horizontal en y = D.
   - Los mids probados como puntos: verdes si fueron factibles, rojos si no.
   - La respuesta final como una línea vertical morada.
   - Título: "La función nunca crece: por eso sirve la búsqueda binaria".
3. COMPARACIÓN AL FINAL: "Búsqueda binaria: 9 llamadas a factibilidad · Búsqueda lineal: 51 llamadas".
   - Búsqueda lineal = respuesta − A + 1.
   - Búsqueda binaria = la cantidad de iteraciones.

Conéctalo en PantallaEnvios.kt pasando panelExtra = { paso -> PanelIteraciones(paso, pesos, dias) } a PlantillaVisualizacion.

Si no puedes editar archivos, entrega los archivos completos. Al final, explícame por qué este gráfico demuestra que la búsqueda binaria es válida para este problema.
