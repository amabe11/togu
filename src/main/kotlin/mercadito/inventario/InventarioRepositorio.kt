package mercadito.inventario

import mercadito.datos.BaseDeDatos
import java.sql.Connection
import java.sql.ResultSet
import java.sql.Statement

/**
 * Acceso a las tablas `estante` y `movimiento_inventario`.
 *
 * Invariante que mantiene: las posiciones son 0..N-1 sin huecos y cada categoría ocupa un bloque
 * contiguo. Así "una categoría" es un rango [a, b] que el Segment Tree puede consultar.
 * Toda operación que mueve posiciones va en una transacción para que nunca quede a medias.
 */
object InventarioRepositorio {

    fun listarEstantes(): List<Estante> =
        BaseDeDatos.conexion().use { c ->
            c.prepareStatement(
                "SELECT id, posicion, categoria, producto, stock FROM estante ORDER BY posicion"
            ).use { ps ->
                ps.executeQuery().use { rs ->
                    buildList { while (rs.next()) add(rs.aEstante()) }
                }
            }
        }

    /**
     * Inserta el estante al FINAL del bloque de su categoría y corre una posición los que siguen.
     * Si la categoría no existe, lo pone al final de todo.
     */
    fun agregarEstante(categoria: String, producto: String, stock: Int): Estante {
        val cat = categoria.trim()
        val prod = producto.trim()
        require(cat.isNotEmpty()) { "La categoría no puede estar vacía" }
        require(prod.isNotEmpty()) { "El producto no puede estar vacío" }
        require(stock >= 0) { "El stock no puede ser negativo" }

        return transaccion { c ->
            val posicion = posicionAlFinalDeCategoria(c, cat)
            abrirHueco(c, posicion)
            val id = c.prepareStatement(
                "INSERT INTO estante (posicion, categoria, producto, stock) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS,
            ).use { ps ->
                ps.setInt(1, posicion)
                ps.setString(2, cat)
                ps.setString(3, prod)
                ps.setInt(4, stock)
                ps.executeUpdate()
                ps.generatedKeys.use { rs -> rs.next(); rs.getInt(1) }
            }
            Estante(id, posicion, cat, prod, stock)
        }
    }

    /**
     * Cambia categoría y producto. Si la categoría cambia, el estante se mueve al final del bloque
     * de la nueva categoría para que las categorías sigan siendo rangos contiguos.
     */
    fun editarEstante(id: Int, categoria: String, producto: String) {
        val cat = categoria.trim()
        val prod = producto.trim()
        require(cat.isNotEmpty()) { "La categoría no puede estar vacía" }
        require(prod.isNotEmpty()) { "El producto no puede estar vacío" }

        transaccion { c ->
            val actual = buscarEstante(c, id) ?: throw IllegalArgumentException("El estante $id no existe")
            if (actual.categoria == cat) {
                c.prepareStatement("UPDATE estante SET producto = ? WHERE id = ?").use { ps ->
                    ps.setString(1, prod)
                    ps.setInt(2, id)
                    ps.executeUpdate()
                }
                return@transaccion
            }
            // 1) Lo sacamos de la fila (posición -1) y cerramos su hueco.
            cambiarPosicion(c, id, -1)
            cerrarHueco(c, actual.posicion)
            // 2) Le abrimos lugar al final del bloque de la nueva categoría.
            val nueva = posicionAlFinalDeCategoria(c, cat)
            abrirHueco(c, nueva)
            c.prepareStatement("UPDATE estante SET posicion = ?, categoria = ?, producto = ? WHERE id = ?").use { ps ->
                ps.setInt(1, nueva)
                ps.setString(2, cat)
                ps.setString(3, prod)
                ps.setInt(4, id)
                ps.executeUpdate()
            }
        }
    }

    /** Elimina el estante (sus movimientos caen por ON DELETE CASCADE) y cierra el hueco. */
    fun eliminarEstante(id: Int) {
        transaccion { c ->
            val actual = buscarEstante(c, id) ?: throw IllegalArgumentException("El estante $id no existe")
            c.prepareStatement("DELETE FROM estante WHERE id = ?").use { ps ->
                ps.setInt(1, id)
                ps.executeUpdate()
            }
            cerrarHueco(c, actual.posicion)
        }
    }

    /**
     * Registra una venta, reposición o ajuste y devuelve el estante con su nuevo stock.
     * Va en UNA transacción: o se guardan el nuevo stock y el movimiento, o no se guarda nada.
     */
    fun registrarMovimiento(estanteId: Int, tipo: TipoMovimiento, cantidad: Int): Estante {
        when (tipo) {
            TipoMovimiento.AJUSTE -> require(cantidad >= 0) { "El stock ajustado no puede ser negativo" }
            else -> require(cantidad > 0) { "La cantidad debe ser mayor que 0" }
        }
        return transaccion { c ->
            val estante = buscarEstante(c, estanteId)
                ?: throw IllegalArgumentException("El estante $estanteId no existe")
            val nuevoStock = when (tipo) {
                TipoMovimiento.VENTA -> estante.stock - cantidad
                TipoMovimiento.REPOSICION -> estante.stock + cantidad
                TipoMovimiento.AJUSTE -> cantidad
            }
            // Se lanza dentro de la transacción: el rollback garantiza que no cambie nada.
            if (nuevoStock < 0) throw IllegalArgumentException("No hay stock suficiente")

            c.prepareStatement("UPDATE estante SET stock = ? WHERE id = ?").use { ps ->
                ps.setInt(1, nuevoStock)
                ps.setInt(2, estanteId)
                ps.executeUpdate()
            }
            c.prepareStatement(
                "INSERT INTO movimiento_inventario (estante_id, tipo, cantidad, stock_resultante) VALUES (?, ?, ?, ?)"
            ).use { ps ->
                ps.setInt(1, estanteId)
                ps.setString(2, tipo.name)
                ps.setInt(3, cantidad)
                ps.setInt(4, nuevoStock)
                ps.executeUpdate()
            }
            estante.copy(stock = nuevoStock)
        }
    }

    /** Últimos movimientos, el más reciente primero. */
    fun listarMovimientos(limite: Int = 15): List<Movimiento> =
        BaseDeDatos.conexion().use { c ->
            c.prepareStatement(
                """
                SELECT m.id, m.estante_id, e.producto, m.tipo, m.cantidad, m.stock_resultante, m.fecha
                FROM movimiento_inventario m JOIN estante e ON e.id = m.estante_id
                ORDER BY m.id DESC
                LIMIT ?
                """.trimIndent()
            ).use { ps ->
                ps.setInt(1, limite)
                ps.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(
                                Movimiento(
                                    id = rs.getInt(1),
                                    estanteId = rs.getInt(2),
                                    producto = rs.getString(3),
                                    tipo = TipoMovimiento.valueOf(rs.getString(4)),
                                    cantidad = rs.getInt(5),
                                    stockResultante = rs.getInt(6),
                                    fecha = rs.getString(7),
                                )
                            )
                        }
                    }
                }
            }
        }

    /** Rango [primera, última] posición de la categoría, o null si no existe. */
    fun rangoDeCategoria(categoria: String): IntRange? =
        BaseDeDatos.conexion().use { c ->
            c.prepareStatement("SELECT MIN(posicion), MAX(posicion) FROM estante WHERE categoria = ?").use { ps ->
                ps.setString(1, categoria)
                ps.executeQuery().use { rs ->
                    rs.next()
                    val min = rs.getInt(1)
                    if (rs.wasNull()) null else min..rs.getInt(2)
                }
            }
        }

    // ---------- Auxiliares ----------

    /** Ejecuta [bloque] en una transacción: commit si termina bien, rollback si lanza. */
    private fun <T> transaccion(bloque: (Connection) -> T): T =
        BaseDeDatos.conexion().use { c ->
            c.autoCommit = false
            try {
                val resultado = bloque(c)
                c.commit()
                resultado
            } catch (e: Exception) {
                c.rollback()
                throw e
            }
        }

    private fun buscarEstante(c: Connection, id: Int): Estante? =
        c.prepareStatement("SELECT id, posicion, categoria, producto, stock FROM estante WHERE id = ?").use { ps ->
            ps.setInt(1, id)
            ps.executeQuery().use { rs -> if (rs.next()) rs.aEstante() else null }
        }

    /** Justo después del último de la categoría; si no existe, al final de todo (= cantidad de estantes). */
    private fun posicionAlFinalDeCategoria(c: Connection, categoria: String): Int {
        val ultima = c.prepareStatement(
            "SELECT MAX(posicion) FROM estante WHERE categoria = ? AND posicion >= 0"
        ).use { ps ->
            ps.setString(1, categoria)
            ps.executeQuery().use { rs -> rs.next(); rs.getInt(1).takeUnless { rs.wasNull() } }
        }
        if (ultima != null) return ultima + 1
        return c.prepareStatement("SELECT COUNT(*) FROM estante WHERE posicion >= 0").use { ps ->
            ps.executeQuery().use { rs -> rs.next(); rs.getInt(1) }
        }
    }

    /** Corre una posición a la derecha todos los estantes desde [posicion]. */
    private fun abrirHueco(c: Connection, posicion: Int) {
        c.prepareStatement("UPDATE estante SET posicion = posicion + 1 WHERE posicion >= ?").use { ps ->
            ps.setInt(1, posicion)
            ps.executeUpdate()
        }
    }

    /** Corre una posición a la izquierda los estantes que estaban después de [posicion]. */
    private fun cerrarHueco(c: Connection, posicion: Int) {
        c.prepareStatement("UPDATE estante SET posicion = posicion - 1 WHERE posicion > ?").use { ps ->
            ps.setInt(1, posicion)
            ps.executeUpdate()
        }
    }

    private fun cambiarPosicion(c: Connection, id: Int, posicion: Int) {
        c.prepareStatement("UPDATE estante SET posicion = ? WHERE id = ?").use { ps ->
            ps.setInt(1, posicion)
            ps.setInt(2, id)
            ps.executeUpdate()
        }
    }

    private fun ResultSet.aEstante() = Estante(
        id = getInt("id"),
        posicion = getInt("posicion"),
        categoria = getString("categoria"),
        producto = getString("producto"),
        stock = getInt("stock"),
    )
}
