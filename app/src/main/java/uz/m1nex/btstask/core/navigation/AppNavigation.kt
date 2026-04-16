package uz.m1nex.btstask.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import uz.m1nex.btstask.presentation.main.MainScreen
import uz.m1nex.btstask.presentation.map.MapScreen

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = MainScreenRoute
    ) {
        composable<MainScreenRoute> {
            MainScreen(
                onNavigateToMap = { orderId, orderLocationName, lat, lng ->
                    navController.navigate(MapScreenRoute(orderId, orderLocationName, lat, lng))
                }
            )
        }

        composable<MapScreenRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<MapScreenRoute>()
            MapScreen(
                orderId = args.orderId,
                locationName = args.orderLocationName,
                destLat = args.destinationLat,
                destLng = args.destinationLng,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}