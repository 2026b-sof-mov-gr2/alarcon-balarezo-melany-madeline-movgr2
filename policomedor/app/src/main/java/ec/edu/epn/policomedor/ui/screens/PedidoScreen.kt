package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.data.Pedido
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraPrincipal
import ec.edu.epn.policomedor.ui.components.Encabezado
import ec.edu.epn.policomedor.ui.components.FotoPlato
import ec.edu.epn.policomedor.ui.components.dinero
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.navigation.irASeccion
import ec.edu.epn.policomedor.ui.theme.Naranja
import ec.edu.epn.policomedor.ui.theme.VerdeMenta

/** Pantalla 06: seguimiento hasta el bar. */
@Composable
fun PedidoScreen(nav: NavHostController, estado: EstadoBar, vm: PoliViewModel) {
    val context = LocalContext.current
    var numeroPorCancelar by rememberSaveable { mutableStateOf<Int?>(null) }
    val ultimo = estado.pedidos.lastOrNull()

    Scaffold(topBar = { BarraPrincipal() }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (ultimo == null) {
                item { Encabezado("Aún no tienes pedidos", "Elige algo del menú de hoy") }
            } else {
                item { Encabezado("Tu pausa está en marcha", "Hoy · Bar central") }
                item { TarjetaEstado(ultimo) }
                item { Text("Tu almuerzo", style = MaterialTheme.typography.titleMedium) }
                items(estado.pedidos, key = { it.numero }) { p ->
                    Card(colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface)) {
                        ListItem(
                            headlineContent = { Text(p.nombrePlato, fontWeight = FontWeight.Bold) },
                            supportingContent = {
                                Column {
                                    Text(if (p.cantidad == 1) "1 porción" else "${p.cantidad} porciones")
                                    TextButton(
                                        onClick = { numeroPorCancelar = p.numero },
                                        contentPadding = PaddingValues(0.dp)
                                    ) { Text("Cancelar pedido") }
                                }
                            },
                            leadingContent = {
                                FotoPlato(p.foto, p.nombrePlato,
                                    Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                            },
                            trailingContent = { Text(dinero(p.total)) },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surface)
                        )
                    }
                }
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total · paga en el bar")
                            Text(dinero(estado.pedidos.sumOf { it.total }),
                                fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            estado.reserva?.let { r ->
                item {
                    OutlinedCard(onClick = { nav.navigate(Rutas.reserva(r.mesa)) }) {
                        ListItem(
                            headlineContent = { Text("Mesa ${r.mesa} reservada") },
                            supportingContent = {
                                Text("${r.personas} personas · llega antes de las ${r.horaLimite}")
                            },
                            leadingContent = { Icon(Icons.Rounded.TableRestaurant, null) },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surface)
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = { nav.irASeccion(Rutas.MENU) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Ver menú") }
            }
        }
    }

    val porCancelar = estado.pedidos.find { it.numero == numeroPorCancelar }
    if (porCancelar != null) {
        AlertDialog(
            onDismissRequest = { numeroPorCancelar = null },
            title = { Text("Cancelar pedido") },
            text = { Text("¿Cancelar ${porCancelar.nombrePlato}?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.cancelarPedido(porCancelar.numero)
                    numeroPorCancelar = null
                    Toast.makeText(context, "Pedido cancelado", Toast.LENGTH_SHORT).show()
                }) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { numeroPorCancelar = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun TarjetaEstado(p: Pedido) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PEDIDO CONFIRMADO", style = MaterialTheme.typography.labelSmall)
            Text("Ya estamos cocinando", style = MaterialTheme.typography.titleLarge)
            Text("Retira a las ${p.horaRetiro}", style = MaterialTheme.typography.titleMedium)
            Text("Pedido #P-${p.numero} · Paga al retirar",
                style = MaterialTheme.typography.bodySmall)
            // Tres tramos: recibido, cocinando, listo.
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1f to VerdeMenta, 0.6f to Naranja, 0f to Naranja).forEach { (avance, color) ->
                    LinearProgressIndicator(
                        progress = { avance },
                        modifier = Modifier.weight(1f).height(4.dp),
                        color = color,
                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }
}
