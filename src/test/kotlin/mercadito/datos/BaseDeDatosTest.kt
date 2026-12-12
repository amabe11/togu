package mercadito.datos

import java.io.File
import java.sql.SQLException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseDeDatosTest {

    private lateinit var archivo: File

    @BeforeTest
    fun prepararBdTemporal() {
        // Cada test usa su propio archivo para no tocar ~/.mercadito/mercadito.db.
        archivo = File.createTempFile("mercadito-test", ".db").apply { deleteOnExit() }
        BaseDeDatos.rutaArchivo = archivo.path
        BaseDeDatos.inicializar()
    }

    @AfterTest
    fun borrarBdTemporal() {
        archivo.delete()
    }

    private fun contar(tabla: String): Int =
        BaseDeDatos.conexion().use { c ->
            c.prepareStatement("SELECT COUNT(*) FROM $tabla").use { ps ->
                ps.executeQuery().use { rs -> rs.next(); rs.getInt(1) }
            }
        }

    private fun ejecutar(sql: String, vararg parametros: Any) {
        BaseDeDatos.conexion().use { c ->
            c.prepareStatement(sql).use { ps ->
                parametros.forEachIndexed { i, valor -> ps.setObject(i + 1, valor) }
                ps.executeUpdate()
            }
        }
    }

    private fun verificarConteosDeEjemplo() {
        assertEquals(8, contar("estante"))
        assertEquals(10, contar("paquete"))
        assertEquals(6, contar("sede"))
        assertEquals(9, contar("ruta"))
    }

    @Test
    fun inicializarSiembraLosDatosDeEjemplo() {
        verificarConteosDeEjemplo()
    }

    @Test
    fun inicializarDosVecesNoDuplicaDatos() {
        BaseDeDatos.inicializar()
        verificarConteosDeEjemplo()
    }

    @Test
    fun restaurarDevuelveLosConteosAunqueSeHayanCambiadoFilas() {
        ejecutar("DELETE FROM estante WHERE id IN (1, 2, 3)")
        ejecutar("DELETE FROM sede WHERE id = 6") // por ON DELETE CASCADE también borra 3 rutas
        ejecutar("INSERT INTO paquete (orden, descripcion, peso) VALUES (?, ?, ?)", 11, "Extra", 5)
        ejecutar(
            "INSERT INTO movimiento_inventario (estante_id, tipo, cantidad, stock_resultante) VALUES (?, ?, ?, ?)",
            4, "VENTA", 2, 28,
        )
        assertEquals(5, contar("estante"))
        assertEquals(11, contar("paquete"))
        assertEquals(6, contar("ruta"))

        BaseDeDatos.restaurarDatosDeEjemplo()

        verificarConteosDeEjemplo()
        assertEquals(0, contar("movimiento_inventario"))
    }

    @Test
    fun rechazaRutaConDistanciaCero() {
        assertFailsWith<SQLException> {
            ejecutar("INSERT INTO ruta (origen_id, destino_id, distancia) VALUES (?, ?, ?)", 1, 4, 0)
        }
    }

    @Test
    fun rechazaRutaConOrigenMayorOIgualAlDestino() {
        assertFailsWith<SQLException> {
            ejecutar("INSERT INTO ruta (origen_id, destino_id, distancia) VALUES (?, ?, ?)", 4, 1, 7)
        }
        assertFailsWith<SQLException> {
            ejecutar("INSERT INTO ruta (origen_id, destino_id, distancia) VALUES (?, ?, ?)", 2, 2, 7)
        }
    }
}
