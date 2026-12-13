package mercadito.envios

import mercadito.datos.BaseDeDatos

/**
 * Repositorio de acceso a datos para el módulo de Envíos.
 * Gestiona el almacenamiento de paquetes y el historial de cálculos de capacidad mínima en SQLite.
 */
object EnviosRepositorio {

    /**
     * Devuelve la lista completa de paquetes ordenados secuencialmente por su posición [Paquete.orden].
     */
    fun listarPaquetes(): List<Paquete> {
        return BaseDeDatos.conexion().use { conexion ->
            conexion.prepareStatement(
                "SELECT id, orden, descripcion, peso FROM paquete ORDER BY orden ASC"
            ).use { ps ->
                ps.executeQuery().use { rs ->
                    val paquetes = mutableListOf<Paquete>()
                    while (rs.next()) {
                        paquetes.add(
                            Paquete(
                                id = rs.getInt("id"),
                                orden = rs.getInt("orden"),
                                descripcion = rs.getString("descripcion"),
                                peso = rs.getInt("peso")
                            )
                        )
                    }
                    paquetes
                }
            }
        }
    }

    /**
     * Agrega un nuevo paquete al final de la cola de envíos con orden = máximo + 1.
     *
     * @param descripcion Descripción o nombre del paquete (no puede estar vacía).
     * @param peso Peso del paquete en kg (debe ser > 0).
     */
    fun agregarPaquete(descripcion: String, peso: Int) {
        require(descripcion.isNotBlank()) { "La descripción no puede estar vacía" }
        require(peso > 0) { "El peso debe ser mayor a 0" }

        BaseDeDatos.conexion().use { conexion ->
            conexion.autoCommit = false
            try {
                val nuevoOrden = conexion.prepareStatement(
                    "SELECT COALESCE(MAX(orden), 0) + 1 FROM paquete"
                ).use { ps ->
                    ps.executeQuery().use { rs ->
                        if (rs.next()) rs.getInt(1) else 1
                    }
                }

                conexion.prepareStatement(
                    "INSERT INTO paquete (orden, descripcion, peso) VALUES (?, ?, ?)"
                ).use { ps ->
                    ps.setInt(1, nuevoOrden)
                    ps.setString(2, descripcion.trim())
                    ps.setInt(3, peso)
                    ps.executeUpdate()
                }

                conexion.commit()
            } catch (e: Exception) {
                conexion.rollback()
                throw e
            }
        }
    }

    /**
     * Edita la descripción y peso de un paquete existente.
     *
     * @param id Identificador del paquete.
     * @param descripcion Nueva descripción del paquete (no puede estar vacía).
     * @param peso Nuevo peso del paquete en kg (debe ser > 0).
     */
    fun editarPaquete(id: Int, descripcion: String, peso: Int) {
        require(descripcion.isNotBlank()) { "La descripción no puede estar vacía" }
        require(peso > 0) { "El peso debe ser mayor a 0" }

        BaseDeDatos.conexion().use { conexion ->
            conexion.prepareStatement(
                "UPDATE paquete SET descripcion = ?, peso = ? WHERE id = ?"
            ).use { ps ->
                ps.setString(1, descripcion.trim())
                ps.setInt(2, peso)
                ps.setInt(3, id)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Elimina el paquete especificado y reacomoda las posiciones de orden (1..N) sin dejar huecos.
     * Se ejecuta dentro de una transacción para garantizar consistencia atómica.
     *
     * @param id Identificador del paquete a eliminar.
     */
    fun eliminarPaquete(id: Int) {
        BaseDeDatos.conexion().use { conexion ->
            conexion.autoCommit = false
            try {
                conexion.prepareStatement("DELETE FROM paquete WHERE id = ?").use { ps ->
                    ps.setInt(1, id)
                    ps.executeUpdate()
                }

                val idsRestantes = mutableListOf<Int>()
                conexion.prepareStatement("SELECT id FROM paquete ORDER BY orden ASC").use { ps ->
                    ps.executeQuery().use { rs ->
                        while (rs.next()) {
                            idsRestantes.add(rs.getInt("id"))
                        }
                    }
                }

                conexion.prepareStatement("UPDATE paquete SET orden = ? WHERE id = ?").use { ps ->
                    idsRestantes.forEachIndexed { index, paqueteId ->
                        ps.setInt(1, index + 1)
                        ps.setInt(2, paqueteId)
                        ps.executeUpdate()
                    }
                }

                conexion.commit()
            } catch (e: Exception) {
                conexion.rollback()
                throw e
            }
        }
    }

    /**
     * Intercambia la posición de orden de un paquete con su vecino en la cola.
     * Si el paquete está en un extremo de la lista (inicio o fin), no realiza cambios.
     *
     * @param id Identificador del paquete a mover.
     * @param haciaArriba true si se desea desplazar hacia el inicio de la cola (menor orden),
     *                    false si es hacia el final (mayor orden).
     */
    fun moverPaquete(id: Int, haciaArriba: Boolean) {
        BaseDeDatos.conexion().use { conexion ->
            conexion.autoCommit = false
            try {
                val ordenActual = conexion.prepareStatement(
                    "SELECT orden FROM paquete WHERE id = ?"
                ).use { ps ->
                    ps.setInt(1, id)
                    ps.executeQuery().use { rs ->
                        if (rs.next()) rs.getInt("orden") else null
                    }
                } ?: run {
                    conexion.rollback()
                    return
                }

                val sqlVecino = if (haciaArriba) {
                    "SELECT id, orden FROM paquete WHERE orden < ? ORDER BY orden DESC LIMIT 1"
                } else {
                    "SELECT id, orden FROM paquete WHERE orden > ? ORDER BY orden ASC LIMIT 1"
                }

                val vecinoPair = conexion.prepareStatement(sqlVecino).use { ps ->
                    ps.setInt(1, ordenActual)
                    ps.executeQuery().use { rs ->
                        if (rs.next()) {
                            Pair(rs.getInt("id"), rs.getInt("orden"))
                        } else {
                            null
                        }
                    }
                } ?: run {
                    conexion.rollback()
                    return
                }
                val vecinoId = vecinoPair.first
                val vecinoOrden = vecinoPair.second

                conexion.prepareStatement("UPDATE paquete SET orden = ? WHERE id = ?").use { ps ->
                    ps.setInt(1, vecinoOrden)
                    ps.setInt(2, id)
                    ps.executeUpdate()

                    ps.setInt(1, ordenActual)
                    ps.setInt(2, vecinoId)
                    ps.executeUpdate()
                }

                conexion.commit()
            } catch (e: Exception) {
                conexion.rollback()
                throw e
            }
        }
    }

    /**
     * Registra un resultado de cálculo de capacidad mínima en la base de datos.
     *
     * @param dias Número de días especificado.
     * @param cantidadPaquetes Cantidad de paquetes considerados.
     * @param capacidadMinima Capacidad mínima calculada.
     * @param iteraciones Cantidad de iteraciones evaluadas.
     */
    fun guardarCalculo(dias: Int, cantidadPaquetes: Int, capacidadMinima: Int, iteraciones: Int) {
        require(dias > 0) { "El número de días debe ser mayor a 0" }
        require(cantidadPaquetes >= 0) { "La cantidad de paquetes no puede ser negativa" }
        require(capacidadMinima >= 0) { "La capacidad mínima no puede ser negativa" }
        require(iteraciones >= 0) { "Las iteraciones no pueden ser negativas" }

        BaseDeDatos.conexion().use { conexion ->
            conexion.prepareStatement(
                "INSERT INTO calculo_envio (dias, cantidad_paquetes, capacidad_minima, iteraciones) VALUES (?, ?, ?, ?)"
            ).use { ps ->
                ps.setInt(1, dias)
                ps.setInt(2, cantidadPaquetes)
                ps.setInt(3, capacidadMinima)
                ps.setInt(4, iteraciones)
                ps.executeUpdate()
            }
        }
    }

    /**
     * Retorna los cálculos guardados más recientes, ordenados descendentemente.
     *
     * @param limite Cantidad máxima de registros a retornar (por defecto 10).
     */
    fun listarCalculos(limite: Int = 10): List<CalculoEnvio> {
        require(limite > 0) { "El límite debe ser mayor a 0" }

        return BaseDeDatos.conexion().use { conexion ->
            conexion.prepareStatement(
                "SELECT id, dias, cantidad_paquetes, capacidad_minima, iteraciones, fecha FROM calculo_envio ORDER BY id DESC LIMIT ?"
            ).use { ps ->
                ps.setInt(1, limite)
                ps.executeQuery().use { rs ->
                    val calculos = mutableListOf<CalculoEnvio>()
                    while (rs.next()) {
                        calculos.add(
                            CalculoEnvio(
                                id = rs.getInt("id"),
                                dias = rs.getInt("dias"),
                                cantidadPaquetes = rs.getInt("cantidad_paquetes"),
                                capacidadMinima = rs.getInt("capacidad_minima"),
                                iteraciones = rs.getInt("iteraciones"),
                                fecha = rs.getString("fecha")
                            )
                        )
                    }
                    calculos
                }
            }
        }
    }
}
