package ec.edu.epn.policomedor.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repositorio EN MEMORIA: no hay base de datos ni servidor.
 * Los datos duran mientras la app este viva; al cerrarla vuelven los datos de ejemplo.
 */
class PoliRepositorio {

    private val _estado = MutableStateFlow(
        EstadoBar(platos = platosIniciales(), mesas = mesasIniciales())
    )
    val estado: StateFlow<EstadoBar> = _estado.asStateFlow()

    private var siguienteId = 4
    private var siguienteReserva = 2048
    private var siguientePedido = 108

    // ---------------- CRUD de platos ----------------

    /** READ */
    fun obtenerPlato(id: Int): Plato? = _estado.value.platos.find { it.id == id }

    /** CREATE: ignora el id recibido y asigna uno nuevo. */
    fun crearPlato(plato: Plato): Plato {
        val nuevo = plato.copy(id = siguienteId++)
        _estado.update { it.copy(platos = it.platos + nuevo) }
        return nuevo
    }

    /** UPDATE: devuelve false si el plato no existe. */
    fun actualizarPlato(plato: Plato): Boolean {
        if (obtenerPlato(plato.id) == null) return false
        _estado.update { e ->
            e.copy(platos = e.platos.map { if (it.id == plato.id) plato else it })
        }
        return true
    }

    /** DELETE: devuelve false si el plato no existe. */
    fun eliminarPlato(id: Int): Boolean {
        if (obtenerPlato(id) == null) return false
        _estado.update { e -> e.copy(platos = e.platos.filterNot { it.id == id }) }
        return true
    }

    // ---------------- Reservas ----------------

    /** Solo hay una reserva activa: al reservar otra mesa se libera la anterior. */
    fun reservarMesa(numero: Int, personas: Int, horaLimite: String): Boolean {
        val mesa = _estado.value.mesas.find { it.numero == numero }
        if (mesa == null || mesa.ocupada) return false
        val anterior = _estado.value.reserva?.mesa
        val reserva = Reserva("PC-${siguienteReserva++}", numero, personas, horaLimite)
        _estado.update { e ->
            e.copy(
                reserva = reserva,
                mesas = e.mesas.map {
                    when (it.numero) {
                        numero -> it.copy(ocupada = true)
                        anterior -> it.copy(ocupada = false)
                        else -> it
                    }
                }
            )
        }
        return true
    }

    fun cancelarReserva() {
        val numero = _estado.value.reserva?.mesa ?: return
        _estado.update { e ->
            e.copy(
                reserva = null,
                mesas = e.mesas.map { if (it.numero == numero) it.copy(ocupada = false) else it }
            )
        }
    }

    // ---------------- Pedidos ----------------

    /** Descuenta el stock. Devuelve false si no hay porciones suficientes. */
    fun confirmarPedido(platoId: Int, cantidad: Int, horaRetiro: String): Boolean {
        val plato = obtenerPlato(platoId) ?: return false
        if (cantidad < 1 || cantidad > plato.quedan) return false
        val pedido = Pedido(
            siguientePedido++, plato.id, plato.nombre, plato.precio, cantidad, horaRetiro, plato.foto
        )
        _estado.update { e ->
            e.copy(
                pedidos = e.pedidos + pedido,
                platos = e.platos.map {
                    if (it.id == platoId) it.copy(quedan = it.quedan - cantidad) else it
                }
            )
        }
        return true
    }

    /** Devuelve las porciones al plato (sin pasar del total), si el plato aun existe. */
    fun cancelarPedido(numero: Int) {
        val pedido = _estado.value.pedidos.find { it.numero == numero } ?: return
        _estado.update { e ->
            e.copy(
                pedidos = e.pedidos.filterNot { it.numero == numero },
                platos = e.platos.map {
                    if (it.id == pedido.platoId) {
                        it.copy(quedan = minOf(it.total, it.quedan + pedido.cantidad))
                    } else it
                }
            )
        }
    }

    private fun platosIniciales() = listOf(
        Plato(
            1, "Pollo a la plancha",
            "Pollo dorado, arroz del día, ensalada fresca y patacón.",
            3.50, 7, 20, Categoria.ALMUERZO, Foto.POLLO
        ),
        Plato(
            2, "Bowl del huerto", "Quinua, aguacate y vegetales.",
            3.00, 12, 20, Categoria.VEGETARIANO, Foto.BOWL
        ),
        Plato(
            3, "Pasta de la casa", "Tomate asado y albahaca.",
            3.25, 0, 20, Categoria.VEGETARIANO, Foto.PASTA
        )
    )

    /** 40 mesas, 28 libres, igual que en el diseño. */
    private fun mesasIniciales(): List<Mesa> {
        val ocupadas = setOf(1, 4, 7, 9, 15, 18, 22, 25, 29, 32, 36, 40)
        return (1..40).map { Mesa(it, it in ocupadas) }
    }
}
