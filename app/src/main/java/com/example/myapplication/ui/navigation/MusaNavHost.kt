package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.Routes
import com.example.myapplication.data.MuseumData
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.data.repository.ComentarioRepository
import com.example.myapplication.data.repository.MetRepository
import com.example.myapplication.ui.screens.DetalleObraScreen
import com.example.myapplication.ui.screens.ExplorarScreen
import com.example.myapplication.ui.screens.FavoritasScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.MiRutaScreen
import com.example.myapplication.ui.screens.ReservarScreen
import com.example.myapplication.viewmodel.CatalogoViewModel
import com.example.myapplication.viewmodel.ComentarioViewModel
import com.example.myapplication.viewmodel.ComentarioViewModelFactory
import com.example.myapplication.viewmodel.MetViewModel
import com.example.myapplication.viewmodel.MetViewModelFactory
import com.example.myapplication.viewmodel.MuseoViewModel
import com.example.myapplication.viewmodel.VisitaViewModel

// Punto de entrada de la UI: obtiene los ViewModels y decide entre login y la app.
@Composable
fun MusaRoot(
    museo: MuseoViewModel = viewModel(),
    catalogo: CatalogoViewModel = viewModel(),
    visita: VisitaViewModel = viewModel(),
    comentarios: ComentarioViewModel = viewModel(
        factory = ComentarioViewModelFactory(ComentarioRepository(RetrofitClient.comentariosApi))
    ),
    met: MetViewModel = viewModel(
        factory = MetViewModelFactory(MetRepository(RetrofitClient.metApi))
    )
) {
    val usuario by museo.currentUser.collectAsState()
    val sesion = usuario
    if (sesion == null) {
        LoginScreen(
            onLogin = museo::login,
            onCreateUser = museo::createUser,
            onGuest = museo::continueAsGuest
        )
    } else {
        MusaApp(
            usuario = sesion,
            museo = museo,
            catalogo = catalogo,
            visita = visita,
            comentarios = comentarios,
            met = met
        )
    }
}

// Navegación y estructura de la app. Solo conecta estados (ViewModel) con pantallas (View).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusaApp(
    usuario: UserEntity,
    museo: MuseoViewModel,
    catalogo: CatalogoViewModel,
    visita: VisitaViewModel,
    comentarios: ComentarioViewModel,
    met: MetViewModel
) {
    val favoritos by museo.favoriteIds.collectAsState()
    val rutas by museo.routes.collectAsState()
    val reservas by museo.reservations.collectAsState()
    val reservaUi by museo.reservaUi.collectAsState()
    val obrasFavoritas by museo.obrasFavoritas.collectAsState()
    val visitaUi by visita.ui.collectAsState()
    val busqueda by catalogo.busqueda.collectAsState()
    val categoriaSeleccionada by catalogo.categoria.collectAsState()
    val obrasFiltradas by catalogo.obrasFiltradas.collectAsState()
    val obraSeleccionada by catalogo.obraSeleccionada.collectAsState()

    // Las opiniones se publican con el perfil activo; al cambiar de usuario se actualiza
    LaunchedEffect(usuario.id) {
        comentarios.setUsuario(usuario.id, usuario.nombre)
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    fun navigateTo(route: String) {
        if (currentRoute == Routes.DETAIL) {
            navController.popBackStack()
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun abrirObra(id: Int) {
        catalogo.abrirObra(id)
        navController.navigate(Routes.DETAIL) { launchSingleTop = true }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("▲ Musa · ${usuario.nombre}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.secondary
                ),
                actions = {
                    TextButton(onClick = museo::logout) { Text("Salir") }
                }
            )
        },
        bottomBar = {
            MusaBottomBar(
                currentRoute = currentRoute,
                favoritosCount = favoritos.size,
                onNavigate = { route -> navigateTo(route) }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    categories = MuseumData.categories,
                    obras = catalogo.obras,
                    obraDelDia = catalogo.obraDelDia,
                    horarioReservado = reservaUi.reservaActiva?.horario,
                    visitantes = reservaUi.reservaActiva?.visitantes ?: 1,
                    visita = visitaUi,
                    onIniciarVisita = visita::iniciar,
                    onFinalizarVisita = visita::finalizar,
                    onLecturaPasos = visita::registrarLectura,
                    onExplore = { navigateTo(Routes.EXPLORE) },
                    onCategoryClick = { nombre ->
                        catalogo.seleccionarCategoria(nombre)
                        navigateTo(Routes.EXPLORE)
                    },
                    onOpenObra = { id -> abrirObra(id) },
                    onViewBooking = { navigateTo(Routes.BOOKING) }
                )
            }

            composable(Routes.EXPLORE) {
                ExplorarScreen(
                    searchQuery = busqueda,
                    onSearchChange = catalogo::onBusquedaChange,
                    categories = MuseumData.categories,
                    categoriaSeleccionada = categoriaSeleccionada,
                    onCategorySelect = catalogo::seleccionarCategoria,
                    obras = obrasFiltradas,
                    favoritos = favoritos,
                    onToggleFavorite = museo::toggleFavorite,
                    onOpenObra = { id -> abrirObra(id) }
                )
            }

            composable(Routes.FAVORITES) {
                FavoritasScreen(
                    obras = obrasFavoritas,
                    onToggleFavorite = museo::toggleFavorite,
                    onOpenObra = { id -> abrirObra(id) },
                    onExplore = { navigateTo(Routes.EXPLORE) }
                )
            }

            composable(Routes.CURATOR) {
                MiRutaScreen(
                    obras = catalogo.obras,
                    favoritos = favoritos,
                    reservas = reservas,
                    rutas = rutas,
                    onCreate = museo::addRoute,
                    onUpdate = museo::updateRoute,
                    onArchive = museo::archiveRoute,
                    onDelete = museo::deleteRoute
                )
            }

            composable(Routes.BOOKING) {
                ReservarScreen(
                    horarios = reservaUi.horarios,
                    horarioSeleccionado = reservaUi.horarioSeleccionado,
                    visitantes = reservaUi.visitantes,
                    cuposMaximos = reservaUi.cuposDisponibles,
                    reservaActiva = reservaUi.reservaActiva,
                    onSelectHorario = museo::seleccionarHorario,
                    onIncrease = museo::aumentarVisitantes,
                    onDecrease = museo::disminuirVisitantes,
                    onConfirm = { museo.confirmarReserva(catalogo.obraDelDia.id) },
                    onCancel = museo::cancelarReservaActiva
                )
            }

            composable(Routes.DETAIL) {
                val obra = obraSeleccionada
                val fotosFlow = remember(obra?.id) { museo.photosFor(obra?.id ?: -1) }
                val fotos by fotosFlow.collectAsState(initial = emptyList())

                DetalleObraScreen(
                    obra = obra,
                    isFavorite = obra != null && obra.id in favoritos,
                    onToggleFavorite = { obra?.let { museo.toggleFavorite(it.id) } },
                    onBack = { navController.popBackStack() },
                    onReservar = { navigateTo(Routes.BOOKING) },
                    comentariosViewModel = comentarios,
                    metViewModel = met,
                    fotos = fotos,
                    onAddPhoto = { ruta -> obra?.let { museo.addPhoto(it.id, ruta) } },
                    onDeletePhoto = museo::deletePhoto
                )
            }
        }
    }
}

@Composable
private fun MusaBottomBar(
    currentRoute: String?,
    favoritosCount: Int,
    onNavigate: (String) -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.secondary,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = { onNavigate(Routes.HOME) },
            icon = { Text("\uD83C\uDFF0") },
            label = { Text("Inicio") },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentRoute == Routes.EXPLORE,
            onClick = { onNavigate(Routes.EXPLORE) },
            icon = { Text("\uD83C\uDFFA") },
            label = { Text("Explorar") },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentRoute == Routes.FAVORITES,
            onClick = { onNavigate(Routes.FAVORITES) },
            icon = { Text("\uD83D\uDC8E") },
            label = { Text("Favoritas ($favoritosCount)") },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CURATOR,
            onClick = { onNavigate(Routes.CURATOR) },
            icon = { Text("✦") },
            label = { Text("Mi ruta") },
            colors = itemColors
        )
        NavigationBarItem(
            selected = currentRoute == Routes.BOOKING,
            onClick = { onNavigate(Routes.BOOKING) },
            icon = { Text("\uD83C\uDF9F\uFE0F") },
            label = { Text("Reservar") },
            colors = itemColors
        )
    }
}
