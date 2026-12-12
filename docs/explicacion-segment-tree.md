# Segment Tree: explicación para la defensa (módulo Inventario, A)

Código: `src/main/kotlin/mercadito/inventario/SegmentTree.kt`. Es la traducción de `docs/referencia-cpp/segment_tree.cpp` (suma) y `segment_tree_min.cpp` (mínimo).

## 1. La idea
Tenemos los stocks de los estantes en un arreglo `v` y queremos preguntar muchas veces "¿cuánto stock hay en total (o cuál es el mínimo) entre los estantes a y b?". También queremos cambiar un stock cuando hay una venta.

- **Sin estructura**: consultar cuesta O(n), porque hay que recorrer el rango.
- **Con prefijos**: consultar cuesta O(1), pero actualizar cuesta O(n).
- **Segment Tree**: consultar y actualizar cuestan O(log n) los dos.

Es un árbol binario donde **cada nodo guarda el resultado de un segmento** `[izq, der]` del arreglo:
- la raíz (nodo 1) cubre `[0, n−1]`;
- cada nodo parte su segmento por la mitad, `medio = (izq + der) / 2`. Su hijo izquierdo `nodo*2` cubre `[izq, medio]` y su hijo derecho `nodo*2+1` cubre `[medio+1, der]`;
- las hojas cubren una sola posición: `st[nodo] = v[izq]`.

Se guarda en un arreglo `st` indexado desde 1, así que no hacen falta punteros.

**Suma y mínimo a la vez.** La única diferencia entre los dos .cpp es el **neutro** (0 o `INT_MAX`) y la **función de unión** (`+` o `min`). Por eso se unificaron con `enum class Operacion`, que tiene `neutro` y `combinar(a, b)`. Las funciones `crearSegmentTree`, `consulta` y `actualizar` son las de clase; solo cambian `+`/`min` por `operacion.combinar` y `0`/`INT_MAX` por `operacion.neutro`.

## 2. Los 3 casos de la consulta `consulta(a, b, nodo, izq, der)`
1. **Fuera de rango**, `der < a || b < izq`: el segmento del nodo no toca `[a, b]`. Devuelve el **neutro** (0 en la suma, ∞ en el mínimo), que no altera el resultado al combinarlo.
2. **Totalmente dentro**, `a <= izq && der <= b`: el nodo ya tiene la respuesta de todo su segmento. Devuelve `st[nodo]` **sin bajar más**, y por eso es rápido.
3. **Parcial**: el segmento se cruza solo en parte. Se divide en `medio`, se consulta cada hijo (`resultadoIzq`, `resultadoDer`) y se devuelve `combinar(resultadoIzq, resultadoDer)`.

## 3. Cómo se completó `actualizar(pos, valor, nodo, izq, der)`
En el .cpp esta función estaba vacía ("COMPLETAR"). Se completó con la misma forma recursiva que `crearSegmentTree`:
1. **Caso base**, `izq == der`: llegamos a la hoja de `pos`. Se hace `st[nodo] = valor` y `v[pos] = valor`.
2. **Bajar solo por un hijo.** Si `pos <= medio`, `pos` está en la mitad izquierda y se llama con `nodo*2`; si no, se llama con `nodo*2+1`. El otro hijo no cambia, así que no se visita.
3. **Al volver de la recursión**, el hijo ya está actualizado y se recalcula `st[nodo] = combinar(st[nodo*2], st[nodo*2+1])`, igual que al construir. Así se corrigen todos los ancestros de la hoja, desde abajo hasta la raíz.

Ejemplo: con n = 8, `actualizar(4, …)` pasa por los nodos 1 [0,7] → 3 [4,7] → 6 [4,5] → 12 [4,4]. Al volver recalcula 6, 3 y 1.

## 4. El porqué de cada complejidad
| Operación | Costo | Por qué |
|---|---|---|
| Construir | **O(n)** | Hay n hojas y n − 1 nodos internos, o sea **2n − 1 nodos**. `crearSegmentTree` calcula cada uno **una sola vez**, con una operación O(1) (asignar la hoja o combinar dos hijos). |
| Consultar | **O(log n)** | En cada nivel se visitan **a lo más 4 nodos**. Solo los nodos *parciales* siguen bajando, y por nivel hay a lo más 2: los que contienen los bordes `a` y `b`, porque todo lo que queda entre ellos cae entero dentro. Esos 2 generan a lo más 4 hijos en el nivel siguiente. Hay ⌈log₂ n⌉ + 1 niveles, así que el total es ≤ 4·(log n + 1) = O(log n). |
| Actualizar | **O(log n)** | Al bajar se visita **un nodo por nivel** (solo el hijo que contiene `pos`) y al subir se recalcula ese mismo nodo. Son unos 2·log n pasos O(1). |
| Memoria | **4n** | La altura es h = ⌈log₂ n⌉ y los índices llegan hasta 2^(h+1) − 1 < 4n. Por eso `st.assign(N*4, …)`, que en Kotlin es `MutableList(4 * n) { neutro }`. |

## 5. Ejemplo: suma de los estantes [2, 5]
Stocks `v = [25, 40, 12, 30, 8, 50, 15, 22]`. Valores del árbol: [0,1]=65, [2,3]=42, [4,5]=58, [6,7]=37, [0,3]=107, [4,7]=95 y [0,7]=202.

| # | Nodo | Segmento | Caso | Aporta |
|---|---|---|---|---|
| 1 | 1 | [0,7] | parcial: se divide en [0,3] y [4,7] | — |
| 2 | 2 | [0,3] | parcial: se divide en [0,1] y [2,3] | — |
| 3 | 4 | [0,1] | fuera: no se cruza con [2,5] | neutro 0 |
| 4 | 5 | [2,3] | dentro de [2,5] | **42** |
|   | 2 | [0,3] | vuelve y combina 0 + 42 | 42 |
| 5 | 3 | [4,7] | parcial: se divide en [4,5] y [6,7] | — |
| 6 | 6 | [4,5] | dentro de [2,5] | **58** |
| 7 | 7 | [6,7] | fuera | neutro 0 |
|   | 3 | [4,7] | vuelve y combina 58 + 0 | 58 |
|   | 1 | [0,7] | vuelve y combina 42 + 58 | **100** |

Se visitan **7 nodos** de 15, y el resultado 12 + 30 + 8 + 50 = **100** sale de solo dos nodos "dentro" (42 y 58). Con el mínimo, la misma consulta da mín(12, 8) = 8, porque `[0,1]` y `[6,7]` aportan ∞.

## 6. La animación sale de la ejecución real
Cada función recibe `pasos: MutableList<PasoSegmentTree>? = null`. Si no es null, guarda una **foto** del estado: copias de `st`, de `v` y del color de cada nodo, más la línea de código y la descripción. Las fotos no cambian `st` ni el valor devuelto. Los tests comprueban que con y sin pasos el resultado es idéntico, y comparan contra fuerza bruta en 300 arreglos aleatorios.
