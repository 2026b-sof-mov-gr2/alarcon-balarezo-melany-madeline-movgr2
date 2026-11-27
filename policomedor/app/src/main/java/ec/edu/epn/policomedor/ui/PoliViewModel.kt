package ec.edu.epn.policomedor.ui

import androidx.lifecycle.ViewModel
import ec.edu.epn.policomedor.data.Plato
import ec.edu.epn.policomedor.data.PoliRepositorio
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** La pantalla solo dibuja; el ViewModel decide y el repositorio guarda los datos. */
class PoliViewModel : ViewModel() {

    // Vive dentro del ViewModel: los datos sobreviven al girar el telefono.
    private val repositorio = PoliRepositorio()

    val estado = repositorio.estado

    fun crearPlato(plato: Plato) {
        repositorio.crearPlato(plato)
    }

    fun actualizarPlato(plato: Plato) = repositorio.actualizarPlato(plato)

    fun eliminarPlato(id: Int) = repositorio.eliminarPlato(id)

    fun reservarMesa(numero: Int) = repositorio.reservarMesa(numero, 4, horaEnMinutos(10))

    fun cancelarReserva() = repositorio.cancelarReserva()

    fun confirmarPedido(platoId: Int, cantidad: Int) =
        repositorio.confirmarPedido(platoId, cantidad, horaEstimada())

    fun cancelarPedido(numero: Int) = repositorio.cancelarPedido(numero)

    fun horaEstimada(): String = horaEnMinutos(10)

    private fun horaEnMinutos(minutos: Long): String =
        LocalTime.now().plusMinutes(minutos).format(DateTimeFormatter.ofPattern("HH:mm"))
}
