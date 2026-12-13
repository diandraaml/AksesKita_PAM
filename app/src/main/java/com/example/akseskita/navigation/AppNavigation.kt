package com.example.akseskita.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.akseskita.components.BottomNavigationBar
import com.example.akseskita.components.bottomNavItems
import com.example.akseskita.screen.auth.LoginScreen
import com.example.akseskita.screen.auth.RegisterScreen
import com.example.akseskita.screen.auth.SplashScreen
import com.example.akseskita.screen.community.CommunityFormScreen
import com.example.akseskita.screen.community.AddCommunityScreen
import com.example.akseskita.screen.community.ChatScreen
import com.example.akseskita.screen.community.CommunityDetailScreen
import com.example.akseskita.screen.community.CommunityListScreen
import com.example.akseskita.screen.home.HomeScreen
import com.example.akseskita.screen.place.AddPlaceScreen
import com.example.akseskita.screen.place.EditPlaceScreen
import com.example.akseskita.screen.place.PlaceDetailScreen
import com.example.akseskita.screen.place.PlaceListScreen
import com.example.akseskita.screen.profile.ProfileScreen
import com.example.akseskita.screen.review.AddReviewScreen
import com.example.akseskita.screen.review.ReviewListScreen
import com.example.akseskita.ui.theme.AkBackground
import com.example.akseskita.viewmodel.AuthStatus
import com.example.akseskita.viewmodel.AuthViewModel

private val authRoutes = setOf(Screen.Splash.route, Screen.Login.route, Screen.Register.route)

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    // Hapus pesan error/info lama setiap kali berpindah halaman (tidak terpicu saat layar diputar).
    var lastRoute by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(currentRoute) {
        if (lastRoute != null && lastRoute != currentRoute) authViewModel.clearMessages()
        lastRoute = currentRoute
    }

    // Penjaga session: satu tempat yang mengatur perpindahan akibat login/logout.
    LaunchedEffect(authState.status, currentRoute) {
        val route = currentRoute ?: return@LaunchedEffect
        when (authState.status) {
            AuthStatus.Authenticated ->
                if (route == Screen.Login.route || route == Screen.Register.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            AuthStatus.Unauthenticated ->
                if (route !in authRoutes) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            AuthStatus.Checking -> Unit
        }
    }

    val placeIdArg = listOf(navArgument(ARG_PLACE_ID) { type = NavType.StringType })
    val communityIdArg = listOf(navArgument(ARG_COMMUNITY_ID) { type = NavType.StringType })

    Scaffold(
        containerColor = AkBackground,
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onItemClick = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            // consumeWindowInsets agar imePadding() di screen tidak menghitung inset dua kali
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 12 } }
        ) {
            // ---------- Autentikasi ----------
            composable(Screen.Splash.route) {
                SplashScreen(
                    status = authState.status,
                    onResolved = { isAuthenticated ->
                        val target = if (isAuthenticated) Screen.Home.route else Screen.Login.route
                        navController.navigate(target) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onRegisterClick = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // ---------- Halaman utama ----------
            composable(Screen.Home.route) {
                val openTab: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                HomeScreen(
                    viewModel = authViewModel,
                    onExplore = { openTab(Screen.PlaceList.route) },
                    onAddPlace = { navController.navigate(Screen.AddPlace.route) },
                    onCommunities = { openTab(Screen.CommunityList.route) },
                    onProfile = { openTab(Screen.Profile.route) },
                    onPlaceClick = { id -> navController.navigate(Screen.PlaceDetail.createRoute(id)) },
                    onCommunityClick = { id -> navController.navigate(Screen.CommunityDetail.createRoute(id)) }
                )
            }
            composable(Screen.Profile.route) { ProfileScreen(viewModel = authViewModel) }

            // ---------- Tempat (Anggota 1) ----------
            composable(Screen.PlaceList.route) {
                PlaceListScreen(
                    onPlaceClick = { id -> navController.navigate(Screen.PlaceDetail.createRoute(id)) },
                    onAddPlaceClick = { navController.navigate(Screen.AddPlace.route) }
                )
            }
            composable(Screen.AddPlace.route) {
                AddPlaceScreen(
                    onBack = { navController.popBackStack() },
                    // Setelah tersimpan: buka detail tempat baru, halaman Tambah dibuang dari back stack.
                    onPlaceSaved = { id ->
                        navController.navigate(Screen.PlaceDetail.createRoute(id)) {
                            popUpTo(Screen.AddPlace.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.EditPlace.route, arguments = placeIdArg) { entry ->
                val placeId = entry.arguments?.getString(ARG_PLACE_ID).orEmpty()
                EditPlaceScreen(
                    placeId = placeId,
                    onBack = { navController.popBackStack() },
                    onPlaceSaved = { navController.popBackStack() }
                )
            }
            composable(Screen.PlaceDetail.route, arguments = placeIdArg) { entry ->
                val placeId = entry.arguments?.getString(ARG_PLACE_ID).orEmpty()
                PlaceDetailScreen(
                    placeId = placeId,
                    onBack = { navController.popBackStack() },
                    onSeeAllReviews = { navController.navigate(Screen.ReviewList.createRoute(placeId)) },
                    onWriteReview = { navController.navigate(Screen.AddReview.createRoute(placeId)) },
                    onEditPlace = { navController.navigate(Screen.EditPlace.createRoute(placeId)) },
                    onPlaceDeleted = { navController.popBackStack() }
                )
            }

            // ---------- Ulasan (Anggota 2) ----------
            composable(Screen.ReviewList.route, arguments = placeIdArg) { entry ->
                val placeId = entry.arguments?.getString(ARG_PLACE_ID).orEmpty()
                ReviewListScreen(
                    placeId = placeId,
                    onBack = { navController.popBackStack() },
                    onWriteReview = { navController.navigate(Screen.AddReview.createRoute(placeId)) }
                )
            }
            composable(Screen.AddReview.route, arguments = placeIdArg) { entry ->
                val placeId = entry.arguments?.getString(ARG_PLACE_ID).orEmpty()
                AddReviewScreen(placeId = placeId, onBack = { navController.popBackStack() })
            }

            // ---------- Komunitas (Anggota 3) ----------
            composable(Screen.CommunityList.route) {
                CommunityListScreen(
                    onCommunityClick = { id -> navController.navigate(Screen.CommunityDetail.createRoute(id)) },
                    onOpenChat = { id -> navController.navigate(Screen.Chat.createRoute(id)) },
                    onAddCommunityClick = { navController.navigate(Screen.AddCommunity.route) }
                )
            }
            composable(Screen.AddCommunity.route) {
                AddCommunityScreen(onBack = { navController.popBackStack() }, onSaved = { id -> navController.navigate(Screen.Chat.createRoute(id)) { popUpTo(Screen.AddCommunity.route) { inclusive = true } } })
            }
            composable(Screen.EditCommunity.route, arguments = communityIdArg) { entry ->
                CommunityFormScreen(entry.arguments?.getString(ARG_COMMUNITY_ID).orEmpty(), { navController.popBackStack() }, { navController.popBackStack() })
            }
            composable(Screen.CommunityDetail.route, arguments = communityIdArg) { entry ->
                val communityId = entry.arguments?.getString(ARG_COMMUNITY_ID).orEmpty()
                CommunityDetailScreen(
                    communityId = communityId,
                    onBack = { navController.popBackStack() },
                    onOpenChat = { navController.navigate(Screen.Chat.createRoute(communityId)) { popUpTo(Screen.CommunityDetail.route) { inclusive = true }; launchSingleTop = true } },
                    onEdit = { navController.navigate(Screen.EditCommunity.createRoute(communityId)) },
                    onLeft = { navController.navigate(Screen.CommunityList.route) { popUpTo(Screen.CommunityList.route) { inclusive = true }; launchSingleTop = true } }
                )
            }
            composable(Screen.Chat.route, arguments = communityIdArg) { entry ->
                val communityId = entry.arguments?.getString(ARG_COMMUNITY_ID).orEmpty()
                ChatScreen(communityId = communityId, onBack = { navController.popBackStack() }, onInfo = { navController.navigate(Screen.CommunityDetail.createRoute(communityId)) })
            }
        }
    }
}
