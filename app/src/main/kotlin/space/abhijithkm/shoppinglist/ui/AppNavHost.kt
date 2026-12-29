package space.abhijithkm.shoppinglist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import space.abhijithkm.shoppinglist.ui.categories.CategoriesScreen
import space.abhijithkm.shoppinglist.ui.detail.DetailScreen
import space.abhijithkm.shoppinglist.ui.lists.ListsScreen

/** Name of the navigation argument that carries the id of the list being shown. */
const val LIST_ID_ARG = "listId"

private const val ROUTE_LISTS = "lists"
private const val ROUTE_LIST = "list/{$LIST_ID_ARG}"
private const val ROUTE_CATEGORIES = "categories"

@Composable
fun AppNavHost(listToOpen: Long? = null, onListOpened: () -> Unit = {}) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ROUTE_LISTS) {
        composable(ROUTE_LISTS) {
            ListsScreen(
                onOpenList = { id -> navController.navigate("list/$id") },
                onOpenCategories = { navController.navigate(ROUTE_CATEGORIES) },
            )
        }
        composable(
            route = ROUTE_LIST,
            arguments = listOf(navArgument(LIST_ID_ARG) { type = NavType.LongType }),
        ) {
            DetailScreen(onBack = { navController.navigateUp() })
        }
        composable(ROUTE_CATEGORIES) {
            CategoriesScreen(onBack = { navController.navigateUp() })
        }
    }
    // Below NavHost, so the graph is set by the time this runs.
    LaunchedEffect(listToOpen) {
        if (listToOpen != null) {
            navController.navigate("list/$listToOpen") { popUpTo(ROUTE_LISTS) }
            onListOpened()
        }
    }
}
