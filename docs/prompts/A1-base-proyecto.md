# A1 · Base del proyecto
Responsable: A · Herramienta: Claude Code · Cuándo: sáb 12/12, 11:15–14:00
Adjuntar: nada extra (CLAUDE.md ya importa AGENTS.md)

---

Soy A, líder técnico del equipo. Lee AGENTS.md completo. El repo solo tiene README.md, AGENTS.md, CLAUDE.md y docs/. Crea la BASE del proyecto para que los 3 integrantes puedan trabajar en paralelo desde hoy.

1) GRADLE (Kotlin DSL, un solo módulo JVM)
- Si no existe el Gradle Wrapper (gradlew, gradlew.bat, gradle/wrapper/), genéralo con una versión 9.x reciente. Para eso, descarga la distribución oficial de Gradle a una carpeta temporal FUERA del repo y ejecuta `gradle wrapper`. No inventes gradle-wrapper.jar.
- settings.gradle.kts:
  - rootProject.name = "mercadito"
  - pluginManagement con gradlePluginPortal(), mavenCentral() y google()
  - plugin org.gradle.toolchains.foojay-resolver-convention
- build.gradle.kts:
  - Plugins: kotlin("jvm"), org.jetbrains.compose y org.jetbrains.kotlin.plugin.compose, en versiones estables recientes y compatibles entre sí.
  - Dependencias: compose.desktop.currentOs, compose.material3, compose.materialIconsExtended, org.xerial:sqlite-jdbc (última estable) y testImplementation(kotlin("test")).
  - kotlin { jvmToolchain(21) } y tasks.test { useJUnitPlatform() }.
  - compose.desktop.application:
    - mainClass = "mercadito.MainKt"
    - nativeDistributions con targetFormats(Msi, Exe, Dmg, Deb), packageName = "Mercadito", packageVersion = "1.0.0" y modules("java.sql"). Sin java.sql, SQLite falla en la app empaquetada.
- gradle.properties: kotlin.code.style=official, org.gradle.jvmargs=-Xmx2g, org.gradle.caching=true.
- .gitignore: .gradle/, build/, .kotlin/, .idea/, *.iml, out/, local.properties, *.db, .DS_Store.

2) CÓDIGO BASE (paquete mercadito, en src/main/kotlin/mercadito/)
- Main.kt: llama a BaseDeDatos.inicializar() y abre application { Window(...) } de 1280×800 con título "Sistema Mercadito", que muestra App().
- app/Tema.kt: @Composable TemaMercadito(content) con MaterialTheme de Material 3. Paleta propia: verde mercado como primario y naranja como secundario. Tipografía grande, legible en un proyector.
- app/App.kt:
  - enum class Pantalla(val titulo: String) { INICIO, INVENTARIO, ENVIOS, SEDES }.
  - Un Row con NavigationRail (icono y etiqueta por pantalla) y, a la derecha, la pantalla seleccionada.
  - Navegación por estado, sin librerías.
- app/PantallaInicio.kt:
  - Título y descripción del sistema.
  - 3 tarjetas, una por módulo, con problema, algoritmo, complejidad y responsable. Cada tarjeta navega a su módulo.
  - Botón "Restaurar datos de ejemplo" con diálogo de confirmación, que llama a BaseDeDatos.restaurarDatosDeEjemplo().
- inventario/PantallaInventario.kt, envios/PantallaEnvios.kt y sedes/PantallaSedes.kt: un @Composable por archivo (PantallaInventario(), PantallaEnvios(), PantallaSedes()) que muestra "Módulo en construcción, responsable A/B/C". Cada integrante lo reemplazará.
- animacion/PasoAnimacion.kt: SOLO la interfaz del contrato, copiada exacta de AGENTS.md, con KDoc en español:
  interface PasoAnimacion { val descripcion: String; val lineaCodigo: Int; val esHito: Boolean get() = false }

3) BASE DE DATOS: datos/BaseDeDatos.kt (object BaseDeDatos)
- var rutaArchivo: String = <carpeta del usuario>/.mercadito/mercadito.db. Crea la carpeta si no existe. Los tests la cambian por un archivo temporal.
- fun conexion(): java.sql.Connection. Abre DriverManager con "jdbc:sqlite:$rutaArchivo" y ejecuta PRAGMA foreign_keys = ON.
- fun inicializar(): crea las tablas si no existen. Siembra los datos de ejemplo SOLO si la tabla estante está vacía.
- fun restaurarDatosDeEjemplo(): en UNA transacción, hace DROP de todas las tablas (en orden inverso por las claves foráneas), las vuelve a crear y siembra los datos.
- Esquema EXACTO:
CREATE TABLE IF NOT EXISTS estante (
  id INTEGER PRIMARY KEY,
  posicion INTEGER NOT NULL,                 -- índice 0..N-1 en el arreglo del Segment Tree
  categoria TEXT NOT NULL,
  producto TEXT NOT NULL,
  stock INTEGER NOT NULL CHECK (stock >= 0)
);
CREATE TABLE IF NOT EXISTS movimiento_inventario (
  id INTEGER PRIMARY KEY,
  estante_id INTEGER NOT NULL REFERENCES estante(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL CHECK (tipo IN ('VENTA','REPOSICION','AJUSTE')),
  cantidad INTEGER NOT NULL,
  stock_resultante INTEGER NOT NULL,
  fecha TEXT NOT NULL DEFAULT (datetime('now','localtime'))
);
CREATE TABLE IF NOT EXISTS paquete (
  id INTEGER PRIMARY KEY,
  orden INTEGER NOT NULL,                    -- posición en la cola de despacho (1..N)
  descripcion TEXT NOT NULL,
  peso INTEGER NOT NULL CHECK (peso > 0)     -- kg
);
CREATE TABLE IF NOT EXISTS calculo_envio (
  id INTEGER PRIMARY KEY,
  dias INTEGER NOT NULL CHECK (dias > 0),
  cantidad_paquetes INTEGER NOT NULL,
  capacidad_minima INTEGER NOT NULL,
  iteraciones INTEGER NOT NULL,
  fecha TEXT NOT NULL DEFAULT (datetime('now','localtime'))
);
CREATE TABLE IF NOT EXISTS sede (
  id INTEGER PRIMARY KEY,
  nombre TEXT NOT NULL UNIQUE,
  x REAL NOT NULL CHECK (x BETWEEN 0 AND 1), -- posición relativa en el lienzo
  y REAL NOT NULL CHECK (y BETWEEN 0 AND 1)
);
CREATE TABLE IF NOT EXISTS ruta (
  id INTEGER PRIMARY KEY,
  origen_id INTEGER NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
  destino_id INTEGER NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
  distancia INTEGER NOT NULL CHECK (distancia > 0),   -- km: Dijkstra exige pesos no negativos
  CHECK (origen_id < destino_id),                     -- no dirigida: se guarda una sola vez
  UNIQUE (origen_id, destino_id)
);
- Datos de ejemplo EXACTOS (ids explícitos):
INSERT INTO estante (id, posicion, categoria, producto, stock) VALUES
 (1,0,'Lácteos','Leche entera 1 L',25), (2,1,'Lácteos','Yogur bebible 1 L',40),
 (3,2,'Bebidas','Gaseosa 2 L',12), (4,3,'Bebidas','Jugo de durazno 1 L',30),
 (5,4,'Abarrotes','Arroz 1 kg',8), (6,5,'Abarrotes','Fideo 400 g',50),
 (7,6,'Limpieza','Detergente 1 kg',15), (8,7,'Limpieza','Jabón de tocador',22);
INSERT INTO paquete (id, orden, descripcion, peso) VALUES
 (1,1,'Bolsas de arroz',10), (2,2,'Sacos de azúcar',20), (3,3,'Cajas de fideo',30),
 (4,4,'Bidones de aceite',40), (5,5,'Sacos de harina',50), (6,6,'Cajas de leche',60),
 (7,7,'Packs de gaseosa',70), (8,8,'Cajas de detergente',80), (9,9,'Cajones de fruta',90),
 (10,10,'Cajones de verdura',100);
INSERT INTO sede (id, nombre, x, y) VALUES
 (1,'Almacén Central',0.08,0.50), (2,'Sede Norte',0.35,0.15), (3,'Sede Sur',0.35,0.85),
 (4,'Sede Centro',0.60,0.50), (5,'Sede Este',0.92,0.25), (6,'Sede Feria',0.88,0.82);
INSERT INTO ruta (id, origen_id, destino_id, distancia) VALUES
 (1,1,2,4), (2,1,3,2), (3,2,3,1), (4,2,4,5), (5,3,4,8),
 (6,3,6,10), (7,4,5,3), (8,4,6,2), (9,5,6,6);

4) TESTS: src/test/kotlin/mercadito/datos/BaseDeDatosTest.kt, con una BD temporal:
- Después de inicializar() hay 8 estantes, 10 paquetes, 6 sedes y 9 rutas.
- restaurarDatosDeEjemplo() vuelve a dejar esos conteos, aunque se hayan borrado o agregado filas.
- La BD rechaza una ruta con distancia 0 y una ruta con origen_id >= destino_id.

5) README.md inicial:
- Nombre y descripción en 3 líneas.
- Requisitos: JDK 21 o posterior, o el JBR de Android Studio. No hace falta instalar Gradle.
- Cómo ejecutar (.\gradlew.bat run) y cómo correr los tests (.\gradlew.bat test).
- Tabla de integrantes A, B y C con su módulo.

VERIFICACIÓN
Ejecuta .\gradlew.bat build y .\gradlew.bat test, y corrige hasta que los dos pasen. NO ejecutes run.

AL FINAL dame:
(a) la lista de archivos creados;
(b) una explicación en 10 líneas de cómo está organizada la base, para poder explicarla en la defensa;
(c) qué debo revisar yo al abrir la app con .\gradlew.bat run.
