# C3 · Repositorio de sedes y rutas (SQLite)
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: dom 13/12, 15:00–17:30
Adjuntar: @src/main/kotlin/mercadito/sedes/Dijkstra.kt

---

Crea estos archivos en src/main/kotlin/mercadito/sedes/ (package mercadito.sedes):

1. ModelosSedes.kt
   - data class Sede(val id: Int, val nombre: String, val x: Double, val y: Double). x e y van entre 0 y 1: son la posición relativa en el lienzo.
   - data class Ruta(val id: Int, val origenId: Int, val destinoId: Int, val distancia: Int)
   - data class GrafoSedes(val sedes: List<Sede>, val rutas: List<Ruta>, val G: List<List<Pair<Int, Int>>>)
     - El índice de una sede es su posición en la lista sedes, ordenada por id.
     - fun indiceDe(sedeId: Int): Int
     - fun sedeEn(indice: Int): Sede
     - val nombres: List<String>

2. SedesRepositorio.kt
   - object SedesRepositorio. Usa mercadito.datos.BaseDeDatos.conexion() con .use { } y PreparedStatement.
   - Tablas que ya existen (con ON DELETE CASCADE):
     sede(id INTEGER PRIMARY KEY, nombre TEXT UNIQUE, x REAL, y REAL)
     ruta(id INTEGER PRIMARY KEY, origen_id, destino_id, distancia INTEGER CHECK(distancia > 0), CHECK(origen_id < destino_id), UNIQUE(origen_id, destino_id))
   - Sedes:
     - listarSedes(), ordenadas por id;
     - agregarSede(nombre, x, y);
     - renombrarSede(id, nombre);
     - moverSede(id, x, y);
     - eliminarSede(id): sus rutas se borran por la cascada.
   - Rutas:
     - listarRutas(), ordenadas por id.
     - agregarRuta(sedeA, sedeB, distancia):
       - guarda con origen = min y destino = max;
       - si la ruta ya existe, actualiza la distancia (INSERT ... ON CONFLICT(origen_id, destino_id) DO UPDATE SET distancia = excluded.distancia);
       - rechaza con require que sedeA == sedeB o que distancia <= 0.
     - eliminarRuta(id).
   - cargarGrafo(): GrafoSedes. Lee las sedes y las rutas y arma G con construirGrafo(sedes.size, rutas convertidas a índices), la función de Dijkstra.kt.

3. Test src/test/kotlin/mercadito/sedes/SedesRepositorioTest.kt
   - BD temporal: BaseDeDatos.rutaArchivo = archivo temporal y luego BaseDeDatos.inicializar().
   - Hay 6 sedes y 9 rutas.
   - Con cargarGrafo() + Dijkstra desde el índice de "Almacén Central", la distancia a "Sede Este" es 11.
   - agregarRuta(5, 1, 9) guarda origen 1 y destino 5, y después la distancia a Sede Este es 9.
   - En un test nuevo, eliminar "Sede Centro" (id 4):
     - borra sus 4 rutas;
     - el índice de "Sede Este" pasa a ser 3;
     - la distancia de Almacén Central a Sede Este pasa a ser 18.
   - Una sede aislada nueva queda con distancia Int.MAX_VALUE.

Si no puedes editar archivos, entrega cada archivo completo con su ruta.
