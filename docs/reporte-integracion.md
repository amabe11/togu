# Reporte de integración (A6)

Rama: `feature/integracion` (basada en `main` con los PR #1–#5). Fecha: 12/12/2026.

## 1. Estado de build, tests y empaquetado

| Verificación | Resultado |
|---|---|
| `.\gradlew.bat build` | ✅ BUILD SUCCESSFUL, sin avisos del compilador |
| `.\gradlew.bat test` | ✅ 73 tests, 0 fallos |
| `.\gradlew.bat createDistributable` | ✅ después de corregir `build.gradle.kts` (ver A) |
| `modules("java.sql")` en `build.gradle.kts` | ✅ presente, y `java.sql` aparece en `runtime/release` del paquete |

Tests por clase:

| Clase | Tests | Fallos |
|---|---|---|
| animacion.ControladorAnimacionTest | 6 | 0 |
| datos.BaseDeDatosTest | 5 | 0 |
| inventario.SegmentTreeTest | 9 | 0 |
| inventario.InventarioRepositorioTest | 9 | 0 |
| inventario.EstadoInventarioTest | 7 | 0 |
| envios.CapacidadMinimaTest | 12 | 0 |
| envios.EnviosRepositorioTest | 7 | 0 |
| sedes.DijkstraTest | 11 | 0 |
| sedes.SedesRepositorioTest | 7 | 0 |

**Ejecutable de respaldo:** `build/compose/binaries/main/app/Mercadito/Mercadito.exe` (unos 168 MB con el runtime Java 21 incluido). Para llevarlo a otra PC hay que copiar **toda la carpeta** `Mercadito/`, no solo el `.exe`. No necesita JDK instalado.

## 2. Hallazgos por responsable

### A (base, framework, inventario e integración)
| Archivo | Descripción | Estado |
|---|---|---|
| `build.gradle.kts` | `createDistributable` fallaba con "'jpackage.exe' is missing": Compose empaquetaba con el `JAVA_HOME` (el JBR de Android Studio, que no trae jpackage). Ahora `javaHome` apunta al JDK 21 del toolchain (foojay). | Corregido |
| `animacion/DemoAnimacion.kt` | Demo provisional del framework. | Eliminada |
| `app/PantallaInicio.kt` | Pantalla final: título, 3 tarjetas con botón "Ir a …" y complejidades finales, "Restaurar datos de ejemplo" e "Integrantes". | Hecho |
| `app/PantallaInicio.kt` (`SeccionIntegrantes`) | Muestra los nombres reales (Alvin Alejo, Diego Machicao, Paolo Elias), igual que el README. | Corregido |
| `docs/framework-animacion.md` | Apuntaba a la demo; ahora apunta a `inventario/VistaSegmentTree.kt`. | Corregido |
| `build.gradle.kts` | Avisos de deprecación de `compose.desktop.currentOs`, `compose.material3` y `compose.materialIconsExtended` (Compose 1.13). No rompen nada. | Aceptado |
| `inventario/` | Sin fallos. Falta la prueba manual INV-01..07 de `docs/plan-pruebas.md`. | Pendiente |

### B (envíos)
Las correcciones de abajo las hizo A en `feature/pulido-final` (13/12), después del PR #11 de B (README, guion, diapositivas y capturas).

| Archivo | Descripción | Estado |
|---|---|---|
| `envios/PanelIteraciones.kt:263` | Aviso "Condition is always 'true'" (`paso != null` sobraba). | Corregido: el build ya no tiene avisos |
| `envios/PantallaEnvios.kt`, `VistaBusquedaBinaria.kt` | La leyenda usaba `ACEPTADO` para "der" y para los paquetes que entran. Ahora `der` (marcador, etiqueta y leyenda) va en `CAMINO`: termina siendo la respuesta, que el gráfico ya marca en morado. "En límite" pasó a "Entra". | Corregido |
| `envios/VistaBusquedaBinaria.kt`, `PanelIteraciones.kt` | Textos del lienzo y del gráfico de 10–12 sp. Ahora 13 sp; el gráfico ganó alto y márgenes para que quepan. | Corregido |
| `envios/PantallaEnvios.kt` | Panel lateral por defecto (380 dp) → `anchoPanelLateral = 300.dp`, como Inventario y Sedes. | Corregido |
| `envios/CapacidadMinima.kt` | `if (pesos.any { it > capacidad }) return false` no aparecía en el código del panel ni en el .cpp. Ahora se muestra (línea 2), está comentado por qué hace falta (un paquete no se parte; desde `resolver()` nunca se cumple) y registra su paso. Los números de línea pasaron a constantes `L_*`. | Corregido |
| `envios/CapacidadMinima.kt` | `diasNecesarios`/`asignacionDias` (tabla y gráfico) se calculaban siempre. Ahora solo con `pasos`, y está comentado que la decisión sale solo de `factibilidad(mid)`. | Corregido |
| `test/envios/` | Tests nuevos: paquete más pesado que la capacidad y líneas de código de cada paso. | Hecho |
| `README.md`, `docs/guion-exposicion.md`, `docs/diapositivas.md` | B7 completo (PR #11). Se agregaron los nombres en la portada y el guion, y el conteo de tests (73). | Hecho |
| `envios/PantallaEnvios.kt` (secciones) | Mezcla `ElevatedCard` y `OutlinedCard`; Inventario usa `Card`. Detalle menor. | Aceptado |

### C (sedes)
C7 llegó en el PR #7. Las correcciones de abajo las hizo A en `feature/correcciones-sedes` (13/12), comparando el código con los prompts C1 y C4–C7.

| Archivo | Descripción | Estado |
|---|---|---|
| `sedes/VistaMatriz.kt` | **C7** implementado (PR #7). | Hecho |
| `sedes/PantallaSedes.kt`, `ModelosSedes.kt` | **La app se cerraba** en tres casos: al calcular con una sede borrada, al agregar una sede con un resultado en pantalla y al pulsar "Ver animación" en la matriz (se usaba el id de la sede como posición). Ahora `calcularRuta` (en `ModelosSedes.kt`) convierte ids a posiciones, y cada recarga del grafo recalcula el resultado o lo limpia. | Corregido |
| `sedes/VistaDijkstra.kt`, `Dijkstra.kt` | **Animación (C6):** el camino final nunca se pintaba (el paso FIN no trae camino); la arista que se relaja nunca se veía en azul; el par nuevo de la cola no salía en verde; la leyenda estaba incompleta; las líneas de código resaltadas no correspondían al código mostrado. Además, al limpiar el resultado quedaba la animación anterior. | Corregido |
| `sedes/VistaGrafo.kt` | Arrastrar una sede escribía en la BD en cada movimiento y el gesto se cortaba. Ahora se guarda al soltar (como pide C4). Letras del lienzo a 13 sp. | Corregido |
| `sedes/PantallaSedes.kt` | Si `cargarGrafo()` fallaba, quedaba en "Cargando…" para siempre: ahora muestra el error y "Reintentar". | Corregido |
| `sedes/SedesRepositorio.kt` | Un nombre repetido mostraba el error crudo de SQLite; ahora "Ya existe una sede llamada '…'". Nombre vacío rechazado. | Corregido |
| `sedes/PantallaSedes.kt` | `TabRow` deprecado → `PrimaryTabRow`; título "Sedes"; se quitó la extensión `showSnapshot`. | Corregido |
| `sedes/VistaDijkstra.kt`, `VistaMatriz.kt` | Título duplicado y panel lateral de 380 dp → 300 dp, como Inventario. | Corregido |
| `sedes/Dijkstra.kt` | Erratas ("tentación", "Ejecucción") y `curr` → `actual`. | Corregido |
| `test/sedes/` | Tests nuevos: grafo de un nodo, camino al propio origen, cada nodo se extrae una vez, líneas de código de cada paso, nombres repetidos y `calcularRuta` con ids. | Hecho |
| `README.md:1` | Espacio antes de `# Sistema Mercadito` (venía del PR #4). | Corregido |
| `gradle/gradle-daemon-jvm.properties` | Lo agregó el PR #4 con `toolchainVersion=25`; A lo borró en `feature/integracion`. C no debe volver a generarlo. | Corregido |
| `sedes/VistaDijkstra.kt`, `sedes/PantallaSedes.kt` | Las tarjetas usan `surfaceVariant`; en Inventario se usa `Card` por defecto. Detalle menor. | Aceptado |

**Lo que sí es consistente en los 3 módulos:** los tres usan `PlantillaVisualizacion` y `rememberControladorAnimacion`, los colores salen siempre de `ColoresAnimacion` (no hay colores sueltos en los módulos), errores con Snackbar, el layout de dos columnas (izquierda ~35 % con scroll, derecha la animación) y los algoritmos sin imports de Compose ni de `java.sql`.

## 3. Checklist para la v1.0
- [x] **C:** implementar C7 (`sedes/VistaMatriz.kt`) y conectarlo en la pestaña "Matriz" (PR #7).
- [x] Ajustes visuales de Envíos (fuentes ≥ 13 sp, leyenda, `anchoPanelLateral = 300.dp`), hechos por A en `feature/pulido-final`.
- [x] Quitar el espacio en `README.md:1` (venía del PR #4).
- [x] **A:** corregir los errores de Sedes que cerraban la app y la animación de Dijkstra (`feature/correcciones-sedes`).
- [ ] **C:** hacer pull de `main` antes de seguir en `feature/sedes`, y repasar las correcciones para la defensa.
- [ ] **B:** hacer pull de `main` y repasar los cambios de `CapacidadMinima.kt` (línea 2 del código mostrado y por qué `diasNecesarios` es solo para la tabla) para la defensa.
- [x] **A:** borrar `gradle/gradle-daemon-jvm.properties`, que agregó el PR #4 (hecho en `feature/integracion`).
- [x] Build sin avisos del compilador.
- [x] **A:** poner los nombres reales de los integrantes en `PantallaInicio.kt` y en la portada de las diapositivas.
- [x] **B:** README final, guion y diapositivas (B7, PR #11).
- [ ] **Todos:** ejecutar `docs/plan-pruebas.md` completo (INV, ENV, SED) con `.\gradlew.bat run`, empezando con "Restaurar datos de ejemplo", y marcar cada caso.
- [ ] **A:** probar `Mercadito.exe` en otra PC sin JDK. Copiar la carpeta `Mercadito/` completa y verificar que se crea `~/.mercadito/mercadito.db`.
- [ ] **A:** volver a generar `createDistributable` después de los últimos merges y guardar una copia en USB o en la nube.
- [ ] **Todos:** simulacro de defensa (`docs/prompts/X4-simulacro-defensa.md`).
- [x] **A:** PR de `feature/integracion` → `main` con build y tests en verde (PR #6).
