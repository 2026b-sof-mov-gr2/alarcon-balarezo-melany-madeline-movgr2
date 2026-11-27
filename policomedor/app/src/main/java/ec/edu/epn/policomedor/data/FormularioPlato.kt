package ec.edu.epn.policomedor.data

/** Texto que escribe el usuario en el formulario Crear / Editar. */
data class FormularioPlato(
    val nombre: String,
    val descripcion: String,
    val precio: String,
    val quedan: String,
    val total: String
)

/** Mensaje de error por campo; null significa que el campo es valido. */
data class ErroresPlato(
    val nombre: String? = null,
    val descripcion: String? = null,
    val precio: String? = null,
    val quedan: String? = null,
    val total: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(nombre, descripcion, precio, quedan, total).any { it != null }
}

/** Acepta "3.50" y "3,50". */
fun leerPrecio(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }

fun validar(f: FormularioPlato): ErroresPlato {
    val quedan = f.quedan.trim().toIntOrNull()
    val total = f.total.trim().toIntOrNull()
    return ErroresPlato(
        nombre = if (f.nombre.isBlank()) "Escribe el nombre" else null,
        descripcion = if (f.descripcion.isBlank()) "Escribe una descripción" else null,
        precio = if (leerPrecio(f.precio) == null) "Precio mayor que 0, por ejemplo 3.50" else null,
        quedan = when {
            quedan == null || quedan < 0 -> "Número entero, 0 o más"
            total != null && quedan > total -> "No puede superar el total"
            else -> null
        },
        total = if (total == null || total < 1) "Número entero, 1 o más" else null
    )
}
