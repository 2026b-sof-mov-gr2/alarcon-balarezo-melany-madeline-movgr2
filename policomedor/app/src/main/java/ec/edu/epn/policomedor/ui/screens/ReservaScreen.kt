package ec.edu.epn.policomedor.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ec.edu.epn.policomedor.data.EstadoBar
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.components.BarraVolver
import ec.edu.epn.policomedor.ui.navigation.Rutas
import ec.edu.epn.policomedor.ui.navigation.irASeccion

/** Pantalla 03: confirmacion de la reserva. */
@Composable
fun ReservaScreen(nav: NavHostController, estado: EstadoBar, vm: PoliViewModel, mesaId: Int) {
    val context = LocalContext.current
    var confirmarCancelar by rememberSaveable { mutableStateOf(false) }
    val reserva = estado.reserva?.takeIf { it.mesa == mesaId }

    Scaffold(topBar = { BarraVolver { nav.popBackStack() } }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (reserva == null) {
                Text("No hay una reserva activa para esta mesa.")
            } else {
                Box(
                    Modifier.size(72.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Check, contentDescription = "Reserva exitosa") }
                Text("¡Tu mesa te espera!", style = MaterialTheme.typography.headlineSmall)
                Text("Menos vueltas. Más tiempo para ti.", style = MaterialTheme.typography.bodySmall)

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("RESERVA CONFIRMADA", style = MaterialTheme.typography.labelSmall)
                        Text("Mesa ${reserva.mesa}", style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold)
                        Text("Bar central", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth()) {
                            Dato("PERSONAS", "${reserva.personas} personas", Modifier.weight(1f))
                            Dato("LLEGA ANTES DE", reserva.horaLimite, Modifier.weight(1f))
                        }
                        Text("Código de reserva: ${reserva.codigo}",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedCard(Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text("Te guardamos el sitio por 10 min.") },
                        supportingContent = { Text("Muestra tu código al llegar al bar.") },
                        leadingContent = { Icon(Icons.Rounded.Schedule, null) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
                Button(
                    onClick = { nav.irASeccion(Rutas.MENU) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Ahora, elige qué comer") }
                TextButton(onClick = { confirmarCancelar = true }) { Text("Cancelar reserva") }
            }
        }
    }

    if (confirmarCancelar && reserva != null) {
        AlertDialog(
            onDismissRequest = { confirmarCancelar = false },
            title = { Text("Cancelar reserva") },
            text = { Text("¿Quieres liberar la mesa ${reserva.mesa}?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCancelar = false
                    vm.cancelarReserva()
                    Toast.makeText(context, "Reserva cancelada", Toast.LENGTH_SHORT).show()
                    nav.popBackStack()
                }) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelar = false }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun Dato(titulo: String, valor: String, modifier: Modifier) {
    Column(modifier) {
        Text(titulo, style = MaterialTheme.typography.labelSmall)
        Text(valor, style = MaterialTheme.typography.titleMedium)
    }
}
