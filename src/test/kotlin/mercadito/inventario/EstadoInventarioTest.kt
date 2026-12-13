package mercadito.inventario

import mercadito.datos.BaseDeDatos
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertSame

/** Casos INV-01..07 de docs/plan-pruebas.md sobre la lógica de la pantalla (sin UI). */
class EstadoInventarioTest {

    private lateinit var archivo: File
    private lateinit var estado: EstadoInventario

    @BeforeTest
    fun preparar() {
        archivo = File.createTempFile("estado-inventario-test", ".db").apply { deleteOnExit() }
        BaseDeDatos.rutaArchivo = archivo.path
        BaseDeDatos.inicializar()
        estado = EstadoInventario().apply { cargar() }
    }

    @AfterTest
    fun borrar() {
        archivo.delete()
    }

    private fun consultar(op: Operacion, rango: IntRange): Int {
        estado.operacion = op
        estado.rango = rango
        return estado.consultar()
    }

    @Test
    fun consultasIniciales() {
        assertEquals(100, consultar(Operacion.SUMA, 2..5))
        assertEquals("Stock total en estantes 2–5: 100 unidades", estado.resultado)
        assertEquals(8, consultar(Operacion.MINIMO, 2..5))
        assertEquals("Stock mínimo en estantes 2–5: 8 (Arroz 1 kg). ¡Reponer!", estado.resultado)

        estado.elegirCategoria("Bebidas")
        assertEquals(2..3, estado.rango)
        assertEquals(42, consultar(Operacion.SUMA, estado.rango))
    }

    @Test
    fun venderActualizaLosArbolesSinReconstruirlos() {
        val arbolSuma = estado.arbolSuma
        val arbolMinimo = estado.arbolMinimo

        estado.seleccionadoId = estado.estantes[4].id // Arroz 1 kg
        estado.registrar(TipoMovimiento.VENTA, "3")

        assertSame(arbolSuma, estado.arbolSuma, "No debe reconstruirse: solo actualizar(pos, valor)")
        assertSame(arbolMinimo, estado.arbolMinimo)
        assertEquals(5, estado.estantes[4].stock)
        assertEquals(5, consultar(Operacion.MINIMO, 2..5))
        assertEquals(199, consultar(Operacion.SUMA, 0..7))

        // INV-05: reponer 20 de Gaseosa (pos. 2)
        estado.seleccionadoId = estado.estantes[2].id
        estado.registrar(TipoMovimiento.REPOSICION, "20")
        assertEquals(219, consultar(Operacion.SUMA, 0..7))
        assertEquals(25, consultar(Operacion.MINIMO, 0..3))
    }

    @Test
    fun venderDeMasNoCambiaNada() {
        estado.seleccionadoId = estado.estantes[0].id // Leche, stock 25
        assertFailsWith<IllegalArgumentException> { estado.registrar(TipoMovimiento.VENTA, "100") }
        assertFailsWith<IllegalArgumentException> { estado.registrar(TipoMovimiento.VENTA, "abc") }
        assertEquals(25, estado.estantes[0].stock)
        assertEquals(202, consultar(Operacion.SUMA, 0..7))
    }

    @Test
    fun venderConArbolDeMinimoAnimaElCaminoYActualizaElOtroArbol() {
        estado.arbolAnimado = Operacion.MINIMO
        estado.seleccionadoId = estado.estantes[4].id // Arroz 1 kg
        val pasos = estado.registrar(TipoMovimiento.VENTA, "3")

        // Baja por [0,7], [4,7], [4,5] y [4,4] (nodos 1, 3, 6, 12) y recalcula hacia arriba.
        val entradas = pasos.filter { CODIGO_SEGMENT_TREE[it.lineaCodigo - 1].trim().startsWith("fun actualizar") }
        assertEquals(listOf(1, 3, 6, 12), entradas.map { it.nodoActual })
        assertEquals(5, consultar(Operacion.MINIMO, 2..5))
        assertEquals(199, consultar(Operacion.SUMA, 0..7)) // el árbol de Suma se actualizó sin animación
    }

    @Test
    fun consultarConTrazaAnimaElArbolDeLaOperacion() {
        estado.arbolAnimado = Operacion.MINIMO
        estado.operacion = Operacion.SUMA
        estado.rango = 2..5
        val pasos = estado.consultarConTraza()

        assertEquals(Operacion.SUMA, estado.arbolAnimado)
        assertEquals(100, pasos.last().resultadoParcial)
        assertEquals(7, pasos.last().nodosVisitados)
        assertEquals("Stock total en estantes 2–5: 100 unidades", estado.resultado)
    }

    @Test
    fun trazaConstruccionNoCambiaLosResultados() {
        estado.arbolAnimado = Operacion.MINIMO
        val pasos = estado.trazaConstruccion()
        assertEquals(true, pasos.last().esHito)
        assertEquals(8, consultar(Operacion.MINIMO, 2..5))
    }

    @Test
    fun agregarReconstruyeLosArboles() {
        val antes = estado.arbolSuma
        estado.agregar("Bebidas", "Agua 2 L", 18)

        assertNotSame(antes, estado.arbolSuma)
        assertEquals(9, estado.arbolSuma.n)
        estado.elegirCategoria("Bebidas")
        assertEquals(2..4, estado.rango)
        assertEquals(60, consultar(Operacion.SUMA, estado.rango))
        assertEquals(12, consultar(Operacion.MINIMO, estado.rango))
    }
}
