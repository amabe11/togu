package mercadito.animacion

/**
 * Contrato común de un paso de animación.
 *
 * Cada algoritmo define su propio tipo de paso (por ejemplo `PasoSegmentTree`) que implementa
 * esta interfaz y guarda una "foto" inmutable del estado en ese instante de la ejecución real.
 * El framework de animación solo necesita estos tres datos para reproducir cualquier módulo.
 */
interface PasoAnimacion {
    /** Texto que explica lo que ocurre en este paso; se muestra debajo del lienzo. */
    val descripcion: String

    /** Línea del pseudocódigo (desde 1) que se resalta mientras se muestra este paso. */
    val lineaCodigo: Int

    /** true si el paso es un momento importante (resultado parcial o final) donde conviene detenerse. */
    val esHito: Boolean get() = false
}
