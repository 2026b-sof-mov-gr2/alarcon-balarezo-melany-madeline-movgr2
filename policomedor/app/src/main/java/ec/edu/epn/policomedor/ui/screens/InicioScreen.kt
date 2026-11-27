package ec.edu.epn.policomedor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.ui.components.BarraPrincipal
import ec.edu.epn.policomedor.ui.components.Encabezado
import ec.edu.epn.policomedor.ui.components.PlatoCard
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.navigation.irASeccion
import ec.edu.epn.policomedor.ui.theme.Naranja
import ec.edu.epn.policomedor.ui.theme.Texto
import ec.edu.epn.policomedor.ui.theme.VerdeMenta

/** Pantalla 01: disponibilidad de un vistazo. */
@Composable
fun InicioScreen(nav: NavHostController, estado: EstadoBar) {
    Scaffold(
        topBar = { BarraPrincipal() },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.irASeccion(Rutas.MESAS) },
                containerColor = Naranja,
                contentColor = Texto,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Reservar mesa") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Encabezado("Tu pausa, sin filas.", "Bar central · Campus universitario") }
            item { TarjetaMesas(estado.mesasLibres, estado.mesas.size) }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "¿Qué se te antoja?",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { nav.irASeccion(Rutas.MENU) }) { Text("Ver menú") }
                }
            }
            items(estado.platos, key = { it.id }) { plato ->
                PlatoCard(plato, onClick = { nav.navigate(Rutas.plato(plato.id)) })
            }
        }
    }
}

@Composable
private fun TarjetaMesas(libres: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("EN TIEMPO REAL", style = MaterialTheme.typography.labelSmall)
                Icon(Icons.Rounded.TableRestaurant, contentDescription = null)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$libres",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("  de $total mesas libres", style = MaterialTheme.typography.titleMedium)
            }
            LinearProgressIndicator(
                progress = { if (total > 0) libres / total.toFloat() else 0f },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = VerdeMenta,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Text("Encuentra tu sitio antes de llegar", style = MaterialTheme.typography.bodySmall)
        }
    }
}
