package ec.edu.epn.policomedor

import ec.edu.epn.policomedor.data.Categoria
import ec.edu.epn.policomedor.data.FormularioPlato
import ec.edu.epn.policomedor.data.Plato
import ec.edu.epn.policomedor.data.PoliRepositorio
import ec.edu.epn.policomedor.data.leerPrecio
import ec.edu.epn.policomedor.data.validar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PoliRepositorioTest {

    private val repo = PoliRepositorio()
    private val jugo = Plato(0, "Jugo", "Naranja", 1.0, 5, 10, Categoria.BEBIDA)

    @Test fun datosIniciales() {
        assertEquals(3, repo.estado.value.platos.size)
        assertEquals(28, repo.estado.value.mesasLibres)
    }

    @Test fun crearAsignaIdNuevo() {
        val nuevo = repo.crearPlato(jugo)
        assertEquals(4, nuevo.id)
        assertEquals(nuevo, repo.obtenerPlato(4))
    }

    @Test fun actualizarCambiaSoloEsePlato() {
        assertTrue(repo.actualizarPlato(repo.obtenerPlato(1)!!.copy(precio = 4.0)))
        assertEquals(4.0, repo.obtenerPlato(1)!!.precio, 0.001)
        assertEquals(3.0, repo.obtenerPlato(2)!!.precio, 0.001)
        assertFalse(repo.actualizarPlato(jugo.copy(id = 99)))
    }

    @Test fun eliminarQuitaElPlatoYNoReusaId() {
        val a = repo.crearPlato(jugo)
        assertTrue(repo.eliminarPlato(a.id))
        assertNull(repo.obtenerPlato(a.id))
        assertFalse(repo.eliminarPlato(a.id))
        assertEquals(a.id + 1, repo.crearPlato(jugo).id)
    }

    @Test fun reservarOtraMesaLiberaLaAnterior() {
        assertTrue(repo.reservarMesa(12, 4, "12:45"))
        assertEquals(27, repo.estado.value.mesasLibres)
        assertTrue(repo.reservarMesa(2, 4, "12:50"))
        assertEquals(27, repo.estado.value.mesasLibres)
        assertFalse(repo.reservarMesa(1, 4, "12:50"))
        repo.cancelarReserva()
        assertEquals(28, repo.estado.value.mesasLibres)
    }

    @Test fun pedidoDescuentaYDevuelveStock() {
        assertFalse(repo.confirmarPedido(1, 8, "12:45"))
        assertFalse(repo.confirmarPedido(3, 1, "12:45"))
        assertTrue(repo.confirmarPedido(1, 2, "12:45"))
        assertEquals(5, repo.obtenerPlato(1)!!.quedan)
        val pedido = repo.estado.value.pedidos.single()
        assertEquals(7.0, pedido.total, 0.001)
        repo.cancelarPedido(pedido.numero)
        assertEquals(7, repo.obtenerPlato(1)!!.quedan)
    }

    @Test fun elPedidoSobreviveAlBorrarElPlato() {
        repo.confirmarPedido(1, 1, "12:45")
        repo.eliminarPlato(1)
        assertEquals("Pollo a la plancha", repo.estado.value.pedidos.single().nombrePlato)
        repo.cancelarPedido(108)
        assertTrue(repo.estado.value.pedidos.isEmpty())
    }

    @Test fun validacionDelFormulario() {
        assertFalse(validar(FormularioPlato("a", "b", "3,50", "5", "10")).hayErrores)
        assertTrue(validar(FormularioPlato("", "", "0", "-1", "0")).hayErrores)
        assertTrue(validar(FormularioPlato("a", "b", "1", "11", "10")).quedan != null)
        assertNull(leerPrecio("NaN"))
        assertNull(leerPrecio("abc"))
    }
}
