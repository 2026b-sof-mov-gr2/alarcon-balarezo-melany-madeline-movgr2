package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.Categoria
import ec.edu.epn.policomedor.data.ErroresPlato
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.data.FormularioPlato
import ec.edu.epn.policomedor.data.Foto
import ec.edu.epn.policomedor.data.Plato
import ec.edu.epn.policomedor.data.leerPrecio
import ec.edu.epn.policomedor.data.validar
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraVolver
import ec.edu.epn.policomedor.ui.components.Encabezado
import java.util.Locale

/** Un solo formulario para Create (platoId = 0) y Update. */
@Composable
fun FormularioPlatoScreen(
    nav: NavHostController,
    estado: EstadoBar,
    vm: PoliViewModel,
    platoId: Int
) {
    val context = LocalContext.current
    val original = estado.platos.find { it.id == platoId }
    val esNuevo = platoId == 0

    var nombre by rememberSaveable { mutableStateOf(original?.nombre ?: "") }
    var descripcion by rememberSaveable { mutableStateOf(original?.descripcion ?: "") }
    var precio by rememberSaveable {
        mutableStateOf(original?.let { String.format(Locale.US, "%.2f", it.precio) } ?: "")
    }
    var quedan by rememberSaveable { mutableStateOf(original?.quedan?.toString() ?: "") }
    var total by rememberSaveable { mutableStateOf(original?.total?.toString() ?: "") }
    var categoria by rememberSaveable {
        mutableStateOf(original?.categoria ?: Categoria.ALMUERZO)
    }
    var foto by rememberSaveable { mutableStateOf(original?.foto ?: Foto.NINGUNA) }
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }

    val formulario = FormularioPlato(nombre, descripcion, precio, quedan, total)
    // Los errores se muestran despues del primer intento de guardar.
    val errores = if (intentoGuardar) validar(formulario) else ErroresPlato()

    fun guardar() {
        intentoGuardar = true
        if (validar(formulario).hayErrores) return
        val plato = Plato(
            id = platoId,
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            precio = leerPrecio(precio) ?: return,
            quedan = quedan.trim().toInt(),
            total = total.trim().toInt(),
            categoria = categoria,
            foto = foto
        )
        val mensaje = if (esNuevo) {
            vm.crearPlato(plato)
            "Plato creado"
        } else if (vm.actualizarPlato(plato)) {
            "Plato actualizado"
        } else {
            "El plato ya no existe"
        }
        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        nav.popBackStack()
    }

    Scaffold(topBar = { BarraVolver { nav.popBackStack() } }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Encabezado(
                if (esNuevo) "Nuevo plato" else "Editar plato",
                "Todos los campos son obligatorios"
            )
            Campo("Nombre", nombre, errores.nombre) { nombre = it }
            Campo("Descripción", descripcion, errores.descripcion) { descripcion = it }
            Campo("Precio (USD)", precio, errores.precio, KeyboardType.Decimal) { precio = it }
            Campo("Porciones disponibles", quedan, errores.quedan, KeyboardType.Number) {
                quedan = it
            }
            Campo("Porciones totales", total, errores.total, KeyboardType.Number) { total = it }

            Text("Categoría", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Categoria.entries.forEach { c ->
                    FilterChip(
                        selected = categoria == c,
                        onClick = { categoria = c },
                        label = { Text(c.etiqueta) }
                    )
                }
            }

            Text("Foto", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Foto.entries.forEach { f ->
                    FilterChip(
                        selected = foto == f,
                        onClick = { foto = f },
                        label = { Text(f.etiqueta) }
                    )
                }
            }

            Button(
                onClick = { guardar() },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(48.dp)
            ) { Text(if (esNuevo) "Crear plato" else "Guardar cambios") }
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}
