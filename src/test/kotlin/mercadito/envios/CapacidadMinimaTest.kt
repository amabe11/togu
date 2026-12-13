package mercadito.envios

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CapacidadMinimaTest {

    @Test
    fun pesosEjemploYVariosDias() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val casos = listOf(
            Pair(1, 550),
            Pair(2, 280),
            Pair(3, 210),
            Pair(4, 170),
            Pair(5, 150),
            Pair(10, 100),
            Pair(20, 100),
        )
        for (caso in casos) {
            val dias = caso.first
            val esperado = caso.second
            val cap = CapacidadMinima(pesos, dias)
            assertEquals(esperado, cap.resolver(), "Falló para días = $dias")
        }
    }

    @Test
    fun casosEspecificos() {
        assertEquals(60, CapacidadMinima(listOf(30, 20, 20, 40, 10, 40), 3).resolver())
        assertEquals(30, CapacidadMinima(listOf(10, 20, 30, 10, 10), 4).resolver())
    }

    @Test
    fun elOrdenImporta() {
        val pesosOriginales = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val pesosReordenados = listOf(100, 10, 20, 30, 40, 50, 60, 70, 80, 90)

        assertEquals(150, CapacidadMinima(pesosOriginales, 5).resolver())
        assertEquals(130, CapacidadMinima(pesosReordenados, 5).resolver())
    }

    @Test
    fun asignacionDiasEjemplo() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val cap = CapacidadMinima(pesos, 5)
        val asignacion = cap.asignacionDias(150)
        assertEquals(listOf(1, 1, 1, 1, 1, 2, 2, 3, 4, 5), asignacion)
    }

    @Test
    fun historialIteraciones() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val cap = CapacidadMinima(pesos, 5)
        val pasos = mutableListOf<PasoBusqueda>()
        val respuesta = cap.resolver(pasos)

        assertEquals(150, respuesta)
        val iteraciones = pasos.last().iteraciones
        assertEquals(9, iteraciones.size)

        val esperadas = listOf(
            IteracionBusqueda(izq = 100, der = 550, mid = 325, diasNecesarios = 2, factible = true),
            IteracionBusqueda(izq = 100, der = 325, mid = 212, diasNecesarios = 3, factible = true),
            IteracionBusqueda(izq = 100, der = 212, mid = 156, diasNecesarios = 5, factible = true),
            IteracionBusqueda(izq = 100, der = 156, mid = 128, diasNecesarios = 6, factible = false),
            IteracionBusqueda(izq = 129, der = 156, mid = 142, diasNecesarios = 6, factible = false),
            IteracionBusqueda(izq = 143, der = 156, mid = 149, diasNecesarios = 6, factible = false),
            IteracionBusqueda(izq = 150, der = 156, mid = 153, diasNecesarios = 5, factible = true),
            IteracionBusqueda(izq = 150, der = 153, mid = 151, diasNecesarios = 5, factible = true),
            IteracionBusqueda(izq = 150, der = 151, mid = 150, diasNecesarios = 5, factible = true),
        )

        for (i in esperadas.indices) {
            val actual = iteraciones[i]
            val esperada = esperadas[i]
            assertEquals(esperada.izq, actual.izq, "Iteración ${i + 1} izq")
            assertEquals(esperada.der, actual.der, "Iteración ${i + 1} der")
            assertEquals(esperada.mid, actual.mid, "Iteración ${i + 1} mid")
            assertEquals(esperada.diasNecesarios, actual.diasNecesarios, "Iteración ${i + 1} diasNecesarios")
            assertEquals(esperada.factible, actual.factible, "Iteración ${i + 1} factible")
        }
    }

    @Test
    fun pruebaAleatoriaContraFuerzaBruta() {
        val azar = Random(2026)
        repeat(500) { prueba ->
            val n = azar.nextInt(1, 40)
            val pesos = List(n) { azar.nextInt(1, 200) }
            val dias = azar.nextInt(1, n + 5)
            val capAlgo = CapacidadMinima(pesos, dias)

            val maxPeso = pesos.maxOrNull()!!
            val sumaPesos = pesos.sum()
            var esperado = sumaPesos
            for (c in maxPeso..sumaPesos) {
                if (capAlgo.factibilidad(c)) {
                    esperado = c
                    break
                }
            }

            assertEquals(esperado, capAlgo.resolver(), "Falló en la prueba aleatoria $prueba (N=$n, D=$dias)")
        }
    }

    @Test
    fun monotonia() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val capAlgo = CapacidadMinima(pesos, 5)
        for (c in 100..549) {
            if (capAlgo.factibilidad(c)) {
                assertTrue(
                    capAlgo.factibilidad(c + 1),
                    "Si la capacidad $c es factible, $c + 1 también debe serlo",
                )
            }
        }
    }

    @Test
    fun conYSinPasosDaLoMismo() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val capAlgo = CapacidadMinima(pesos, 5)

        val resSinPasos = capAlgo.resolver(pasos = null)
        val pasos = mutableListOf<PasoBusqueda>()
        val resConPasos = capAlgo.resolver(pasos = pasos)

        assertEquals(resSinPasos, resConPasos)
        assertEquals(150, resConPasos)
        assertEquals(150, pasos.last().respuesta)
        assertTrue(pasos.isNotEmpty())
    }

    @Test
    fun validaciones() {
        assertFailsWith<IllegalArgumentException> { CapacidadMinima(emptyList(), 3) }
        assertFailsWith<IllegalArgumentException> { CapacidadMinima(listOf(10, 20), 0) }
        assertFailsWith<IllegalArgumentException> { CapacidadMinima(listOf(10, -5), 2) }
    }

    @Test
    fun todasLasLineasDeCodigoExisten() {
        val pesos = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
        val capAlgo = CapacidadMinima(pesos, 5)
        val pasos = mutableListOf<PasoBusqueda>()
        capAlgo.resolver(pasos)

        for (paso in pasos) {
            assertTrue(
                paso.lineaCodigo in (1..CODIGO_BUSQUEDA.size),
                "Línea de código ${paso.lineaCodigo} fuera de rango 1..${CODIGO_BUSQUEDA.size}",
            )
        }
    }

    @Test
    fun factibilidadConPaqueteMasPesadoQueLaCapacidad() {
        val cap = CapacidadMinima(listOf(10, 50, 20), 3)
        val pasos = mutableListOf<PasoBusqueda>()

        // Un paquete de 50 kg no entra en un camión de 40 kg aunque sobren días.
        assertEquals(false, cap.factibilidad(40, pasos))
        assertEquals(1, pasos.size)
        assertEquals(L_PAQUETE_NO_CABE, pasos.single().lineaCodigo)
        assertEquals(false, pasos.single().factible)
    }

    @Test
    fun cadaPasoResaltaLaLineaQueCorresponde() {
        val pasos = mutableListOf<PasoBusqueda>()
        CapacidadMinima((1..10).map { it * 10 }, 5).resolver(pasos)

        fun linea(paso: PasoBusqueda) = CODIGO_BUSQUEDA[paso.lineaCodigo - 1]
        assertTrue("while (izq < der)" in linea(pasos.first()))
        assertTrue("return izq" in linea(pasos.last()))
        for (paso in pasos) {
            assertTrue(linea(paso).isNotBlank(), "El paso '${paso.descripcion}' resalta una línea vacía")
            if (paso.esHito && paso.factible == true && paso.respuesta == null) {
                assertTrue("der = mid" in linea(paso))
            }
            if (paso.esHito && paso.factible == false) {
                assertTrue("izq = mid + 1" in linea(paso))
            }
        }
    }
}
