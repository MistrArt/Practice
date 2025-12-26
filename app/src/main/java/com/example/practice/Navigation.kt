package com.example.practice

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.practice.data.local.FilterPreferences
import com.example.practice.data.local.ProfilePreferences
import com.example.practice.di.AppContainer

sealed class Screen(val route: String) {
    data object MoviesList : Screen("movies_list")
    data object MovieDetails : Screen("movie_details/{movieId}") {
        const val ARG_MOVIE_ID = "movieId"

        fun createRoute(id: Int): String = "movie_details/$id"
    }

    data object Favorites : Screen("favorites")
    data object FilterSettings : Screen("filter_settings")
    data object Profile : Screen("profile")
    data object EditProfile : Screen("edit_profile")
}

data class BottomNavItem(
    val screen: Screen,
    val title: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.MoviesList,
        title = "Фильмы",
        icon = Icons.AutoMirrored.Filled.List
    ),
    BottomNavItem(
        screen = Screen.Favorites,
        title = "Избранное",
        icon = Icons.Default.Favorite
    ),
    BottomNavItem(
        screen = Screen.Profile,
        title = "Профиль",
        icon = Icons.Default.Person
    )
)

@Composable
fun PracticeApp() {
    val navController = rememberNavController()
    val moviesViewModel: MoviesViewModel = viewModel()
    val context = LocalContext.current
    val filterPreferences = remember { FilterPreferences(context) }
    val profilePreferences = remember { ProfilePreferences(context) }
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FavoritesViewModel(context) as T
            }
        }
    )

        PracticeScaffold(
        navController = navController,
        bottomItems = bottomNavItems
    ) { innerNavHostController ->
        PracticeNavHost(
            navController = innerNavHostController,
            moviesViewModel = moviesViewModel,
            filterPreferences = filterPreferences,
            favoritesViewModel = favoritesViewModel,
            profilePreferences = profilePreferences
        )
    }
}

@Composable
fun PracticeScaffold(
    navController: NavHostController,
    bottomItems: List<BottomNavItem>,
    content: @Composable (NavHostController) -> Unit
) {
    Scaffold(
        bottomBar = {
            val backStackEntry = navController.currentBackStackEntryAsState().value
            val currentRoute = backStackEntry?.destination?.route

            NavigationBar {
                bottomItems.forEach { item ->
                    val isSelected = when (item.screen) {
                        is Screen.MoviesList -> currentRoute?.startsWith(Screen.MoviesList.route) == true
                        is Screen.Favorites -> currentRoute == item.screen.route
                        is Screen.Profile -> currentRoute == item.screen.route || currentRoute == Screen.EditProfile.route
                        is Screen.MovieDetails -> false
                        is Screen.FilterSettings -> false
                        is Screen.EditProfile -> false
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(
                                when (item.screen) {
                                    is Screen.MoviesList -> item.screen.route
                                    is Screen.Favorites -> item.screen.route
                                    is Screen.Profile -> item.screen.route
                                    is Screen.MovieDetails -> item.screen.route
                                    is Screen.FilterSettings -> item.screen.route
                                    is Screen.EditProfile -> item.screen.route
                                }
                            ) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = { Text(item.title) }
                    )
                }
            }
        }
    ) { _ ->
        content(navController)
    }
}

@Composable
fun PracticeNavHost(
    navController: NavHostController,
    moviesViewModel: MoviesViewModel,
    filterPreferences: FilterPreferences,
    favoritesViewModel: FavoritesViewModel,
    profilePreferences: ProfilePreferences
) {
    val uiState by moviesViewModel.uiState.collectAsState()
    val filterSettings by filterPreferences.filterSettings.collectAsState(
        initial = com.example.practice.data.local.FilterSettings()
    )
    val scope = rememberCoroutineScope()
    val badgeCache = AppContainer.badgeCache

    // Обновляем состояние бейджа при изменении фильтров
    LaunchedEffect(filterSettings) {
        badgeCache.updateBadgeState(filterSettings)
    }

    // Загружаем фильмы при первом запуске с применением сохраненных фильтров
    LaunchedEffect(Unit) {
        moviesViewModel.loadMovies(filters = filterSettings)
        badgeCache.updateBadgeState(filterSettings)
    }

    NavHost(
        navController = navController,
        startDestination = Screen.MoviesList.route
    ) {
        composable(Screen.MoviesList.route) {
            MoviesListScreen(
                uiState = uiState,
                onRetryClick = { 
                    moviesViewModel.loadMovies(filters = filterSettings)
                },
                onSearchClick = { query ->
                    moviesViewModel.loadMovies(query = query, filters = filterSettings)
                },
                onMovieClick = { movie ->
                    android.util.Log.d("Navigation", "Movie clicked: ${movie.title}, id: ${movie.id}")
                    val route = Screen.MovieDetails.createRoute(movie.id)
                    android.util.Log.d("Navigation", "Navigating to: $route")
                    navController.navigate(route)
                },
                onFilterSettingsClick = {
                    navController.navigate(Screen.FilterSettings.route)
                },
                onAddToFavorites = { movie ->
                    scope.launch {
                        favoritesViewModel.addToFavorites(movie)
                    }
                },
                showFilterBadge = badgeCache.shouldShowBadge()
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                favoritesViewModel = favoritesViewModel,
                onMovieClick = { movie ->
                    navController.navigate(Screen.MovieDetails.createRoute(movie.id))
                },
                onAddToFavorites = { movie ->
                    scope.launch {
                        favoritesViewModel.addToFavorites(movie)
                    }
                }
            )
        }

        composable(Screen.FilterSettings.route) {
            FilterSettingsScreen(
                filterPreferences = filterPreferences,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onFiltersApplied = { filters ->
                    // Применяем фильтры после их сохранения
                    moviesViewModel.loadMovies(filters = filters)
                }
            )
        }

        composable(Screen.MovieDetails.route) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString(Screen.MovieDetails.ARG_MOVIE_ID)?.toIntOrNull()
            val movie = movieId?.let { moviesViewModel.getMovieById(it) }
            
            var detailedMovie by remember { mutableStateOf(movie) }
            var isLoadingDetails by remember { mutableStateOf(false) }
            var isFavorite by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            
            LaunchedEffect(movieId) {
                if (movieId != null) {
                    isLoadingDetails = true
                    isFavorite = favoritesViewModel.isFavorite(movieId)
                    
                    try {
                        // Пытаемся загрузить детали фильма
                        detailedMovie = moviesViewModel.loadMovieDetails(movieId)
                        // Если фильм не найден в списке, пытаемся получить его из избранного
                        if (detailedMovie == null) {
                            val favoriteMovie = favoritesViewModel.favorites.value.firstOrNull { it.id == movieId }
                            detailedMovie = favoriteMovie
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Navigation", "Error loading movie details", e)
                        // Если не удалось загрузить, пытаемся получить из избранного
                        val favoriteMovie = favoritesViewModel.favorites.value.firstOrNull { it.id == movieId }
                        detailedMovie = favoriteMovie
                    } finally {
                        isLoadingDetails = false
                    }
                }
            }
            
            MovieDetailsScreen(
                movie = detailedMovie,
                isLoadingDetails = isLoadingDetails,
                isFavorite = isFavorite,
                onToggleFavorite = {
                    scope.launch {
                        if (detailedMovie != null) {
                            if (isFavorite) {
                                favoritesViewModel.removeFromFavorites(detailedMovie!!.id)
                            } else {
                                favoritesViewModel.addToFavorites(detailedMovie!!)
                            }
                            isFavorite = !isFavorite
                        }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                profilePreferences = profilePreferences,
                onEditClick = {
                    navController.navigate(Screen.EditProfile.route)
                }
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                profilePreferences = profilePreferences,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
