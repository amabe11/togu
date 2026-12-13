# Reporte de integración (A6)

Rama: `feature/integracion` (basada en `main` con los PR #1–#5). Fecha: 12/12/2026.

## 1. Estado de build, tests y empaquetado

| Verificación | Resultado |
|---|---|
| `.\gradlew.bat build` | ✅ BUILD SUCCESSFUL (2 avisos del compilador, ver B y C) |
| `.\gradlew.bat test` | ✅ 64 tests, 0 fallos |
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
| envios.CapacidadMinimaTest | 10 | 0 |
| envios.EnviosRepositorioTest | 7 | 0 |
| sedes.DijkstraTest | 7 | 0 |
| sedes.SedesRepositorioTest | 4 | 0 |

**Ejecutable de respaldo:** `build/compose/binaries/main/app/Mercadito/Mercadito.exe` (unos 168 MB con el runtime Java 21 incluido). Para llevarlo a otra PC hay que copiar **toda la carpeta** `Mercadito/`, no solo el `.exe`. No necesita JDK instalado.

## 2. Hallazgos por responsable

### A (base, framework, inventario e integración)
| Archivo | Descripción | Estado |
|---|---|---|
| `build.gradle.kts` | `createDistributable` fallaba con "'jpackage.exe' is missing": Compose empaquetaba con el `JAVA_HOME` (el JBR de Android Studio, que no trae jpackage). Ahora `javaHome` apunta al JDK 21 del toolchain (foojay). | Corregido |
| `animacion/DemoAnimacion.kt` | Demo provisional del framework. | Eliminada |
| `app/PantallaInicio.kt` | Pantalla final: título, 3 tarjetas con botón "Ir a …" y complejidades finales, "Restaurar datos de ejemplo" e "Integrantes". | Hecho |
| `app/PantallaInicio.kt` (`SeccionIntegrantes`) | Muestra "Integrante A/B/C": faltan los nombres reales. | Pendiente |
| `docs/framework-animacion.md` | Apuntaba a la demo; ahora apunta a `inventario/VistaSegmentTree.kt`. | Corregido |
| `build.gradle.kts` | Avisos de deprecación de `compose.desktop.currentOs`, `compose.material3` y `compose.materialIconsExtended` (Compose 1.13). No rompen nada. | Aceptado |
| `inventario/` | Sin fallos. Falta la prueba manual INV-01..07 de `docs/plan-pruebas.md`. | Pendiente |

### B (envíos)
| Archivo | Descripción |
|---|---|
| `envios/PanelIteraciones.kt:263` | Aviso "Condition is always 'true'": en `enEvaluacion && paso != null`, `paso` ya no puede ser null ahí. Quitar la parte redundante. |
| `envios/PantallaEnvios.kt:265-272` | La leyenda usa `ACEPTADO` dos veces ("der" y "En límite"), así que dos cosas distintas se ven del mismo verde. Usar un color distinto para `der` (por ejemplo `CAMINO`) o fusionar los ítems. |
| `envios/VistaBusquedaBinaria.kt` (líneas 157, 162, 176, 191, 206, 283, 300, 359, 366) | Textos del lienzo de 10–12 sp: se leen mal en el proyector. Subir a 13 sp como mínimo (o escalar según el espacio). |
| `envios/PanelIteraciones.kt` (líneas 373, 382, 392, 402, 421, 477) | Mismo problema: etiquetas del gráfico en 10 sp. |
| `envios/PantallaEnvios.kt:274` | `PlantillaVisualizacion` usa el panel lateral por defecto (380 dp) en una columna del 66 %: a 1280×800 el lienzo queda en unos 330 dp. Pasar `anchoPanelLateral = 300.dp`. El botón para ocultar el panel izquierdo ayuda. |
| `envios/PantallaEnvios.kt:188-193` | El título "Gestión de Envíos" va en color primario, y el de Inventario en color de texto normal. Unificar: `headlineSmall`, negrita, `onSurface`, sin icono, o con icono en todos. |
| `envios/PantallaEnvios.kt` (secciones) | Mezcla `ElevatedCard` y `OutlinedCard`; Inventario usa `Card`. Conviene un solo estilo de tarjeta por pantalla. |
| `README.md` | Los comandos (`.\gradlew.bat run` y `.\gradlew.bat test`) y la ruta de la BD (`~/.mercadito/mercadito.db`) son correctos. Falta el contenido de B7 (guion y diapositivas). |

### C (sedes)
| Archivo | Descripción |
|---|---|
| `sedes/` (falta `VistaMatriz.kt`) | **C7 no está implementado.** La pestaña "Matriz" (`PantallaSedes.kt:521-525`) muestra "Matriz de distancias completas (se implementa en C7)". `matrizDistancias()` ya existe y tiene test: falta solo la vista. |
| `README.md:1` | El PR #4 (`feature/sedes`) agregó un espacio antes de `# Sistema Mercadito`. Se ve bien igual, pero ese archivo está fuera del paquete de C: revertir el cambio. |
| `gradle/gradle-daemon-jvm.properties` | El PR #4 agregó este archivo (generado con `updateDaemonJvm`) con `toolchainVersion=25`. Obliga a que el daemon de Gradle corra con JDK 25 en todas las PCs y, si no lo tienen, lo descarga. Es configuración compartida del build (le toca a A) y el proyecto solo exige JDK 21 o posterior. **Resuelto:** A lo borró en `feature/integracion`; build y tests siguen en verde. C no debe volver a generarlo. |
| `sedes/PantallaSedes.kt:432` | Aviso de deprecación: `TabRow` → usar `PrimaryTabRow`. |
| `sedes/PantallaSedes.kt` | La pantalla no tiene título; Inventario y Envíos tienen uno `headlineSmall` arriba a la izquierda. Agregar "Sedes" con el mismo estilo. |
| `sedes/PantallaSedes.kt:125-128` | Si `cargarGrafo()` falla, se queda para siempre en "Cargando grafo de sedes…". Mostrar el error y un botón para reintentar. |
| `sedes/PantallaSedes.kt:727` | La extensión `showSnapshot` solo llama a `showSnackbar`, y el nombre confunde. Llamar a `showSnackbar` directamente. |
| `sedes/VistaDijkstra.kt:83-87` | Doble título: "Animación paso a paso de Dijkstra" encima del título de la plantilla ("Dijkstra desde …"). Dejar solo el botón "Animar". |
| `sedes/VistaDijkstra.kt:102` | Panel lateral por defecto (380 dp) en una columna del 65 % y además `PanelExtraDijkstra` de 180 dp fijos: el lienzo del grafo queda chico. Pasar `anchoPanelLateral = 300.dp` y bajar el alto del panel extra o hacerlo plegable. |
| `sedes/VistaGrafo.kt` (líneas 192, 268, 288) | Etiquetas del lienzo de 11–12 sp: subir a 13 sp como mínimo para el proyector. |
| `sedes/VistaDijkstra.kt`, `sedes/PantallaSedes.kt` | Las tarjetas usan `surfaceVariant`; en Inventario se usa `Card` por defecto. Detalle menor de consistencia. |

**Lo que sí es consistente en los 3 módulos:** los tres usan `PlantillaVisualizacion` y `rememberControladorAnimacion`, los colores salen siempre de `ColoresAnimacion` (no hay colores sueltos en los módulos), errores con Snackbar, el layout de dos columnas (izquierda ~35 % con scroll, derecha la animación) y los algoritmos sin imports de Compose ni de `java.sql`.

## 3. Checklist para la v1.0
- [ ] **C:** implementar C7 (`sedes/VistaMatriz.kt`) y conectarlo en la pestaña "Matriz".
- [ ] **B y C:** aplicar los ajustes visuales de arriba (fuentes ≥ 13 sp, leyenda de Envíos, títulos, `anchoPanelLateral = 300.dp`).
- [ ] **C:** revertir el espacio en `README.md:1` (cambio fuera de su paquete).
- [x] **A:** borrar `gradle/gradle-daemon-jvm.properties`, que agregó el PR #4 (hecho en `feature/integracion`).
- [ ] **B y C:** dejar el build sin avisos del compilador (`PanelIteraciones.kt:263`, `PantallaSedes.kt:432`).
- [ ] **A:** poner los nombres reales de los integrantes en `PantallaInicio.kt` (`SeccionIntegrantes`).
- [ ] **B:** README final, guion y diapositivas (B7). Usar los nombres reales en la tabla de integrantes.
- [ ] **Todos:** ejecutar `docs/plan-pruebas.md` completo (INV, ENV, SED) con `.\gradlew.bat run`, empezando con "Restaurar datos de ejemplo", y marcar cada caso.
- [ ] **A:** probar `Mercadito.exe` en otra PC sin JDK. Copiar la carpeta `Mercadito/` completa y verificar que se crea `~/.mercadito/mercadito.db`.
- [ ] **A:** volver a generar `createDistributable` después de los últimos merges y guardar una copia en USB o en la nube.
- [ ] **Todos:** simulacro de defensa (`docs/prompts/X4-simulacro-defensa.md`).
- [ ] **A:** PR de `feature/integracion` → `main` con build y tests en verde.
