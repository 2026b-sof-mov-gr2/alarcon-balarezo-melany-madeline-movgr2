package ec.edu.epn.policomedor.ui.navigation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ec.edu.epn.policomedor.ui.PoliViewModel
import ec.edu.epn.policomedor.ui.screens.DetallePlatoScreen
import ec.edu.epn.policomedor.ui.screens.FormularioPlatoScreen
import ec.edu.epn.policomedor.ui.screens.GestionScreen
import ec.edu.epn.policomedor.ui.screens.InicioScreen
import ec.edu.epn.policomedor.ui.screens.MenuScreen
import ec.edu.epn.policomedor.ui.screens.MesasScreen
import ec.edu.epn.policomedor.ui.screens.PedidoScreen
import ec.edu.epn.policomedor.ui.screens.ReservaScreen

object Rutas {
    const val INICIO = "inicio"
    const val MESAS = "mesas"
    const val RESERVA = "reserva/{mesaId}"
    const val MENU = "menu"
    const val PLATO = "plato/{platoId}"
    const val PEDIDO = "pedido"
    const val GESTION = "gestion"
    const val FORMULARIO = "formulario/{platoId}"

    fun reserva(mesa: Int) = "reserva/$mesa"
    fun plato(id: Int) = "plato/$id"

    /** id 0 = crear un plato nuevo. */
    fun formulario(id: Int = 0) = "formulario/$id"
}

/** Cambia entre las cuatro secciones principales sin apilar pantallas repetidas. */
fun NavHostController.irASeccion(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.INICIO)
        launchSingleTop = true
    }
}

private data class Seccion(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector,
    val rutasHijas: List<String>
)

private val secciones = listOf(
    Seccion(Rutas.INICIO, "Inicio", Icons.Rounded.Home, emptyList()),
    Seccion(Rutas.MESAS, "Mesas", Icons.Rounded.TableRestaurant, listOf(Rutas.RESERVA)),
    Seccion(
        Rutas.MENU, "Menú", Icons.Rounded.Restaurant,
        listOf(Rutas.PLATO, Rutas.GESTION, Rutas.FORMULARIO)
    ),
    Seccion(Rutas.PEDIDO, "Pedidos", Icons.Rounded.ShoppingBag, emptyList())
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoliApp(vm: PoliViewModel = viewModel()) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                secciones.forEach { s ->
                    NavigationBarItem(
                        selected = rutaActual == s.ruta || rutaActual in s.rutasHijas,
                        onClick = { nav.irASeccion(s.ruta) },
                        icon = { Icon(s.icono, contentDescription = null) },
                        label = { Text(s.titulo) }
                    )
                }
            }
        }
    ) { padding ->
        PoliNavHost(nav, vm, Modifier.padding(padding).consumeWindowInsets(padding))
    }
}

@Composable
fun PoliNavHost(nav: NavHostController, vm: PoliViewModel, modifier: Modifier = Modifier) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val idArg = { nombre: String -> listOf(navArgument(nombre) { type = NavType.IntType }) }

    NavHost(nav, startDestination = Rutas.INICIO, modifier = modifier) {
        composable(Rutas.INICIO) { InicioScreen(nav, estado) }
        composable(Rutas.MESAS) { MesasScreen(nav, estado, vm) }
        composable(Rutas.RESERVA, arguments = idArg("mesaId")) {
            ReservaScreen(nav, estado, vm, it.arguments?.getInt("mesaId") ?: 0)
        }
        composable(Rutas.MENU) { MenuScreen(nav, estado) }
        composable(Rutas.PLATO, arguments = idArg("platoId")) {
            DetallePlatoScreen(nav, estado, vm, it.arguments?.getInt("platoId") ?: 0)
        }
        composable(Rutas.PEDIDO) { PedidoScreen(nav, estado, vm) }
        composable(Rutas.GESTION) { GestionScreen(nav, estado, vm) }
        composable(Rutas.FORMULARIO, arguments = idArg("platoId")) {
            FormularioPlatoScreen(nav, estado, vm, it.arguments?.getInt("platoId") ?: 0)
        }
    }
}
