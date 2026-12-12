package mercadito.animacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/**
 * Controla la reproducción de una lista de pasos ya calculados (como un reproductor de video).
 *
 * El algoritmo se ejecuta UNA vez y genera todos los pasos; el controlador solo decide cuál se
 * muestra. Todo su estado usa `mutableStateOf`, así que cualquier Composable que lo lea se
 * redibuja solo cuando cambia.
 *
 * Créalo en un Composable con [rememberControladorAnimacion], que además lo hace avanzar solo
 * mientras [reproduciendo] es true.
 */
class ControladorAnimacion<T : PasoAnimacion> {

    /** Pasos cargados. Se reemplazan con [cargar]. */
    var pasos: List<T> by mutableStateOf(emptyList())
        private set

    /** Índice (desde 0) del paso que se está mostrando. */
    var indice: Int by mutableStateOf(0)
        private set

    /** true mientras la animación avanza sola. */
    var reproduciendo: Boolean by mutableStateOf(false)
        private set

    private var velocidad: Long by mutableStateOf(VELOCIDAD_POR_DEFECTO)

    /** Milisegundos entre paso y paso al reproducir. Siempre queda entre [VELOCIDAD_MIN] y [VELOCIDAD_MAX]. */
    var velocidadMs: Long
        get() = velocidad
        set(valor) {
            velocidad = valor.coerceIn(VELOCIDAD_MIN, VELOCIDAD_MAX)
        }

    /** Paso que se muestra ahora, o null si no hay pasos. */
    val pasoActual: T? get() = pasos.getOrNull(indice)

    val hayPasos: Boolean get() = pasos.isNotEmpty()

    /** true si se está mostrando el último paso. */
    val esUltimo: Boolean get() = hayPasos && indice == pasos.lastIndex

    /** Carga pasos nuevos, vuelve al paso 0 y, por defecto, empieza a reproducir. */
    fun cargar(nuevosPasos: List<T>, reproducir: Boolean = true) {
        pasos = nuevosPasos
        indice = 0
        // Con 0 o 1 paso no hay nada que reproducir.
        reproduciendo = reproducir && nuevosPasos.size > 1
    }

    /** Empieza a avanzar solo. Si ya estaba en el último paso, vuelve a empezar desde el inicio. */
    fun reproducir() {
        if (pasos.size <= 1) return
        if (esUltimo) indice = 0
        reproduciendo = true
    }

    fun pausar() {
        reproduciendo = false
    }

    /** Reproduce si estaba en pausa y pausa si estaba reproduciendo (botón Reproducir/Pausar). */
    fun alternar() {
        if (reproduciendo) pausar() else reproducir()
    }

    fun siguiente() = moverA(indice + 1)

    fun anterior() = moverA(indice - 1)

    fun irAlInicio() = moverA(0)

    fun irAlFinal() = moverA(pasos.lastIndex)

    /** Va al paso [i]; si está fuera de rango, se queda en el primero o en el último. */
    fun irA(i: Int) = moverA(i)

    /** Salta al siguiente paso con `esHito = true`. Si no hay más hitos, va al final. */
    fun siguienteHito() {
        val destino = (indice + 1..pasos.lastIndex).firstOrNull { pasos[it].esHito }
        moverA(destino ?: pasos.lastIndex)
    }

    /** Salta al hito anterior. Si no hay hitos antes, va al inicio. */
    fun anteriorHito() {
        val destino = (indice - 1 downTo 0).firstOrNull { pasos[it].esHito }
        moverA(destino ?: 0)
    }

    /**
     * Único lugar donde cambia [indice]: así el límite del rango y la pausa al llegar
     * al final se aplican igual para todos los controles.
     */
    private fun moverA(i: Int) {
        if (!hayPasos) {
            indice = 0
            reproduciendo = false
            return
        }
        indice = i.coerceIn(0, pasos.lastIndex)
        if (esUltimo) reproduciendo = false // al llegar al último paso se pausa solo
    }

    companion object {
        const val VELOCIDAD_MIN = 100L
        const val VELOCIDAD_MAX = 2000L
        const val VELOCIDAD_POR_DEFECTO = 700L
    }
}

/**
 * Crea (y recuerda entre recomposiciones) un controlador para pasos de tipo [T].
 *
 * El `LaunchedEffect` se reinicia cada vez que cambia una de sus claves. Mientras
 * `reproduciendo` sea true, espera `velocidadMs` y avanza un paso; como eso cambia `indice`,
 * el efecto se reinicia y vuelve a esperar. Así se forma el "bucle" de reproducción sin un while.
 * Al pausar, el efecto se reinicia con `reproduciendo = false` y no hace nada.
 */
@Composable
fun <T : PasoAnimacion> rememberControladorAnimacion(): ControladorAnimacion<T> {
    val controlador = remember { ControladorAnimacion<T>() }
    LaunchedEffect(controlador.reproduciendo, controlador.indice, controlador.pasos) {
        if (controlador.reproduciendo) {
            delay(controlador.velocidadMs)
            controlador.siguiente()
        }
    }
    return controlador
}
