package mercadito.inventario

import mercadito.animacion.PasoAnimacion

/**
 * Operación del Segment Tree. Es la ÚNICA diferencia entre segment_tree.cpp (suma) y
 * segment_tree_min.cpp (mínimo): el valor neutro y la función que une dos resultados.
 * El neutro es lo que aporta un rango que "no me sirve": no cambia el resultado al combinarlo.
 */
enum class Operacion(val neutro: Int, val etiqueta: String) {
    /** st.assign(N*4, 0) y st[nodo] = st[nodo*2] + st[nodo*2+1]. */
    SUMA(0, "Suma") {
        override fun combinar(a: Int, b: Int): Int = a + b
    },

    /** st.assign(N*4, INT_MAX) y st[nodo] = min(st[nodo*2], st[nodo*2+1]). */
    MINIMO(Int.MAX_VALUE, "Mínimo") {
        override fun combinar(a: Int, b: Int): Int = minOf(a, b)
    };

    abstract fun combinar(a: Int, b: Int): Int
}

/** Cómo se pinta cada nodo en la animación. */
enum class EstadoNodo { NORMAL, VISITANDO, FUERA_DE_RANGO, DENTRO_DEL_RANGO, PARCIAL, HOJA_ASIGNADA, ACTUALIZADO, RECALCULADO }

/** Foto inmutable del árbol en un instante de la ejecución. */
data class PasoSegmentTree(
    val arbol: List<Int>,
    val valores: List<Int>,
    val estados: Map<Int, EstadoNodo>,
    val nodoActual: Int?,
    val rangoConsulta: IntRange?,
    val posicionActualizada: Int?,
    val resultadoParcial: Int?,
    val nodosVisitados: Int,
    override val descripcion: String,
    override val lineaCodigo: Int,
    override val esHito: Boolean = false,
) : PasoAnimacion

/**
 * Código que se muestra en el panel de la animación: las 3 funciones de clase sin el parámetro
 * `pasos`, para que se parezca al .cpp. `combinar` y `neutro` cubren la suma y el mínimo.
 * El número de línea que ve el usuario (desde 1) es el `lineaCodigo` de cada paso.
 */
val CODIGO_SEGMENT_TREE: List<String> = listOf(
    "fun crearSegmentTree(nodo: Int, izq: Int, der: Int) {", //  1
    "    if (izq == der) {", //                                     2
    "        st[nodo] = v[izq]", //                                 3  hoja
    "        return", //                                            4
    "    }", //                                                     5
    "    val medio = (izq + der) / 2", //                           6
    "    crearSegmentTree(nodo*2, izq, medio)", //                  7
    "    crearSegmentTree(nodo*2+1, medio+1, der)", //              8
    "    st[nodo] = combinar(st[nodo*2], st[nodo*2+1])", //         9  unir
    "}", //                                                        10
    "", //                                                         11
    "fun consulta(a: Int, b: Int, nodo: Int, izq: Int, der: Int): Int {", // 12
    "    if (der < a || b < izq) return neutro", //                13 fuera
    "    if (a <= izq && der <= b) return st[nodo]", //            14 dentro
    "    val medio = (izq + der) / 2", //                          15 parcial
    "    val resultadoIzq = consulta(a, b, nodo*2, izq, medio)", //            16
    "    val resultadoDer = consulta(a, b, nodo*2+1, medio+1, der)", //        17
    "    return combinar(resultadoIzq, resultadoDer)", //          18
    "}", //                                                        19
    "", //                                                         20
    "fun actualizar(pos: Int, valor: Int, nodo: Int, izq: Int, der: Int) {", // 21
    "    if (izq == der) {", //                                    22
    "        st[nodo] = valor", //                                 23
    "        v[pos] = valor", //                                   24
    "        return", //                                           25
    "    }", //                                                    26
    "    val medio = (izq + der) / 2", //                          27
    "    if (pos <= medio) actualizar(pos, valor, nodo*2, izq, medio)", //     28
    "    else actualizar(pos, valor, nodo*2+1, medio+1, der)", //  29
    "    st[nodo] = combinar(st[nodo*2], st[nodo*2+1])", //        30
    "}", //                                                        31
)

// Líneas de CODIGO_SEGMENT_TREE (desde 1) que se resaltan en cada paso.
private const val L_CREAR = 1
private const val L_CREAR_HOJA = 3
private const val L_CREAR_UNIR = 9
private const val L_CONSULTA = 12
private const val L_FUERA = 13
private const val L_DENTRO = 14
private const val L_PARCIAL = 15
private const val L_COMBINAR = 18
private const val L_ACTUALIZAR = 21
private const val L_ACTUALIZAR_HOJA = 23
private const val L_BAJAR_IZQ = 28
private const val L_BAJAR_DER = 29
private const val L_RECALCULAR = 30

/**
 * Segment Tree 1-indexado (raíz en el nodo 1; hijos de `nodo` en `nodo*2` y `nodo*2+1`).
 * Traducción fiel de segment_tree.cpp / segment_tree_min.cpp: mismas funciones, mismos casos base.
 *
 * Las funciones reciben `pasos` opcional: si no es null, agregan fotos para la animación.
 * Esas fotos nunca cambian `st` ni el valor devuelto: con o sin pasos el resultado es idéntico.
 */
class SegmentTree(valores: List<Int>, val operacion: Operacion) {
    val n: Int = valores.size
    val v: MutableList<Int> = valores.toMutableList()

    /** Equivale a st.assign(N*4, neutro): 4n alcanza para cualquier n (ver docs/explicacion-segment-tree.md). */
    val st: MutableList<Int> = MutableList(4 * n) { operacion.neutro }

    // Solo para la animación: color acumulado de cada nodo y nodos visitados en la operación actual.
    private val estados = mutableMapOf<Int, EstadoNodo>()
    private var visitados = 0

    init {
        if (n > 0) crearSegmentTree(1, 0, n - 1)
    }

    fun crearSegmentTree(nodo: Int, izq: Int, der: Int, pasos: MutableList<PasoSegmentTree>? = null) {
        if (pasos != null) {
            if (nodo == 1) reiniciarTraza()
            registrar(pasos, nodo, EstadoNodo.VISITANDO, L_CREAR, "Construimos el nodo $nodo, que cubre [$izq,$der]")
        }
        if (izq == der) {
            st[nodo] = v[izq] // Llegamos a una hoja del segment tree
            if (pasos != null) {
                registrar(pasos, nodo, EstadoNodo.HOJA_ASIGNADA, L_CREAR_HOJA, "Hoja: st[$nodo] = v[$izq] = ${v[izq]}")
            }
            return
        }
        val medio = (izq + der) / 2
        // Creamos la izquierda
        crearSegmentTree(nodo * 2, izq, medio, pasos)
        // Creamos la derecha
        crearSegmentTree(nodo * 2 + 1, medio + 1, der, pasos)
        // Unir
        st[nodo] = operacion.combinar(st[nodo * 2], st[nodo * 2 + 1])
        if (pasos != null) {
            registrar(
                pasos, nodo, EstadoNodo.RECALCULADO, L_CREAR_UNIR,
                "Unimos los hijos: st[$nodo] = ${formula(st[nodo * 2], st[nodo * 2 + 1], st[nodo])}",
            )
        }
    }

    fun consulta(
        a: Int,
        b: Int,
        nodo: Int = 1,
        izq: Int = 0,
        der: Int = n - 1,
        pasos: MutableList<PasoSegmentTree>? = null,
    ): Int {
        if (pasos != null) {
            if (nodo == 1) reiniciarTraza()
            visitados++
            registrar(pasos, nodo, EstadoNodo.VISITANDO, L_CONSULTA, "Visitamos el nodo $nodo, que cubre [$izq,$der]", rango = a..b)
        }
        // Caso base: que el rango no me sirva
        if (der < a || b < izq) {
            if (pasos != null) {
                registrar(
                    pasos, nodo, EstadoNodo.FUERA_DE_RANGO, L_FUERA,
                    "[$izq,$der] no se cruza con [$a,$b] → aporta el neutro ${texto(operacion.neutro)}", rango = a..b,
                )
            }
            return operacion.neutro
        }
        // Caso base: que me sirva todo el rango
        if (a <= izq && der <= b) {
            if (pasos != null) {
                registrar(
                    pasos, nodo, EstadoNodo.DENTRO_DEL_RANGO, L_DENTRO,
                    "[$izq,$der] está dentro de [$a,$b] → aporta ${texto(st[nodo])}",
                    rango = a..b, parcial = st[nodo], esHito = true,
                )
            }
            return st[nodo]
        }
        // Paso recursivo: el rango me sirve solo en parte
        val medio = (izq + der) / 2
        if (pasos != null) {
            registrar(
                pasos, nodo, EstadoNodo.PARCIAL, L_PARCIAL,
                "[$izq,$der] se cruza solo en parte con [$a,$b] → se divide en [$izq,$medio] y [${medio + 1},$der]",
                rango = a..b,
            )
        }
        val resultadoIzq = consulta(a, b, nodo * 2, izq, medio, pasos)
        val resultadoDer = consulta(a, b, nodo * 2 + 1, medio + 1, der, pasos)
        val resultado = operacion.combinar(resultadoIzq, resultadoDer)
        if (pasos != null) {
            registrar(
                pasos, nodo, EstadoNodo.PARCIAL, L_COMBINAR,
                "Volvemos a [$izq,$der] y combinamos: ${formula(resultadoIzq, resultadoDer, resultado)}",
                rango = a..b, parcial = resultado,
            )
        }
        return resultado
    }

    /**
     * Completa la función que en el .cpp quedó vacía: baja SOLO por el hijo que contiene `pos`
     * hasta la hoja, la cambia y, al volver de la recursión, recalcula cada ancestro.
     */
    fun actualizar(
        pos: Int,
        valor: Int,
        nodo: Int = 1,
        izq: Int = 0,
        der: Int = n - 1,
        pasos: MutableList<PasoSegmentTree>? = null,
    ) {
        if (pasos != null) {
            if (nodo == 1) reiniciarTraza()
            visitados++
            registrar(
                pasos, nodo, EstadoNodo.VISITANDO, L_ACTUALIZAR,
                "Bajamos al nodo $nodo, que cubre [$izq,$der] y contiene la posición $pos", posicion = pos,
            )
        }
        // Caso base: la hoja de la posición pos
        if (izq == der) {
            val anterior = st[nodo]
            st[nodo] = valor
            v[pos] = valor
            if (pasos != null) {
                registrar(
                    pasos, nodo, EstadoNodo.ACTUALIZADO, L_ACTUALIZAR_HOJA,
                    "Hoja [$pos]: st[$nodo] cambia de $anterior a $valor", posicion = pos, esHito = true,
                )
            }
            return
        }
        val medio = (izq + der) / 2
        // Solo uno de los hijos contiene pos: por eso es O(log n) y no O(n)
        if (pos <= medio) {
            if (pasos != null) {
                registrar(
                    pasos, nodo, EstadoNodo.VISITANDO, L_BAJAR_IZQ,
                    "$pos <= medio $medio → bajamos por la izquierda (nodo ${nodo * 2})", posicion = pos,
                )
            }
            actualizar(pos, valor, nodo * 2, izq, medio, pasos)
        } else {
            if (pasos != null) {
                registrar(
                    pasos, nodo, EstadoNodo.VISITANDO, L_BAJAR_DER,
                    "$pos > medio $medio → bajamos por la derecha (nodo ${nodo * 2 + 1})", posicion = pos,
                )
            }
            actualizar(pos, valor, nodo * 2 + 1, medio + 1, der, pasos)
        }
        // Al volver: el hijo cambió, así que este nodo se recalcula igual que al construir
        st[nodo] = operacion.combinar(st[nodo * 2], st[nodo * 2 + 1])
        if (pasos != null) {
            registrar(
                pasos, nodo, EstadoNodo.RECALCULADO, L_RECALCULAR,
                "Recalculamos st[$nodo] = ${formula(st[nodo * 2], st[nodo * 2 + 1], st[nodo])}", posicion = pos,
            )
        }
    }

    // ---------- Funciones de conveniencia para la pantalla ----------

    /** Reinicia `st` al neutro y lo reconstruye registrando todos los pasos. */
    fun trazaConstruccion(): List<PasoSegmentTree> {
        val pasos = mutableListOf<PasoSegmentTree>()
        if (n == 0) return pasos
        st.fill(operacion.neutro)
        crearSegmentTree(1, 0, n - 1, pasos)
        registrar(
            pasos, null, null, L_CREAR_UNIR,
            "Árbol construido: la raíz st[1] = ${texto(st[1])} es el resultado de todo el arreglo", esHito = true,
        )
        return pasos
    }

    /** Consulta [a, b] registrando los pasos. Devuelve (resultado, pasos). */
    fun trazaConsulta(a: Int, b: Int): Pair<Int, List<PasoSegmentTree>> {
        require(a in 0..b && b < n) { "Rango inválido [$a,$b] para $n elementos" }
        val pasos = mutableListOf<PasoSegmentTree>()
        val resultado = consulta(a, b, pasos = pasos)
        registrar(
            pasos, null, null, L_COMBINAR,
            "Resultado: ${operacion.etiqueta.lowercase()} de [$a,$b] = ${texto(resultado)} (nodos visitados: $visitados)",
            rango = a..b, parcial = resultado, esHito = true,
        )
        return resultado to pasos
    }

    /** Cambia v[pos] a [valor] (de verdad) registrando los pasos. */
    fun trazaActualizacion(pos: Int, valor: Int): List<PasoSegmentTree> {
        require(pos in 0 until n) { "Posición inválida $pos para $n elementos" }
        val pasos = mutableListOf<PasoSegmentTree>()
        actualizar(pos, valor, pasos = pasos)
        registrar(
            pasos, null, null, L_RECALCULAR,
            "Listo: v[$pos] = $valor y la raíz ahora vale ${texto(st[1])}", posicion = pos, esHito = true,
        )
        return pasos
    }

    /** (nodo, izq, der) de todos los nodos que existen, en preorden. Sirve para dibujar el árbol. */
    fun nodos(): List<Triple<Int, Int, Int>> {
        val resultado = mutableListOf<Triple<Int, Int, Int>>()
        if (n > 0) recorrer(1, 0, n - 1, resultado)
        return resultado
    }

    private fun recorrer(nodo: Int, izq: Int, der: Int, resultado: MutableList<Triple<Int, Int, Int>>) {
        resultado.add(Triple(nodo, izq, der))
        if (izq == der) return
        val medio = (izq + der) / 2
        recorrer(nodo * 2, izq, medio, resultado)
        recorrer(nodo * 2 + 1, medio + 1, der, resultado)
    }

    // ---------- Registro de pasos (solo animación) ----------

    private fun reiniciarTraza() {
        estados.clear()
        visitados = 0
    }

    /** Marca el estado del nodo y guarda una foto con copias (`toList`, `toMap`) del estado actual. */
    private fun registrar(
        pasos: MutableList<PasoSegmentTree>,
        nodo: Int?,
        estado: EstadoNodo?,
        linea: Int,
        descripcion: String,
        rango: IntRange? = null,
        posicion: Int? = null,
        parcial: Int? = null,
        esHito: Boolean = false,
    ) {
        if (nodo != null && estado != null) estados[nodo] = estado
        pasos.add(
            PasoSegmentTree(
                arbol = st.toList(),
                valores = v.toList(),
                estados = estados.toMap(),
                nodoActual = nodo,
                rangoConsulta = rango,
                posicionActualizada = posicion,
                resultadoParcial = parcial,
                nodosVisitados = visitados,
                descripcion = descripcion,
                lineaCodigo = linea,
                esHito = esHito,
            )
        )
    }

    /** "25 + 40 = 65" o "mín(25, 40) = 25", según la operación. */
    private fun formula(a: Int, b: Int, resultado: Int): String = when (operacion) {
        Operacion.SUMA -> "${texto(a)} + ${texto(b)} = ${texto(resultado)}"
        Operacion.MINIMO -> "mín(${texto(a)}, ${texto(b)}) = ${texto(resultado)}"
    }

    /** El neutro del mínimo (Int.MAX_VALUE) se muestra como ∞, que es lo que significa. */
    private fun texto(x: Int): String =
        if (operacion == Operacion.MINIMO && x == Int.MAX_VALUE) "∞" else x.toString()
}
