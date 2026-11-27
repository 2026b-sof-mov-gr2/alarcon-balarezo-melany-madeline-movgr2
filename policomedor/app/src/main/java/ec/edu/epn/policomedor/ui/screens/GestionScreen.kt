package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraVolver
import ec.edu.epn.policomedor.ui.components.Encabezado
import ec.edu.epn.policomedor.ui.components.PlatoCard
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.theme.Naranja
import ec.edu.epn.policomedor.ui.theme.Texto

/** CRUD: LazyColumn (Read), FAB (Create), toque (Update), pulsacion larga (Delete). */
@Composable
fun GestionScreen(nav: NavHostController, estado: EstadoBar, vm: PoliViewModel) {
    val context = LocalContext.current
    // Se guarda el id (no el objeto) para que el dialogo sobreviva al girar la pantalla.
    var idPorBorrar by rememberSaveable { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = { BarraVolver { nav.popBackStack() } },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Rutas.formulario()) },
                containerColor = Naranja,
                contentColor = Texto,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Nuevo plato") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Encabezado(
                    "Gestión de platos",
                    "Toca para editar · mantén presionado para eliminar"
                )
            }
            if (estado.platos.isEmpty()) {
                item { Text("No hay platos. Crea el primero con el botón naranja.") }
            }
            items(estado.platos, key = { it.id }) { plato ->
                PlatoCard(
                    plato = plato,
                    onClick = { nav.navigate(Rutas.formulario(plato.id)) },
                    onLongClick = { idPorBorrar = plato.id }
                )
            }
        }
    }

    val porBorrar = estado.platos.find { it.id == idPorBorrar }
    if (porBorrar != null) {
        AlertDialog(
            onDismissRequest = { idPorBorrar = null },
            title = { Text("Eliminar plato") },
            text = { Text("¿Seguro que quieres eliminar \"${porBorrar.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminarPlato(porBorrar.id)
                    idPorBorrar = null
                    Toast.makeText(context, "Plato eliminado", Toast.LENGTH_SHORT).show()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { idPorBorrar = null }) { Text("Cancelar") }
            }
        )
    }
}
