package ec.edu.epn.policomedor.data

enum class Categoria(val etiqueta: String) {
    ALMUERZO("Almuerzos"),
    VEGETARIANO("Vegetariano"),
    BEBIDA("Bebidas")
}

enum class Foto(val etiqueta: String) {
    POLLO("Pollo"),
    BOWL("Bowl"),
    PASTA("Pasta"),
    NINGUNA("Sin foto")
}

/** Entidad principal del CRUD. */
data class Plato(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val quedan: Int,
    val total: Int,
    val categoria: Categoria,
    val foto: Foto = Foto.NINGUNA
) {
    val agotado: Boolean get() = quedan == 0
}

data class Mesa(val numero: Int, val ocupada: Boolean)

data class Reserva(
    val codigo: String,
    val mesa: Int,
    val personas: Int,
    val horaLimite: String
)

/** Guarda una copia del nombre y precio: el pedido sigue igual aunque el plato se edite o borre. */
data class Pedido(
    val numero: Int,
    val platoId: Int,
    val nombrePlato: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val horaRetiro: String,
    val foto: Foto
) {
    val total: Double get() = precioUnitario * cantidad
}

data class EstadoBar(
    val platos: List<Plato>,
    val mesas: List<Mesa>,
    val reserva: Reserva? = null,
    val pedidos: List<Pedido> = emptyList()
) {
    val mesasLibres: Int get() = mesas.count { !it.ocupada }
}
