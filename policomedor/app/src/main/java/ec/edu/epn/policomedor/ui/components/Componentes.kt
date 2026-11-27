package ec.edu.epn.policomedor.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.widget.Toast
import ec.edu.epn.policomedor.R
import ec.edu.epn.policomedor.data.Foto
import ec.edu.epn.policomedor.data.Plato
import ec.edu.epn.policomedor.ui.theme.Crema
import java.util.Locale

fun dinero(valor: Double): String = "$" + String.format(Locale.US, "%.2f", valor)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraPrincipal() {
    val context = LocalContext.current
    TopAppBar(
        title = { Text("policomedor", style = MaterialTheme.typography.titleLarge) },
        actions = {
            IconButton(onClick = {
                Toast.makeText(context, "No tienes avisos nuevos", Toast.LENGTH_SHORT).show()
            }) {
                BadgedBox(badge = { Badge(containerColor = MaterialTheme.colorScheme.secondary) }) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Avisos")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Crema,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun Encabezado(titulo: String, subtitulo: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(titulo, style = MaterialTheme.typography.headlineSmall)
        Text(
            subtitulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Reemplaza a AsyncImage: las fotos van dentro de la app, sin librerias de terceros. */
@Composable
fun FotoPlato(foto: Foto, descripcion: String, modifier: Modifier = Modifier) {
    val recurso = when (foto) {
        Foto.POLLO -> R.drawable.plato_pollo
        Foto.BOWL -> R.drawable.plato_bowl
        Foto.PASTA -> R.drawable.plato_pasta
        Foto.NINGUNA -> null
    }
    if (recurso != null) {
        Image(
            painter = painterResource(recurso),
            contentDescription = descripcion,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Restaurant,
                contentDescription = descripcion,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun BarraStock(quedan: Int, total: Int, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { if (total > 0) quedan / total.toFloat() else 0f },
        modifier = modifier.fillMaxWidth().height(4.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        gapSize = 0.dp,
        drawStopIndicator = {}
    )
}

/**
 * Composable reutilizable en Inicio, Menu y Gestion de platos.
 * onClick = abrir; onLongClick = borrar (solo en Gestion); onAgregar = boton "+".
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlatoCard(
    plato: Plato,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onAgregar: (() -> Unit)? = null
) {
    val atenuado = if (plato.agotado) 0.6f else 1f
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = if (onLongClick != null) "Eliminar" else null
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                FotoPlato(
                    plato.foto, plato.nombre,
                    Modifier.size(88.dp).clip(RoundedCornerShape(16.dp)).alpha(atenuado)
                )
                if (plato.agotado) {
                    Badge(
                        containerColor = Crema,
                        modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                    ) { Text("Agotado", Modifier.padding(2.dp)) }
                }
            }
            Column(
                Modifier.weight(1f).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(plato.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    plato.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(dinero(plato.precio), fontWeight = FontWeight.Bold)
                Text(
                    if (plato.agotado) "Agotado · vuelve mañana"
                    else "Quedan ${plato.quedan} de ${plato.total}",
                    style = MaterialTheme.typography.labelSmall
                )
                BarraStock(plato.quedan, plato.total)
            }
            if (onAgregar != null && !plato.agotado) {
                FilledTonalIconButton(onClick = onAgregar) {
                    Icon(Icons.Rounded.Add, contentDescription = "Agregar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraVolver(onVolver: () -> Unit) {
    TopAppBar(
        title = { Text("Volver", style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Crema)
    )
}
