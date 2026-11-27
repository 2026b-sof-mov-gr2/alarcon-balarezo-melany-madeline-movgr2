package ec.edu.epn.policomedor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.Categoria
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.ui.components.BarraPrincipal
import ec.edu.epn.policomedor.ui.components.Encabezado
import ec.edu.epn.policomedor.ui.components.PlatoCard
import ec.edu.epn.policomedor.ui.navigation.Rutas

/** Pantalla 04: buscar, filtrar y agregar. */
@Composable
fun MenuScreen(nav: NavHostController, estado: EstadoBar) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf<Categoria?>(null) } // null = Todos

    val visibles = estado.platos.filter {
        (categoria == null || it.categoria == categoria) &&
            it.nombre.contains(busqueda.trim(), ignoreCase = true)
    }
    val filtros: List<Categoria?> = listOf<Categoria?>(null) + Categoria.entries
    val coloresChip = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    Scaffold(topBar = { BarraPrincipal() }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Encabezado("El menú de hoy", "Preparado aquí. Disfrútalo sin esperar.") }
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = { Text("Busca tu próximo favorito") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Buscar") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtros) { c ->
                        FilterChip(
                            selected = categoria == c,
                            onClick = { categoria = c },
                            label = { Text(c?.etiqueta ?: "Todos") },
                            colors = coloresChip
                        )
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { nav.navigate(Rutas.GESTION) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Text("  Gestionar platos")
                }
            }
            item {
                Text(
                    "Platos: ${visibles.size}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
            items(visibles, key = { it.id }) { plato ->
                PlatoCard(
                    plato = plato,
                    onClick = { nav.navigate(Rutas.plato(plato.id)) },
                    onAgregar = { nav.navigate(Rutas.plato(plato.id)) }
                )
            }
        }
    }
}
