package mercadito.inventario

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SegmentTreeTest {

    private val ejemplo = listOf(25, 40, 12, 30, 8, 50, 15, 22)

    /** Texto de la línea de código que resalta un paso. */
    private fun linea(paso: PasoSegmentTree) = CODIGO_SEGMENT_TREE[paso.lineaCodigo - 1].trim()

    @Test
    fun consultasDelEjemplo() {
        val suma = SegmentTree(ejemplo, Operacion.SUMA)
        val minimo = SegmentTree(ejemplo, Operacion.MINIMO)
        assertEquals(202, suma.consulta(0, 7))
        assertEquals(100, suma.consulta(2, 5))
        assertEquals(8, minimo.consulta(2, 5))
        assertEquals(12, minimo.consulta(0, 3))
    }

    @Test
    fun actualizarCambiaLasConsultas() {
        val suma = SegmentTree(ejemplo, Operacion.SUMA)
        val minimo = SegmentTree(ejemplo, Operacion.MINIMO)
        suma.actualizar(4, 35)
        minimo.actualizar(4, 35)
        assertEquals(127, suma.consulta(2, 5))
        assertEquals(12, minimo.consulta(2, 5))
        assertEquals(35, suma.v[4])
    }

    @Test
    fun trazaDeConsultaSuma2a5() {
        val arbol = SegmentTree(ejemplo, Operacion.SUMA)
        val (resultado, pasos) = arbol.trazaConsulta(2, 5)
        assertEquals(100, resultado)

        // Cada visita empieza en la línea "fun consulta"; el paso siguiente clasifica el nodo.
        val entradas = pasos.indices.filter { linea(pasos[it]).startsWith("fun consulta") }
        val visitas = entradas.map { i ->
            val nodo = pasos[i].nodoActual!!
            Triple(nodo, pasos[i + 1].estados[nodo], pasos[i + 1].resultadoParcial)
        }
        assertEquals(
            listOf(
                Triple(1, EstadoNodo.PARCIAL, null),           // [0,7]
                Triple(2, EstadoNodo.PARCIAL, null),           // [0,3]
                Triple(4, EstadoNodo.FUERA_DE_RANGO, null),    // [0,1]
                Triple(5, EstadoNodo.DENTRO_DEL_RANGO, 42),    // [2,3]
                Triple(3, EstadoNodo.PARCIAL, null),           // [4,7]
                Triple(6, EstadoNodo.DENTRO_DEL_RANGO, 58),    // [4,5]
                Triple(7, EstadoNodo.FUERA_DE_RANGO, null),    // [6,7]
            ),
            visitas,
        )
        assertEquals(7, pasos.last().nodosVisitados)
        assertEquals(100, pasos.last().resultadoParcial)
        assertTrue(pasos.last().esHito)

        // Los pasos DENTRO son hitos y resaltan la línea del caso "me sirve todo".
        val dentro = pasos.filter { it.nodoActual != null && it.estados[it.nodoActual] == EstadoNodo.DENTRO_DEL_RANGO && it.esHito }
        assertEquals(listOf(5, 6), dentro.map { it.nodoActual })
        assertTrue(dentro.all { linea(it).contains("a <= izq && der <= b") })
        val fuera = pasos.filter { it.nodoActual != null && it.estados[it.nodoActual] == EstadoNodo.FUERA_DE_RANGO }
        assertTrue(fuera.all { linea(it).contains("der < a || b < izq") })
    }

    @Test
    fun trazaDeActualizacionPasaPorElCamino() {
        val arbol = SegmentTree(ejemplo, Operacion.SUMA)
        val pasos = arbol.trazaActualizacion(4, 35)
        val camino = pasos.filter { linea(it).startsWith("fun actualizar") }.map { it.nodoActual }
        assertEquals(listOf(1, 3, 6, 12), camino)

        val hoja = pasos.single { it.nodoActual == 12 && it.estados[12] == EstadoNodo.ACTUALIZADO }
        assertTrue(hoja.esHito)
        // Al subir se recalculan los ancestros, del más profundo a la raíz.
        val recalculados = pasos.filter { it.nodoActual != null && it.estados[it.nodoActual] == EstadoNodo.RECALCULADO }
        assertEquals(listOf(6, 3, 1), recalculados.map { it.nodoActual })
        assertEquals(229, arbol.consulta(0, 7))
    }

    @Test
    fun conYSinPasosDaLoMismo() {
        for (op in Operacion.entries) {
            val sinPasos = SegmentTree(ejemplo, op)
            val conPasos = SegmentTree(ejemplo, op)
            assertEquals(sinPasos.st, conPasos.st)

            conPasos.trazaConstruccion()
            assertEquals(sinPasos.st, conPasos.st, "trazaConstruccion debe dejar el mismo árbol")

            for (a in 0..7) for (b in a..7) {
                assertEquals(sinPasos.consulta(a, b), conPasos.consulta(a, b, pasos = mutableListOf()))
            }
            sinPasos.actualizar(3, 1)
            conPasos.actualizar(3, 1, pasos = mutableListOf())
            assertEquals(sinPasos.st, conPasos.st)
            assertEquals(sinPasos.v, conPasos.v)
        }
    }

    @Test
    fun casoUnSoloElemento() {
        for (op in Operacion.entries) {
            val arbol = SegmentTree(listOf(7), op)
            assertEquals(7, arbol.consulta(0, 0))
            assertEquals(7, arbol.trazaConsulta(0, 0).first)
            arbol.trazaActualizacion(0, 3)
            assertEquals(3, arbol.consulta(0, 0))
            assertEquals(listOf(Triple(1, 0, 0)), arbol.nodos())
        }
    }

    @Test
    fun nodosDelEjemplo() {
        val nodos = SegmentTree(ejemplo, Operacion.SUMA).nodos()
        assertEquals(15, nodos.size) // 2n - 1
        assertEquals(Triple(1, 0, 7), nodos.first())
        assertTrue(Triple(12, 4, 4) in nodos)
    }

    @Test
    fun todasLasLineasDeCodigoExisten() {
        val arbol = SegmentTree(ejemplo, Operacion.MINIMO)
        val pasos = arbol.trazaConstruccion() + arbol.trazaConsulta(1, 6).second + arbol.trazaActualizacion(6, 2)
        for (paso in pasos) {
            assertTrue(paso.lineaCodigo in 1..CODIGO_SEGMENT_TREE.size)
            assertTrue(linea(paso).isNotBlank(), "El paso '${paso.descripcion}' apunta a una línea vacía")
        }
        assertNull(pasos.last().nodoActual)
    }

    @Test
    fun pruebaAleatoriaContraFuerzaBruta() {
        val azar = Random(2026)
        repeat(300) { prueba ->
            val n = azar.nextInt(1, 41)
            val bruto = MutableList(n) { azar.nextInt(0, 1000) }
            val suma = SegmentTree(bruto, Operacion.SUMA)
            val minimo = SegmentTree(bruto, Operacion.MINIMO)

            repeat(40) { k ->
                // Alterna llamadas con y sin pasos: el resultado no debe cambiar.
                val conPasos = k % 2 == 0
                if (azar.nextBoolean()) {
                    val a = azar.nextInt(0, n)
                    val b = azar.nextInt(a, n)
                    val rango = bruto.subList(a, b + 1)
                    val pasos = if (conPasos) mutableListOf<PasoSegmentTree>() else null
                    assertEquals(rango.sum(), suma.consulta(a, b, pasos = pasos), "prueba $prueba suma [$a,$b]")
                    assertEquals(rango.min(), minimo.consulta(a, b, pasos = pasos), "prueba $prueba mín [$a,$b]")
                } else {
                    val pos = azar.nextInt(0, n)
                    val valor = azar.nextInt(0, 1000)
                    bruto[pos] = valor
                    suma.actualizar(pos, valor, pasos = if (conPasos) mutableListOf() else null)
                    minimo.actualizar(pos, valor, pasos = if (conPasos) mutableListOf() else null)
                }
            }
            assertEquals(bruto, suma.v)
            assertEquals(bruto, minimo.v)
        }
    }
}
