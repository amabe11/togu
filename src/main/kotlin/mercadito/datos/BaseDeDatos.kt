package mercadito.datos

import java.io.File
import java.sql.Connection
import java.sql.DriverManager

/**
 * Acceso a la base de datos SQLite del sistema.
 *
 * Es un `object` (singleton) porque toda la app comparte un único archivo de BD.
 * Cada módulo pide una conexión nueva con [conexion] y la cierra con `.use { }`:
 * SQLite abre conexiones muy rápido y así nunca quedan conexiones colgadas.
 */
object BaseDeDatos {

    /**
     * Ruta del archivo de la BD: `~/.mercadito/mercadito.db`.
     * Es `var` para que los tests la cambien por un archivo temporal y no toquen los datos reales.
     */
    var rutaArchivo: String = File(System.getProperty("user.home"), ".mercadito")
        .apply { mkdirs() } // crea la carpeta si no existe; SQLite crea el archivo, pero no la carpeta
        .resolve("mercadito.db")
        .path

    /**
     * Abre una conexión nueva. Úsala siempre con `.use { }` y `PreparedStatement`.
     * Activa las claves foráneas porque SQLite las trae apagadas por defecto en cada conexión.
     */
    fun conexion(): Connection {
        val conexion = DriverManager.getConnection("jdbc:sqlite:$rutaArchivo")
        conexion.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
        return conexion
    }

    /** Crea las tablas si no existen y siembra los datos de ejemplo solo si la BD está vacía. */
    fun inicializar() {
        conexion().use { conexion ->
            conexion.autoCommit = false
            try {
                crearTablas(conexion)
                // Solo se siembra la primera vez: así no se pisan los cambios que hizo el usuario.
                if (contarEstantes(conexion) == 0) sembrarDatos(conexion)
                conexion.commit()
            } catch (e: Exception) {
                conexion.rollback()
                throw e
            }
        }
    }

    /**
     * Borra todo y vuelve a los datos de ejemplo. Se hace en UNA transacción:
     * si algo falla a la mitad, el rollback deja la BD como estaba y no a medio restaurar.
     */
    fun restaurarDatosDeEjemplo() {
        conexion().use { conexion ->
            conexion.autoCommit = false
            try {
                conexion.createStatement().use { st ->
                    // Orden inverso de dependencias: primero las tablas que apuntan a otras
                    // (ruta -> sede, movimiento_inventario -> estante), para no romper claves foráneas.
                    for (tabla in TABLAS_ORDEN_DROP) st.execute("DROP TABLE IF EXISTS $tabla")
                }
                crearTablas(conexion)
                sembrarDatos(conexion)
                conexion.commit()
            } catch (e: Exception) {
                conexion.rollback()
                throw e
            }
        }
    }

    private fun crearTablas(conexion: Connection) {
        conexion.createStatement().use { st -> for (sql in ESQUEMA) st.execute(sql) }
    }

    private fun sembrarDatos(conexion: Connection) {
        conexion.createStatement().use { st -> for (sql in DATOS_DE_EJEMPLO) st.execute(sql) }
    }

    private fun contarEstantes(conexion: Connection): Int =
        conexion.prepareStatement("SELECT COUNT(*) FROM estante").use { ps ->
            ps.executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }
        }

    /** Tablas en el orden en que se pueden borrar sin violar claves foráneas. */
    private val TABLAS_ORDEN_DROP = listOf(
        "ruta", "sede", "calculo_envio", "paquete", "movimiento_inventario", "estante",
    )

    /** Esquema exacto. Los CHECK hacen que la propia BD rechace datos inválidos. */
    private val ESQUEMA = listOf(
        """
        CREATE TABLE IF NOT EXISTS estante (
          id INTEGER PRIMARY KEY,
          posicion INTEGER NOT NULL,                 -- índice 0..N-1 en el arreglo del Segment Tree
          categoria TEXT NOT NULL,
          producto TEXT NOT NULL,
          stock INTEGER NOT NULL CHECK (stock >= 0)
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS movimiento_inventario (
          id INTEGER PRIMARY KEY,
          estante_id INTEGER NOT NULL REFERENCES estante(id) ON DELETE CASCADE,
          tipo TEXT NOT NULL CHECK (tipo IN ('VENTA','REPOSICION','AJUSTE')),
          cantidad INTEGER NOT NULL,
          stock_resultante INTEGER NOT NULL,
          fecha TEXT NOT NULL DEFAULT (datetime('now','localtime'))
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS paquete (
          id INTEGER PRIMARY KEY,
          orden INTEGER NOT NULL,                    -- posición en la cola de despacho (1..N)
          descripcion TEXT NOT NULL,
          peso INTEGER NOT NULL CHECK (peso > 0)     -- kg
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS calculo_envio (
          id INTEGER PRIMARY KEY,
          dias INTEGER NOT NULL CHECK (dias > 0),
          cantidad_paquetes INTEGER NOT NULL,
          capacidad_minima INTEGER NOT NULL,
          iteraciones INTEGER NOT NULL,
          fecha TEXT NOT NULL DEFAULT (datetime('now','localtime'))
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS sede (
          id INTEGER PRIMARY KEY,
          nombre TEXT NOT NULL UNIQUE,
          x REAL NOT NULL CHECK (x BETWEEN 0 AND 1), -- posición relativa en el lienzo
          y REAL NOT NULL CHECK (y BETWEEN 0 AND 1)
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS ruta (
          id INTEGER PRIMARY KEY,
          origen_id INTEGER NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
          destino_id INTEGER NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
          distancia INTEGER NOT NULL CHECK (distancia > 0),   -- km: Dijkstra exige pesos no negativos
          CHECK (origen_id < destino_id),                     -- no dirigida: se guarda una sola vez
          UNIQUE (origen_id, destino_id)
        )
        """,
    )

    /**
     * Datos de ejemplo exactos. Los ids son explícitos para que los casos del plan de pruebas
     * (docs/plan-pruebas.md) den siempre el mismo resultado después de restaurar.
     */
    private val DATOS_DE_EJEMPLO = listOf(
        """
        INSERT INTO estante (id, posicion, categoria, producto, stock) VALUES
         (1,0,'Lácteos','Leche entera 1 L',25), (2,1,'Lácteos','Yogur bebible 1 L',40),
         (3,2,'Bebidas','Gaseosa 2 L',12), (4,3,'Bebidas','Jugo de durazno 1 L',30),
         (5,4,'Abarrotes','Arroz 1 kg',8), (6,5,'Abarrotes','Fideo 400 g',50),
         (7,6,'Limpieza','Detergente 1 kg',15), (8,7,'Limpieza','Jabón de tocador',22)
        """,
        """
        INSERT INTO paquete (id, orden, descripcion, peso) VALUES
         (1,1,'Bolsas de arroz',10), (2,2,'Sacos de azúcar',20), (3,3,'Cajas de fideo',30),
         (4,4,'Bidones de aceite',40), (5,5,'Sacos de harina',50), (6,6,'Cajas de leche',60),
         (7,7,'Packs de gaseosa',70), (8,8,'Cajas de detergente',80), (9,9,'Cajones de fruta',90),
         (10,10,'Cajones de verdura',100)
        """,
        """
        INSERT INTO sede (id, nombre, x, y) VALUES
         (1,'Almacén Central',0.08,0.50), (2,'Sede Norte',0.35,0.15), (3,'Sede Sur',0.35,0.85),
         (4,'Sede Centro',0.60,0.50), (5,'Sede Este',0.92,0.25), (6,'Sede Feria',0.88,0.82)
        """,
        """
        INSERT INTO ruta (id, origen_id, destino_id, distancia) VALUES
         (1,1,2,4), (2,1,3,2), (3,2,3,1), (4,2,4,5), (5,3,4,8),
         (6,3,6,10), (7,4,5,3), (8,4,6,2), (9,5,6,6)
        """,
    )
}
