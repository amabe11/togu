package mercadito.sedes

import mercadito.datos.BaseDeDatos
import java.sql.SQLException
import java.sql.Statement

/**
 * Repositorio de persistencia SQLite para sedes y rutas de distribución del módulo de Sedes.
 *
 * Utiliza [BaseDeDatos.conexion] cerrando cada conexión con `.use { }` e interaccionando
 * mediante [java.sql.PreparedStatement] para prevenir inyecciones SQL y asegurar
 * la integridad referencial (`PRAGMA foreign_keys = ON`).
 */
object SedesRepositorio {

    /**
     * Obtiene la lista de todas las sedes registradas, ordenadas por ID ascendente.
     */
    fun listarSedes(): List<Sede> {
        val sql = "SELECT id, nombre, x, y FROM sede ORDER BY id ASC"
        return BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.executeQuery().use { rs ->
                    val lista = mutableListOf<Sede>()
                    while (rs.next()) {
                        lista.add(
                            Sede(
                                id = rs.getInt("id"),
                                nombre = rs.getString("nombre"),
                                x = rs.getDouble("x"),
                                y = rs.getDouble("y")
                            )
                        )
                    }
                    lista
                }
            }
        }
    }

    /**
     * Registra una nueva sede en el sistema.
     *
     * @param nombre Nombre único de la sede.
     * @param x Coordenada relativa X (entre 0.0 y 1.0).
     * @param y Coordenada relativa Y (entre 0.0 y 1.0).
     * @return El ID autogenerado asignado a la nueva sede.
     */
    fun agregarSede(nombre: String, x: Double, y: Double): Int {
        require(nombre.isNotBlank()) { "El nombre de la sede no puede estar vacío" }
        val sql = "INSERT INTO sede (nombre, x, y) VALUES (?, ?, ?)"
        return traducirNombreRepetido(nombre) {
            BaseDeDatos.conexion().use { conn ->
                conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).use { ps ->
                    ps.setString(1, nombre)
                    ps.setDouble(2, x)
                    ps.setDouble(3, y)
                    ps.executeUpdate()
                    ps.generatedKeys.use { rs ->
                        if (rs.next()) rs.getInt(1) else throw IllegalStateException("No se obtuvo ID al agregar la sede")
                    }
                }
            }
        }
    }

    /**
     * Modifica el nombre de una sede existente.
     */
    fun renombrarSede(id: Int, nombre: String) {
        require(nombre.isNotBlank()) { "El nombre de la sede no puede estar vacío" }
        val sql = "UPDATE sede SET nombre = ? WHERE id = ?"
        traducirNombreRepetido(nombre) {
            BaseDeDatos.conexion().use { conn ->
                conn.prepareStatement(sql).use { ps ->
                    ps.setString(1, nombre)
                    ps.setInt(2, id)
                    ps.executeUpdate()
                }
            }
        }
    }

    /**
     * La columna `sede.nombre` es UNIQUE: si se repite, SQLite lanza un error técnico
     * ("[SQLITE_CONSTRAINT_UNIQUE] ..."). Lo cambiamos por un mensaje claro para el Snackbar.
     */
    private fun <T> traducirNombreRepetido(nombre: String, accion: () -> T): T =
        try {
            accion()
        } catch (e: SQLException) {
            if (e.message?.contains("UNIQUE", ignoreCase = true) == true) {
                throw IllegalArgumentException("Ya existe una sede llamada '$nombre'")
            }
            throw e
        }

    /**
     * Modifica la ubicación (x, y) de una sede existente en el lienzo.
     */
    fun moverSede(id: Int, x: Double, y: Double) {
        val sql = "UPDATE sede SET x = ?, y = ? WHERE id = ?"
        BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setDouble(1, x)
                ps.setDouble(2, y)
                ps.setInt(3, id)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Elimina una sede según su [id].
     *
     * Debido a la restricción `ON DELETE CASCADE` de la BD, todas las rutas
     * conectadas a esta sede se borrarán automáticamente.
     */
    fun eliminarSede(id: Int) {
        val sql = "DELETE FROM sede WHERE id = ?"
        BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setInt(1, id)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Obtiene la lista de todas las rutas registradas, ordenadas por ID ascendente.
     */
    fun listarRutas(): List<Ruta> {
        val sql = "SELECT id, origen_id, destino_id, distancia FROM ruta ORDER BY id ASC"
        return BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.executeQuery().use { rs ->
                    val lista = mutableListOf<Ruta>()
                    while (rs.next()) {
                        lista.add(
                            Ruta(
                                id = rs.getInt("id"),
                                origenId = rs.getInt("origen_id"),
                                destinoId = rs.getInt("destino_id"),
                                distancia = rs.getInt("distancia")
                            )
                        )
                    }
                    lista
                }
            }
        }
    }

    /**
     * Agrega o actualiza una ruta bidireccional entre dos sedes.
     *
     * Ordena internamente [sedeA] y [sedeB] para asegurar `origen_id < destino_id`.
     * Si la ruta ya existía, actualiza su distancia mediante `ON CONFLICT DO UPDATE`.
     *
     * @param sedeA ID de la primera sede.
     * @param sedeB ID de la segunda sede.
     * @param distancia Distancia en km (> 0).
     */
    fun agregarRuta(sedeA: Int, sedeB: Int, distancia: Int) {
        require(sedeA != sedeB) { "No se pueden conectar una sede consigo misma" }
        require(distancia > 0) { "La distancia de la ruta debe ser estrictamente positiva" }

        val origen = minOf(sedeA, sedeB)
        val destino = maxOf(sedeA, sedeB)

        val sql = """
            INSERT INTO ruta (origen_id, destino_id, distancia)
            VALUES (?, ?, ?)
            ON CONFLICT(origen_id, destino_id) DO UPDATE SET distancia = excluded.distancia
        """.trimIndent()

        BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setInt(1, origen)
                ps.setInt(2, destino)
                ps.setInt(3, distancia)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Elimina una ruta por su [id].
     */
    fun eliminarRuta(id: Int) {
        val sql = "DELETE FROM ruta WHERE id = ?"
        BaseDeDatos.conexion().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setInt(1, id)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Carga el estado actual de sedes y rutas y arma la estructura [GrafoSedes]
     * traduciendo las relaciones a índices 0..V-1 para su procesamiento con [Dijkstra].
     */
    fun cargarGrafo(): GrafoSedes {
        val sedes = listarSedes()
        val rutas = listarRutas()

        val idAIndice = sedes.mapIndexed { index, s -> s.id to index }.toMap()

        val aristas = rutas.mapNotNull { ruta ->
            val u = idAIndice[ruta.origenId]
            val v = idAIndice[ruta.destinoId]
            if (u != null && v != null) {
                Triple(u, v, ruta.distancia)
            } else {
                null
            }
        }

        val G = construirGrafo(sedes.size, aristas)
        return GrafoSedes(sedes, rutas, G)
    }
}
