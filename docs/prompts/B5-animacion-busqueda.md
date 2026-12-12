# B5 · Animación de la búsqueda binaria
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: mar 15/12, 14:00–17:30
Adjuntar: @docs/framework-animacion.md @src/main/kotlin/mercadito/animacion/PlantillaVisualizacion.kt @src/main/kotlin/mercadito/envios/CapacidadMinima.kt @src/main/kotlin/mercadito/envios/PantallaEnvios.kt

---

Crea src/main/kotlin/mercadito/envios/VistaBusquedaBinaria.kt con @Composable fun VistaBusquedaBinaria(paso: PasoBusqueda?, pesos: List<Int>, dias: Int). Dibuja un paso de la animación con Canvas + drawText (rememberTextMeasurer) y los colores de mercado.animacion.ColoresAnimacion. Tiene 4 partes:

1. RECTA DEL UNIVERSO DE SOLUCIONES (alto ~110 dp)
   - Línea horizontal de A = max(pesos) a B = sum(pesos), con etiquetas en los extremos.
   - Para convertir un valor v en x: x = margen + (v − A) / (B − A) · (ancho − 2·margen).
   - La zona viva [izq, der] va en ACEPTADO claro y las zonas descartadas en INACTIVO.
   - Marcadores triangulares con etiqueta: izq (ACTUAL), der (ACEPTADO) y mid (PARCIAL). Usa animateFloatAsState para que se deslicen suavemente entre pasos.
2. SIMULACIÓN DEL CAMIÓN PARA EL mid ACTUAL (debajo de la recta)
   - Una fila por día ("Día 1", "Día 2", …).
   - En cada fila, los paquetes ya cargados (según paso.asignacion) como bloques de ancho proporcional al peso, con el número de paquete y su peso adentro. Escala: la capacidad mid ocupa el ancho disponible.
   - Una línea vertical punteada marca la capacidad mid.
   - El paquete que no entra se dibuja en DESCARTADO antes de pasar al día siguiente.
   - Contador "Días usados: k / D", en ACEPTADO si k ≤ D o en DESCARTADO si k > D.
3. VEREDICTO (texto grande), cuando paso.factible != null:
   - "✔ Factible → der = mid (buscamos una capacidad menor)"
   - "✘ No factible → izq = mid + 1"
4. CIERRE: si paso.respuesta != null, tarjeta final "Capacidad mínima = 150 kg" en CAMINO.

INTEGRACIÓN EN PantallaEnvios.kt
- Reemplaza el Box "Visualización (B5)" por:
  PlantillaVisualizacion(controlador, "Búsqueda binaria sobre la respuesta", CODIGO_BUSQUEDA, leyenda) { paso -> VistaBusquedaBinaria(paso, pesos, dias) }
- val controlador = rememberControladorAnimacion<PasoBusqueda>(), y al calcular llama a controlador.cargar(pasos).
- Leyenda: izq, der, mid, zona descartada, paquete que no entra, días dentro del límite.

Si no puedes editar archivos, entrega los archivos completos. Al final, explícame cómo se calcula la posición x de izq, mid y der.
