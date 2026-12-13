package mercadito.envios

/**
 * Representa un paquete a despachar en la cola de envíos.
 *
 * @property id Identificador único en la base de datos.
 * @property orden Posición en la secuencia de despacho (1..N).
 * @property descripcion Descripción o contenido del paquete.
 * @property peso Peso del paquete en kg (debe ser > 0).
 */
data class Paquete(
    val id: Int,
    val orden: Int,
    val descripcion: String,
    val peso: Int,
)

/**
 * Historial de cálculos de capacidad mínima guardados.
 *
 * @property id Identificador único en la base de datos.
 * @property dias Número de días máximos para el despacho.
 * @property cantidadPaquetes Cantidad total de paquetes procesados.
 * @property capacidadMinima Capacidad mínima del camión obtenida.
 * @property iteraciones Cantidad de iteraciones de búsqueda binaria realizadas.
 * @property fecha Fecha y hora del registro.
 */
data class CalculoEnvio(
    val id: Int,
    val dias: Int,
    val cantidadPaquetes: Int,
    val capacidadMinima: Int,
    val iteraciones: Int,
    val fecha: String,
)
