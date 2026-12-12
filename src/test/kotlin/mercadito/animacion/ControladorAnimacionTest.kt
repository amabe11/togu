package mercadito.animacion

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ControladorAnimacionTest {

    private data class PasoPrueba(
        override val descripcion: String,
        override val lineaCodigo: Int = 1,
        override val esHito: Boolean = false,
    ) : PasoAnimacion

    /** 6 pasos; los índices 2 y 4 son hitos. */
    private fun pasos() = listOf(
        PasoPrueba("p0"), PasoPrueba("p1"), PasoPrueba("p2", esHito = true),
        PasoPrueba("p3"), PasoPrueba("p4", esHito = true), PasoPrueba("p5"),
    )

    @Test
    fun cargarReiniciaAlPasoCero() {
        val c = ControladorAnimacion<PasoPrueba>()
        c.cargar(pasos(), reproducir = false)
        c.irA(4)
        c.cargar(pasos())
        assertEquals(0, c.indice)
        assertEquals("p0", c.pasoActual?.descripcion)
        assertTrue(c.reproduciendo)
    }

    @Test
    fun siguienteAnteriorEIrANoSalenDelRango() {
        val c = ControladorAnimacion<PasoPrueba>()
        c.cargar(pasos(), reproducir = false)
        c.anterior()
        assertEquals(0, c.indice)
        c.irA(100)
        assertEquals(5, c.indice)
        c.siguiente()
        assertEquals(5, c.indice)
        c.irA(-3)
        assertEquals(0, c.indice)
    }

    @Test
    fun sinPasosNoHayPasoActual() {
        val c = ControladorAnimacion<PasoPrueba>()
        c.siguiente()
        c.irA(3)
        assertEquals(0, c.indice)
        assertNull(c.pasoActual)
        assertFalse(c.hayPasos)
    }

    @Test
    fun saltosDeHito() {
        val c = ControladorAnimacion<PasoPrueba>()
        c.cargar(pasos(), reproducir = false)
        c.siguienteHito()
        assertEquals(2, c.indice)
        c.siguienteHito()
        assertEquals(4, c.indice)
        c.siguienteHito() // no hay más hitos: va al final
        assertEquals(5, c.indice)
        c.anteriorHito()
        assertEquals(4, c.indice)
        c.anteriorHito()
        assertEquals(2, c.indice)
        c.anteriorHito() // no hay hitos antes: va al inicio
        assertEquals(0, c.indice)
    }

    @Test
    fun alLlegarAlFinalSePausaSolo() {
        val c = ControladorAnimacion<PasoPrueba>()
        c.cargar(pasos(), reproducir = true)
        assertTrue(c.reproduciendo)
        repeat(4) { c.siguiente() }
        assertTrue(c.reproduciendo) // índice 4: todavía no es el último
        c.siguiente()
        assertTrue(c.esUltimo)
        assertFalse(c.reproduciendo)
    }

    @Test
    fun velocidadQuedaEnElRangoPermitido() {
        val c = ControladorAnimacion<PasoPrueba>()
        assertEquals(700L, c.velocidadMs)
        c.velocidadMs = 5
        assertEquals(100L, c.velocidadMs)
        c.velocidadMs = 99_999
        assertEquals(2000L, c.velocidadMs)
    }
}
