# A3 · Segment Tree (suma y mínimo) con pasos y tests
Responsable: A · Herramienta: Claude Code · Cuándo: dom 13/12, 10:00–13:00
Adjuntar: @docs/referencia-cpp/segment_tree.cpp @docs/referencia-cpp/segment_tree_min.cpp

---

Lee AGENTS.md, docs/referencia-cpp/segment_tree.cpp y docs/referencia-cpp/segment_tree_min.cpp.

Implementa src/main/kotlin/mercadito/inventario/SegmentTree.kt como traducción FIEL de ambos archivos, unificados con una estrategia de operación. Es la ÚNICA diferencia entre los dos .cpp: el neutro y la función de unión.

1. enum class Operacion(val neutro: Int, val etiqueta: String)
   - SUMA(0, "Suma"), con combinar = a + b.
   - MINIMO(Int.MAX_VALUE, "Mínimo"), con combinar = minOf(a, b).
   - Método abstracto: abstract fun combinar(a: Int, b: Int): Int.
2. enum class EstadoNodo { NORMAL, VISITANDO, FUERA_DE_RANGO, DENTRO_DEL_RANGO, PARCIAL, HOJA_ASIGNADA, ACTUALIZADO, RECALCULADO }
3. data class PasoSegmentTree(val arbol: List<Int>, val valores: List<Int>, val estados: Map<Int, EstadoNodo>, val nodoActual: Int?, val rangoConsulta: IntRange?, val posicionActualizada: Int?, val resultadoParcial: Int?, val nodosVisitados: Int, override val descripcion: String, override val lineaCodigo: Int, override val esHito: Boolean = false) : PasoAnimacion
4. class SegmentTree(valores: List<Int>, val operacion: Operacion)
   - val n; val v = valores.toMutableList(); val st = MutableList(4 * n) { operacion.neutro }. Esto equivale a st.assign(N*4, ...).
   - Árbol 1-indexado: los hijos de nodo son nodo*2 y nodo*2+1. Se construye en init si n > 0.
   - fun crearSegmentTree(nodo: Int, izq: Int, der: Int, pasos: MutableList<PasoSegmentTree>? = null)
   - fun consulta(a: Int, b: Int, nodo: Int = 1, izq: Int = 0, der: Int = n - 1, pasos: MutableList<PasoSegmentTree>? = null): Int
     Los mismos 3 casos de clase:
     - fuera de rango → neutro;
     - totalmente dentro → st[nodo];
     - parcial → dividir en medio = (izq + der) / 2 y combinar.
   - fun actualizar(pos: Int, valor: Int, nodo: Int = 1, izq: Int = 0, der: Int = n - 1, pasos: MutableList<PasoSegmentTree>? = null)
     En el .cpp está incompleta. Complétala así:
     - Caso base izq == der: st[nodo] = valor y v[pos] = valor.
     - Si no, bajar SOLO por el hijo que contiene pos: si pos <= medio, por la izquierda; si no, por la derecha.
     - Al volver, recalcular st[nodo] = combinar(st[2·nodo], st[2·nodo+1]).
   - Los pasos se registran SOLO si pasos != null. Con y sin pasos, el resultado tiene que ser idéntico.
   - Funciones de conveniencia:
     - trazaConstruccion(): List<PasoSegmentTree>. Reinicia st al neutro y reconstruye registrando pasos.
     - trazaConsulta(a: Int, b: Int): Pair<Int, List<PasoSegmentTree>>.
     - trazaActualizacion(pos: Int, valor: Int): List<PasoSegmentTree>.
     - fun nodos(): List<Triple<Int, Int, Int>>. Devuelve (nodo, izq, der) de todos los nodos existentes, para dibujar.

5. QUÉ REGISTRAR (descripciones en español claro, con números concretos)
   - Construcción:
     - al entrar a un nodo: VISITANDO;
     - al asignar una hoja: HOJA_ASIGNADA;
     - al unir los hijos: RECALCULADO ("st[4] = 25 + 40 = 65").
   - Consulta (lleva la cuenta de nodosVisitados):
     - al entrar a un nodo;
     - FUERA_DE_RANGO: "[0,1] no se cruza con [2,5] → aporta el neutro 0";
     - DENTRO_DEL_RANGO: "[2,3] está dentro de [2,5] → aporta 42", con esHito = true;
     - PARCIAL: "[0,3] se cruza solo en parte → se divide";
     - al combinar resultados al volver: resultadoParcial.
   - Actualización:
     - la bajada por el camino: VISITANDO;
     - la hoja actualizada: ACTUALIZADO, con esHito = true;
     - la subida recalculando cada ancestro: RECALCULADO.

6. val CODIGO_SEGMENT_TREE: List<String>
   - El código Kotlin de crearSegmentTree, consulta y actualizar, tal como se mostrará en pantalla.
   - Va sin los parámetros de pasos, para que se parezca al .cpp.
   - El lineaCodigo de cada paso es el índice, en esta lista, de la línea que se está ejecutando.

TESTS: src/test/kotlin/mercadito/inventario/SegmentTreeTest.kt
- Con valores [25, 40, 12, 30, 8, 50, 15, 22]:
  - suma[0,7] = 202, suma[2,5] = 100, mín[2,5] = 8 y mín[0,3] = 12;
  - tras actualizar(4, 35): suma[2,5] = 127 y mín[2,5] = 12.
- La traza de la consulta suma [2,5] visita exactamente 7 nodos, en este orden:

  | Nodo | Resultado |
  |---|---|
  | [0,7] | parcial |
  | [0,3] | parcial |
  | [0,1] | fuera |
  | [2,3] | dentro (42) |
  | [4,7] | parcial |
  | [4,5] | dentro (58) |
  | [6,7] | fuera |
- La traza de actualizar(4, …) pasa por los nodos 1, 3, 6 y 12.
- Prueba aleatoria: 300 arreglos (n de 1 a 40), con consultas y actualizaciones mezcladas, comparando contra fuerza bruta, para SUMA y para MINIMO.
- Caso n = 1, y que con o sin pasos se obtenga el mismo resultado.

Ejecuta .\gradlew.bat test hasta que todo pase. Toca solo mercadito/inventario y sus tests.

AL FINAL, genera docs/explicacion-segment-tree.md para estudiar. Debe incluir:
- la idea del segment tree;
- los 3 casos de la consulta;
- cómo se completó actualizar;
- el PORQUÉ de cada complejidad:
  - construir es O(n): hay 2n − 1 nodos y cada uno se calcula una vez;
  - consultar es O(log n): se visitan a lo más 4 nodos por nivel, y hay log n niveles;
  - actualizar es O(log n): un nodo por nivel al bajar y al subir;
  - la memoria es 4n.
- el ejemplo de la consulta [2,5] paso a paso.
