# B3 · Repositorio de envíos (SQLite)
Responsable: B · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: dom 13/12, 15:00–17:30
Adjuntar: nada extra (AGENTS.md se carga solo)

---

Crea estos archivos en src/main/kotlin/mercadito/envios/ (package mercadito.envios):

1. ModelosEnvios.kt
   - data class Paquete(val id: Int, val orden: Int, val descripcion: String, val peso: Int)
   - data class CalculoEnvio(val id: Int, val dias: Int, val cantidadPaquetes: Int, val capacidadMinima: Int, val iteraciones: Int, val fecha: String)

2. EnviosRepositorio.kt
   - object EnviosRepositorio. Usa mercadito.datos.BaseDeDatos.conexion(), que devuelve un java.sql.Connection: ciérrala con .use { } y usa SIEMPRE PreparedStatement.
   - Tablas que ya existen:
     paquete(id INTEGER PRIMARY KEY, orden INTEGER, descripcion TEXT, peso INTEGER CHECK(peso > 0))
     calculo_envio(id INTEGER PRIMARY KEY, dias INTEGER, cantidad_paquetes INTEGER, capacidad_minima INTEGER, iteraciones INTEGER, fecha TEXT DEFAULT datetime('now','localtime'))
   - Funciones:
     - listarPaquetes(): List<Paquete>, ordenados por orden.
     - agregarPaquete(descripcion: String, peso: Int): lo pone al final de la cola (orden = máximo + 1).
     - editarPaquete(id: Int, descripcion: String, peso: Int).
     - eliminarPaquete(id: Int): reacomoda orden para que quede 1..N sin huecos, en una transacción.
     - moverPaquete(id: Int, haciaArriba: Boolean): intercambia el orden con el vecino, en una transacción. En los extremos no hace nada.
     - guardarCalculo(dias: Int, cantidadPaquetes: Int, capacidadMinima: Int, iteraciones: Int).
     - listarCalculos(limite: Int = 10): List<CalculoEnvio>, los más recientes primero.
   - Valida con require(...) que peso > 0 y que la descripción no esté vacía.

3. Test src/test/kotlin/mercadito/envios/EnviosRepositorioTest.kt
   - Antes de cada test, usa una BD temporal: BaseDeDatos.rutaArchivo = File.createTempFile("test", ".db").path y luego BaseDeDatos.inicializar().
   - Verifica que:
     - hay 10 paquetes en orden, con pesos 10..100;
     - después de agregar quedan 11 y el nuevo tiene orden 11;
     - eliminar el 3 deja los órdenes 1..9;
     - mover el paquete 10 hacia arriba lo deja con orden 9;
     - guardar un cálculo y listarlo funciona.

Si no puedes editar archivos, entrega cada archivo completo con su ruta. Al final, explícame qué es una transacción y por qué la usamos al reordenar.
