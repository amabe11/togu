# B4 · Pantalla de envíos
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: lun 14/12, 14:00–17:30
Adjuntar: @src/main/kotlin/mercadito/envios/CapacidadMinima.kt @src/main/kotlin/mercadito/envios/EnviosRepositorio.kt @src/main/kotlin/mercadito/envios/ModelosEnvios.kt

---

Reemplaza el contenido de src/main/kotlin/mercadito/envios/PantallaEnvios.kt por la pantalla real del módulo Envíos (Compose Desktop + Material 3). Debe seguir existiendo @Composable fun PantallaEnvios().

DISEÑO EN DOS COLUMNAS
- Columna izquierda (~40%, con scroll vertical):
  - "Cola de despacho":
    - Tabla con N°, Descripción y Peso (kg), y botones ↑ ↓ en cada fila (usa EnviosRepositorio.moverPaquete).
    - Botones Agregar, Editar y Eliminar, con AlertDialog que valida peso entero > 0 y descripción no vacía.
    - Resumen: cantidad de paquetes, peso total y paquete más pesado.
  - "Parámetros": campo numérico "Días disponibles (D)" (entero ≥ 1) y botón "Calcular capacidad mínima", deshabilitado si no hay paquetes.
  - "Resultado":
    - Texto grande, por ejemplo "Capacidad mínima: 150 kg".
    - Debajo, el plan de carga con asignacionDias(capacidad): "Día 1: paquetes 1–5 (150 kg) · Día 2: paquetes 6–7 (130 kg) · …".
    - La cantidad de iteraciones de la búsqueda.
  - "Historial": los últimos cálculos (EnviosRepositorio.listarCalculos()).
- Columna derecha (~60%): por ahora, un Box con el texto "Visualización (B5)".

COMPORTAMIENTO
- Al presionar Calcular:
  1. crea val pasos = mutableListOf<PasoBusqueda>();
  2. llama a CapacidadMinima(pesos, dias).resolver(pasos) y muestra el resultado;
  3. guarda el cálculo con EnviosRepositorio.guardarCalculo(...), con iteraciones = pasos.last().iteraciones.size;
  4. guarda la lista de pasos en un estado, para la animación de B5.
- Después de cada cambio, recarga la lista desde el repositorio.
- Errores con Snackbar.

Si no puedes editar archivos, entrega el archivo completo. Al final, explícame cómo se conecta el botón Calcular con el algoritmo y con la base de datos.
