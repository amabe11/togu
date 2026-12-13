package mercadito.envios

import mercadito.datos.BaseDeDatos
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EnviosRepositorioTest {

    private lateinit var archivo: File

    @BeforeTest
    fun prepararBdTemporal() {
        archivo = File.createTempFile("test-envios", ".db").apply { deleteOnExit() }
        BaseDeDatos.rutaArchivo = archivo.path
        BaseDeDatos.inicializar()
    }

    @AfterTest
    fun borrarBdTemporal() {
        archivo.delete()
    }

    @Test
    fun listarPaquetesIniciales() {
        val paquetes = EnviosRepositorio.listarPaquetes()
        assertEquals(10, paquetes.size)

        val pesosEsperados = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        paquetes.forEachIndexed { index, paquete ->
            assertEquals(index + 1, paquete.orden)
            assertEquals(pesosEsperados[index], paquete.peso)
        }
    }

    @Test
    fun agregarPaqueteIncrementeCantidadYAsignaOrdenFinal() {
        EnviosRepositorio.agregarPaquete("Nuevo Paquete", 55)
        val paquetes = EnviosRepositorio.listarPaquetes()

        assertEquals(11, paquetes.size)
        val nuevo = paquetes.last()
        assertEquals(11, nuevo.orden)
        assertEquals("Nuevo Paquete", nuevo.descripcion)
        assertEquals(55, nuevo.peso)
    }

    @Test
    fun eliminarPaqueteReacomodaOrdenesSinHuecos() {
        val paquetesIniciales = EnviosRepositorio.listarPaquetes()
        val paqueteTres = paquetesIniciales.first { it.orden == 3 }

        EnviosRepositorio.eliminarPaquete(paqueteTres.id)
        val paquetesFinales = EnviosRepositorio.listarPaquetes()

        assertEquals(9, paquetesFinales.size)
        paquetesFinales.forEachIndexed { index, paquete ->
            assertEquals(index + 1, paquete.orden)
        }
    }

    @Test
    fun moverPaqueteDiezHaciaArribaLoDejaConOrdenNueve() {
        val paquetesIniciales = EnviosRepositorio.listarPaquetes()
        val paqueteDiez = paquetesIniciales.first { it.orden == 10 }

        EnviosRepositorio.moverPaquete(paqueteDiez.id, haciaArriba = true)
        val paquetesFinales = EnviosRepositorio.listarPaquetes()

        val paqueteMovido = paquetesFinales.first { it.id == paqueteDiez.id }
        assertEquals(9, paqueteMovido.orden)
    }

    @Test
    fun guardarYListarCalculos() {
        EnviosRepositorio.guardarCalculo(
            dias = 3,
            cantidadPaquetes = 10,
            capacidadMinima = 210,
            iteraciones = 8,
        )

        val calculos = EnviosRepositorio.listarCalculos()
        assertEquals(1, calculos.size)

        val calculo = calculos.first()
        assertEquals(3, calculo.dias)
        assertEquals(10, calculo.cantidadPaquetes)
        assertEquals(210, calculo.capacidadMinima)
        assertEquals(8, calculo.iteraciones)
        assertTrue(calculo.fecha.isNotBlank())
    }

    @Test
    fun editarPaqueteActualizaDatos() {
        val primerPaquete = EnviosRepositorio.listarPaquetes().first()
        EnviosRepositorio.editarPaquete(primerPaquete.id, "Modificado", 25)

        val paqueteEditado = EnviosRepositorio.listarPaquetes().first { it.id == primerPaquete.id }
        assertEquals("Modificado", paqueteEditado.descripcion)
        assertEquals(25, paqueteEditado.peso)
    }

    @Test
    fun validacionesRechazanDatosInvalidos() {
        assertFailsWith<IllegalArgumentException> {
            EnviosRepositorio.agregarPaquete("", 10)
        }
        assertFailsWith<IllegalArgumentException> {
            EnviosRepositorio.agregarPaquete("Valido", 0)
        }
        assertFailsWith<IllegalArgumentException> {
            EnviosRepositorio.editarPaquete(1, "   ", 10)
        }
        assertFailsWith<IllegalArgumentException> {
            EnviosRepositorio.guardarCalculo(0, 10, 100, 5)
        }
    }
}
