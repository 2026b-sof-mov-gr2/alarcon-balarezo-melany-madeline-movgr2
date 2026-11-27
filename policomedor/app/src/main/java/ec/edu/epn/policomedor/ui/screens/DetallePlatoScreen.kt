package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraStock
import ec.edu.epn.policomedor.ui.components.BarraVolver
import ec.edu.epn.policomedor.ui.components.FotoPlato
import ec.edu.epn.policomedor.ui.components.dinero
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.navigation.irASeccion
import ec.edu.epn.policomedor.ui.theme.Blanco

/** Pantalla 05: decidir y confirmar. */
@Composable
fun DetallePlatoScreen(nav: NavHostController, estado: EstadoBar, vm: PoliViewModel, platoId: Int) {
    val context = LocalContext.current
    var cantidadElegida by rememberSaveable { mutableIntStateOf(1) }
    val plato = estado.platos.find { it.id == platoId }

    Scaffold(topBar = { BarraVolver { nav.popBackStack() } }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (plato == null) {
                Text("Este plato ya no está disponible.")
            } else {
                val cantidad = cantidadElegida.coerceIn(1, maxOf(1, plato.quedan))

                Text("Hecho para tu pausa", style = MaterialTheme.typography.headlineSmall)
                Box {
                    FotoPlato(
                        plato.foto, plato.nombre,
                        Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(24.dp))
                    )
                    if (plato.id == 1) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("EL FAVORITO DEL CAMPUS") },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Blanco),
                            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(plato.nombre, style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f))
                    Text(dinero(plato.precio), style = MaterialTheme.typography.titleLarge)
                }
                Text(plato.descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (plato.agotado) "Agotado · vuelve mañana"
                            else "Quedan ${plato.quedan} porciones",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        BarraStock(plato.quedan, plato.total)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Cantidad", style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f))
                    Surface(shape = RoundedCornerShape(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { cantidadElegida = cantidad - 1 },
                                enabled = cantidad > 1
                            ) { Icon(Icons.Rounded.Remove, contentDescription = "Menos") }
                            Text("$cantidad", textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(min = 32.dp))
                            IconButton(
                                onClick = { cantidadElegida = cantidad + 1 },
                                enabled = cantidad < plato.quedan
                            ) { Icon(Icons.Rounded.Add, contentDescription = "Más") }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null)
                    Text("  Retiro estimado: ${vm.horaEstimada()} · Bar central",
                        style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        if (vm.confirmarPedido(plato.id, cantidad)) {
                            Toast.makeText(context, "Pedido confirmado", Toast.LENGTH_SHORT).show()
                            nav.irASeccion(Rutas.PEDIDO)
                        } else {
                            Toast.makeText(context, "No hay porciones suficientes", Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                    enabled = !plato.agotado,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        if (plato.agotado) "Agotado"
                        else "Confirmar pedido · ${dinero(plato.precio * cantidad)}"
                    )
                }
            }
        }
    }
}
