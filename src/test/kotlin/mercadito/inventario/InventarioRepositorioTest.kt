package mercadito.inventario

import mercadito.datos.BaseDeDatos
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InventarioRepositorioTest {

    private lateinit var archivo: File

    @BeforeTest
    fun prepararBdTemporal() {
        archivo = File.createTempFile("inventario-test", ".db").apply { deleteOnExit() }
        BaseDeDatos.rutaArchivo = archivo.path
        BaseDeDatos.inicializar()
    }

    @AfterTest
    fun borrarBdTemporal() {
        archivo.delete()
    }

    private fun estanteEn(posicion: Int) = InventarioRepositorio.listarEstantes().single { it.posicion == posicion }

    /** Las posiciones deben ser exactamente 0..N-1, en orden y sin huecos. */
    private fun assertPosicionesContiguas() {
        val estantes = InventarioRepositorio.listarEstantes()
        assertEquals(estantes.indices.toList(), estantes.map { it.posicion })
    }

    /** Cada categoría debe ocupar un bloque contiguo de posiciones. */
    private fun assertCategoriasContiguas() {
        val categorias = InventarioRepositorio.listarEstantes().map { it.categoria }
        val bloques = categorias.zipWithNext().count { (a, b) -> a != b } + 1
        assertEquals(categorias.distinct().size, bloques, "Categorías no contiguas: $categorias")
    }

    @Test
    fun listarDevuelveLos8EstantesEnOrden() {
        val estantes = InventarioRepositorio.listarEstantes()
        assertEquals(8, estantes.size)
        assertEquals((0..7).toList(), estantes.map { it.posicion })
        assertEquals("Leche entera 1 L", estantes.first().producto)
        assertEquals("Jabón de tocador", estantes.last().producto)
    }

    @Test
    fun venderTresDelEstanteEnPosicion4() {
        val arroz = estanteEn(4)
        assertEquals("Arroz 1 kg", arroz.producto)

        val actualizado = InventarioRepositorio.registrarMovimiento(arroz.id, TipoMovimiento.VENTA, 3)

        assertEquals(5, actualizado.stock)
        assertEquals(5, estanteEn(4).stock)
        val movimientos = InventarioRepositorio.listarMovimientos()
        assertEquals(1, movimientos.size)
        with(movimientos.single()) {
            assertEquals(TipoMovimiento.VENTA, tipo)
            assertEquals(3, cantidad)
            assertEquals(5, stockResultante)
            assertEquals("Arroz 1 kg", producto)
        }
    }

    @Test
    fun venderMasDeLoQueHayLanzaExcepcionYNoCambiaNada() {
        val leche = estanteEn(0)
        val error = assertFailsWith<IllegalArgumentException> {
            InventarioRepositorio.registrarMovimiento(leche.id, TipoMovimiento.VENTA, 100)
        }
        assertEquals("No hay stock suficiente", error.message)
        assertEquals(25, estanteEn(0).stock)
        assertTrue(InventarioRepositorio.listarMovimientos().isEmpty())
    }

    @Test
    fun reponerYAjustar() {
        val gaseosa = estanteEn(2)
        assertEquals(32, InventarioRepositorio.registrarMovimiento(gaseosa.id, TipoMovimiento.REPOSICION, 20).stock)
        assertEquals(7, InventarioRepositorio.registrarMovimiento(gaseosa.id, TipoMovimiento.AJUSTE, 7).stock)
        val movimientos = InventarioRepositorio.listarMovimientos()
        assertEquals(listOf(TipoMovimiento.AJUSTE, TipoMovimiento.REPOSICION), movimientos.map { it.tipo }) // más reciente primero
        assertFailsWith<IllegalArgumentException> {
            InventarioRepositorio.registrarMovimiento(gaseosa.id, TipoMovimiento.VENTA, 0)
        }
    }

    @Test
    fun agregarEnUnaCategoriaExistenteLoPoneAlFinalDeSuBloque() {
        val nuevo = InventarioRepositorio.agregarEstante("Bebidas", "Agua 2 L", 18)

        assertEquals(4, nuevo.posicion)
        assertEquals("Agua 2 L", estanteEn(4).producto)
        assertEquals("Arroz 1 kg", estanteEn(5).producto) // los siguientes se corrieron una posición
        assertEquals("Jabón de tocador", estanteEn(8).producto)
        assertEquals(9, InventarioRepositorio.listarEstantes().size)
        assertEquals(2..4, InventarioRepositorio.rangoDeCategoria("Bebidas"))
        assertPosicionesContiguas()
        assertCategoriasContiguas()
    }

    @Test
    fun agregarConCategoriaNuevaVaAlFinal() {
        val nuevo = InventarioRepositorio.agregarEstante("Panadería", "Pan de molde", 10)
        assertEquals(8, nuevo.posicion)
        assertEquals(8..8, InventarioRepositorio.rangoDeCategoria("Panadería"))
        assertNull(InventarioRepositorio.rangoDeCategoria("No existe"))
    }

    @Test
    fun eliminarReacomodaLasPosiciones() {
        val gaseosa = estanteEn(2)
        InventarioRepositorio.eliminarEstante(gaseosa.id)

        assertEquals(7, InventarioRepositorio.listarEstantes().size)
        assertEquals("Jugo de durazno 1 L", estanteEn(2).producto)
        assertPosicionesContiguas()
        assertEquals(2..2, InventarioRepositorio.rangoDeCategoria("Bebidas"))
    }

    @Test
    fun editarCambiandoDeCategoriaMantieneLosBloquesContiguos() {
        val leche = estanteEn(0)
        InventarioRepositorio.editarEstante(leche.id, "Limpieza", "Leche entera 1 L")

        assertPosicionesContiguas()
        assertCategoriasContiguas()
        assertEquals(0..0, InventarioRepositorio.rangoDeCategoria("Lácteos"))
        assertEquals(5..7, InventarioRepositorio.rangoDeCategoria("Limpieza"))
        assertEquals("Leche entera 1 L", estanteEn(7).producto)
    }

    @Test
    fun editarSinCambiarCategoriaSoloCambiaElNombre() {
        val arroz = estanteEn(4)
        InventarioRepositorio.editarEstante(arroz.id, "Abarrotes", "Arroz extra 1 kg")
        assertEquals("Arroz extra 1 kg", estanteEn(4).producto)
        assertEquals(8, estanteEn(4).stock)
    }
}
