# A4 · Inventario: repositorio SQLite y pantalla
Responsable: A · Herramienta: Claude Code · Cuándo: lun 14/12, 15:00–19:00
Adjuntar: nada extra (CLAUDE.md ya importa AGENTS.md)

---

Lee AGENTS.md. Implementa el módulo Inventario con datos reales en SQLite. Usa BaseDeDatos.conexion() con .use { } y siempre PreparedStatement.

1. inventario/ModelosInventario.kt
   - data class Estante(val id: Int, val posicion: Int, val categoria: String, val producto: String, val stock: Int)
   - enum class TipoMovimiento { VENTA, REPOSICION, AJUSTE }
   - data class Movimiento(val id: Int, val estanteId: Int, val producto: String, val tipo: TipoMovimiento, val cantidad: Int, val stockResultante: Int, val fecha: String)
2. inventario/InventarioRepositorio.kt (object)
   - listarEstantes(): List<Estante>, ordenados por posicion.
   - agregarEstante(categoria, producto, stock): inserta al FINAL del bloque de su categoría y corre las posiciones siguientes. Si la categoría no existe, va al final de todo. Así cada categoría queda como un rango contiguo.
   - editarEstante(id, categoria, producto).
   - eliminarEstante(id): reacomoda las posiciones para que queden 0..N-1 sin huecos.
   - registrarMovimiento(estanteId, tipo, cantidad): Estante, todo en UNA transacción:
     - calcula el nuevo stock: VENTA resta, REPOSICION suma, AJUSTE fija el valor;
     - si el stock quedaría negativo, lanza IllegalArgumentException("No hay stock suficiente");
     - actualiza el estante e inserta el movimiento.
   - listarMovimientos(limite: Int = 15): List<Movimiento>, los más recientes primero.
   - rangoDeCategoria(categoria): IntRange?, de la primera a la última posición de esa categoría.
3. inventario/PantallaInventario.kt (reemplaza el placeholder), en dos columnas:
   - Columna izquierda (~40%, con scroll):
     - Tabla de estantes (Pos., Categoría, Producto, Stock) con fila seleccionable. Stock en rojo si es menor a 10.
     - Botones Agregar, Editar y Eliminar, con diálogos que validan los datos.
     - Panel "Movimiento del estante seleccionado": campo cantidad y botones Vender, Reponer y Ajustar.
     - Lista de los últimos movimientos.
     - Panel "Consulta por rango":
       - RangeSlider de Material 3 para elegir [a, b], con las etiquetas de posición.
       - Chips de categoría que ponen el rango de esa categoría.
       - Selector Suma / Mínimo y botón Consultar.
       - Resultado grande y claro, por ejemplo "Stock total en estantes 2–5: 100 unidades", o "Stock mínimo en estantes 2–5: 8 (Arroz 1 kg). ¡Reponer!" si es menor a 10.
   - Columna derecha (~60%): por ahora, un Box con el texto "Visualización (A5)".
   - Los árboles, que la pantalla ya debe manejar:
     - Mantiene en un estado dos SegmentTree (SUMA y MINIMO) construidos desde la BD.
     - Solo se reconstruyen cuando cambia la cantidad de estantes (al agregar o eliminar).
     - Cada movimiento guarda en la BD y además llama a actualizar(pos, nuevoStock) en los dos árboles. NO se reconstruye todo: evitar eso es justamente la gracia del segment tree.
     - Las consultas usan consulta(a, b).
   - Errores con Snackbar (cantidad inválida, stock insuficiente, etc.).
4. TESTS: src/test/kotlin/mercadito/inventario/InventarioRepositorioTest.kt
   - BD temporal: BaseDeDatos.rutaArchivo = archivo temporal y luego BaseDeDatos.inicializar().
   - Listar devuelve 8 estantes, en orden.
   - Vender 3 del estante en posición 4 deja stock 5 y crea un movimiento.
   - Vender más de lo que hay lanza una excepción y no cambia nada.
   - agregarEstante("Bebidas", "Agua 2 L", 18) lo pone en la posición 4 y corre los siguientes una posición.
   - Eliminar reacomoda las posiciones.

Verifica con .\gradlew.bat build y .\gradlew.bat test (no ejecutes run).

Al final, explícame el flujo completo de un "Vender": botón → repositorio (transacción) → actualizar en los dos árboles → recomposición de la pantalla.
