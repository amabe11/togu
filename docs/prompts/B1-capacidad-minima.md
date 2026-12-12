# B1 · Algoritmo: capacidad mínima con búsqueda binaria
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: sáb 12/12, 14:30–18:30
Adjuntar: @docs/referencia-cpp/BusquedaBinaria.cpp @src/main/kotlin/mercadito/animacion/PasoAnimacion.kt

---

Soy B. Crea el archivo src/main/kotlin/mercadito/envios/CapacidadMinima.kt (package mercadito.envios).

Usa la MISMA técnica que BusquedaBinaria.cpp (búsqueda binaria sobre el universo de soluciones con una función factibilidad) para este problema:
"Una tienda despacha N paquetes EN EL ORDEN de la cola, con un camión que hace un viaje por día. Cada día se cargan paquetes en orden mientras no se supere la capacidad. ¿Cuál es la MENOR capacidad que permite despachar todo en D días como máximo?"

CONTENIDO DEL ARCHIVO
1. data class IteracionBusqueda(val izq: Int, val der: Int, val mid: Int, val diasNecesarios: Int, val factible: Boolean)
2. data class PasoBusqueda(val izq: Int, val der: Int, val mid: Int?, val asignacion: List<Int>, val diasUsados: Int?, val factible: Boolean?, val iteraciones: List<IteracionBusqueda>, val respuesta: Int?, override val descripcion: String, override val lineaCodigo: Int, override val esHito: Boolean = false) : PasoAnimacion
   - Importa mercadito.animacion.PasoAnimacion.
   - asignacion = el día asignado a cada paquete en la simulación actual (0 si todavía no se cargó).
3. class CapacidadMinima(val pesos: List<Int>, val dias: Int)
   - pesos y dias equivalen a las variables globales poblacion y total_anforas del .cpp.
   - En init valida con require y mensaje en español: pesos no vacío, todos > 0 y dias >= 1.
   - fun factibilidad(capacidad: Int, pasos: MutableList<PasoBusqueda>? = null, izq: Int = 0, der: Int = 0, iteraciones: List<IteracionBusqueda> = emptyList()): Boolean
     - Recorrido voraz en orden. Empieza con diasUsados = 1 y carga = 0.
     - Por cada peso: si carga + peso > capacidad → diasUsados++, carga = 0, y si diasUsados > dias → return false de inmediato (igual que el `if(anforas > total_anforas) return false` de la clase). Después, carga += peso.
     - Al final: return diasUsados <= dias.
     - Los parámetros izq, der e iteraciones solo se usan para registrar pasos.
   - fun diasNecesarios(capacidad: Int): Int y fun asignacionDias(capacidad: Int): List<Int>. Las dos sin poda, para mostrar en pantalla.
   - fun obtenerRespuesta(A: Int, B: Int, pasos: MutableList<PasoBusqueda>? = null): Int, con EXACTAMENTE la estructura de la clase:
     var izq = A; var der = B
     while (izq < der) { val mid = (izq + der) / 2; if (factibilidad(mid, ...)) der = mid else izq = mid + 1 }
     return izq
   - fun resolver(pasos: MutableList<PasoBusqueda>? = null): Int = obtenerRespuesta(pesos.max(), pesos.sum(), pasos).
     Comentario: A = peso máximo, porque con menos el paquete más pesado nunca entra; B = suma, porque con eso todo cabe en 1 día.
   - Comentario que explique por qué factibilidad es MONÓTONA (si una capacidad sirve, cualquier capacidad mayor también sirve) y por eso se puede usar búsqueda binaria.

4. REGISTRO DE PASOS
   Solo si pasos != null. Con o sin pasos, el resultado es el mismo.
   - Inicio: "Universo de soluciones [100, 550]" (esHito = true).
   - Cada mid calculado: "mid = (100 + 550) / 2 = 325".
   - Dentro de factibilidad(mid), un paso por cada paquete cargado, con la asignación parcial. Por ejemplo: "Paquete 5 (50 kg) no entra: 100 + 50 > 128 → empieza el día 2".
   - Decisión (esHito = true), agregando la IteracionBusqueda al historial:
     - "✔ 325 es factible (2 días ≤ 5) → der = mid"
     - "✘ 128 no es factible (6 días > 5) → izq = mid + 1"
   - Fin: "izq == der == 150 → capacidad mínima = 150 kg" (esHito = true, respuesta = 150).

5. val CODIGO_BUSQUEDA: List<String>
   - El código Kotlin de factibilidad y obtenerRespuesta tal como se mostrará en pantalla (sin los parámetros de pasos).
   - El lineaCodigo de cada paso es el índice de su línea en esa lista.

Crea solo ese archivo. Si no puedes editar archivos, entrégamelo completo con su ruta.

Al final, explícame con palabras simples cada línea de factibilidad y de obtenerRespuesta, y por qué es `der = mid` y no `der = mid − 1`.
