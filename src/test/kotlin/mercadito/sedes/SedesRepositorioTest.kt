package mercadito.sedes

import mercadito.datos.BaseDeDatos
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SedesRepositorioTest {

    private lateinit var archivoTemp: File

    @BeforeTest
    fun setUp() {
        archivoTemp = File.createTempFile("mercadito_sedes_test", ".db")
        BaseDeDatos.rutaArchivo = archivoTemp.absolutePath
        BaseDeDatos.inicializar()
    }

    @AfterTest
    fun tearDown() {
        archivoTemp.delete()
    }

    @Test
    fun `inicializacion correcta con 6 sedes y 9 rutas`() {
        val sedes = SedesRepositorio.listarSedes()
        val rutas = SedesRepositorio.listarRutas()

        assertEquals(6, sedes.size)
        assertEquals(9, rutas.size)

        val grafo = SedesRepositorio.cargarGrafo()
        val idxOrigen = grafo.indiceDe(1) // Almacén Central
        val idxEste = grafo.indiceDe(5)   // Sede Este

        val d = Dijkstra(grafo.G, grafo.nombres)
        d.dijkstra(idxOrigen)

        assertEquals(11, d.dist[idxEste])
    }

    @Test
    fun `agregarRuta guarda con min y max y actualiza distancia optima`() {
        // Conectar Sede Este (5) con Almacén Central (1) con distancia 9
        SedesRepositorio.agregarRuta(5, 1, 9)

        val rutas = SedesRepositorio.listarRutas()
        val rutaGuardada = rutas.first { it.origenId == 1 && it.destinoId == 5 }

        assertEquals(1, rutaGuardada.origenId)
        assertEquals(5, rutaGuardada.destinoId)
        assertEquals(9, rutaGuardada.distancia)

        val grafo = SedesRepositorio.cargarGrafo()
        val idxOrigen = grafo.indiceDe(1)
        val idxEste = grafo.indiceDe(5)

        val d = Dijkstra(grafo.G, grafo.nombres)
        d.dijkstra(idxOrigen)

        assertEquals(9, d.dist[idxEste])
    }

    @Test
    fun `eliminar Sede Centro borra sus 4 rutas y actualiza indices y distancias`() {
        // Eliminar Sede Centro (id 4)
        SedesRepositorio.eliminarSede(4)

        val sedesRestantes = SedesRepositorio.listarSedes()
        val rutasRestantes = SedesRepositorio.listarRutas()

        assertEquals(5, sedesRestantes.size)
        // De 9 rutas originales, 4 estaban conectadas a la sede 4: (2-4, 3-4, 4-5, 4-6) -> quedan 5
        assertEquals(5, rutasRestantes.size)

        val grafo = SedesRepositorio.cargarGrafo()
        val idxEste = grafo.indiceDe(5) // Sede Este pasa al índice 3
        assertEquals(3, idxEste)

        val idxOrigen = grafo.indiceDe(1)
        val d = Dijkstra(grafo.G, grafo.nombres)
        d.dijkstra(idxOrigen)

        // Nueva ruta mínima a Sede Este: 1 -> 3 (dist 2) -> 6 (dist 10) -> 5 (dist 6) = 18
        assertEquals(18, d.dist[idxEste])
    }

    @Test
    fun `sede aislada nueva tiene distancia infinita`() {
        val idAislada = SedesRepositorio.agregarSede("Sede Aislada", 0.5, 0.5)

        val grafo = SedesRepositorio.cargarGrafo()
        val idxAislada = grafo.indiceDe(idAislada)
        val idxOrigen = grafo.indiceDe(1)

        val d = Dijkstra(grafo.G, grafo.nombres)
        d.dijkstra(idxOrigen)

        assertEquals(Int.MAX_VALUE, d.dist[idxAislada])
        assertTrue(d.reconstruirCamino(idxAislada).isEmpty())
    }
}
