package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.data.Mesa
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraPrincipal
import ec.edu.epn.policomedor.ui.components.Encabezado
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.theme.Crema
import ec.edu.epn.policomedor.ui.theme.Gris
import ec.edu.epn.policomedor.ui.theme.Naranja
import ec.edu.epn.policomedor.ui.theme.TextoSuave
import ec.edu.epn.policomedor.ui.theme.Verde
import ec.edu.epn.policomedor.ui.theme.VerdeClaro

/** Pantalla 02: el plano del bar. */
@Composable
fun MesasScreen(nav: NavHostController, estado: EstadoBar, vm: PoliViewModel) {
    val context = LocalContext.current
    var elegida by rememberSaveable { mutableStateOf<Int?>(null) }
    // Si la mesa elegida ya esta ocupada, la seleccion deja de ser valida.
    val seleccion = elegida?.takeIf { n -> estado.mesas.any { it.numero == n && !it.ocupada } }

    Scaffold(topBar = { BarraPrincipal() }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Encabezado(
                "Un lugar para ti",
                "${estado.mesasLibres} de ${estado.mesas.size} mesas libres"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("Bar central") })
                FilterChip(selected = false, onClick = {}, label = { Text("4 personas") })
            }
            estado.reserva?.let { r ->
                TextButton(onClick = { nav.navigate(Rutas.reserva(r.mesa)) }) {
                    Text("Ver tu reserva: mesa ${r.mesa}")
                }
            }
            Text("Selecciona una mesa", style = MaterialTheme.typography.titleMedium)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Rotulo("VENTANA")
                    PlanoMesas(estado.mesas, seleccion) { elegida = it }
                    Rotulo("ENTRADA")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Leyenda(VerdeClaro, "Libre")
                Leyenda(Gris, "Ocupada")
                Leyenda(Verde, "Tu selección")
            }
            if (seleccion != null) {
                ListItem(
                    headlineContent = { Text("Mesa $seleccion", fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("4 personas · Bar central") },
                    leadingContent = { Icon(Icons.Rounded.TableRestaurant, null) },
                    trailingContent = { AssistChip(onClick = {}, label = { Text("Gratis") }) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
            Button(
                onClick = {
                    val mesa = seleccion
                    if (mesa == null) {
                        Toast.makeText(context, "Primero selecciona una mesa libre", Toast.LENGTH_SHORT).show()
                    } else if (vm.reservarMesa(mesa)) {
                        Toast.makeText(context, "Mesa $mesa reservada", Toast.LENGTH_SHORT).show()
                        elegida = null
                        nav.navigate(Rutas.reserva(mesa))
                    } else {
                        Toast.makeText(context, "La mesa ya no está libre", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (seleccion == null) "Elige una mesa" else "Reservar mesa $seleccion")
            }
            Text(
                "Tienes 10 minutos para llegar.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
fun PlanoMesas(mesas: List<Mesa>, elegida: Int?, onElegir: (Int) -> Unit) {
    val filas = (mesas.size + 4) / 5
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        // Altura fija porque la cuadricula esta dentro de una columna con scroll.
        modifier = Modifier.height((filas * 40 + (filas - 1) * 8).dp),
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(mesas, key = { it.numero }) { mesa ->
            val esElegida = mesa.numero == elegida
            Surface(
                onClick = { onElegir(mesa.numero) },
                modifier = Modifier.height(40.dp),
                enabled = !mesa.ocupada,
                shape = RoundedCornerShape(8.dp),
                color = when {
                    esElegida -> Verde
                    mesa.ocupada -> Gris
                    else -> VerdeClaro
                },
                contentColor = when {
                    esElegida -> Crema
                    mesa.ocupada -> TextoSuave
                    else -> Verde
                },
                border = if (esElegida) BorderStroke(2.dp, Naranja) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(mesa.numero.toString().padStart(2, '0'), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Rotulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Leyenda(color: androidx.compose.ui.graphics.Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Text(" $texto", style = MaterialTheme.typography.labelMedium)
    }
}
