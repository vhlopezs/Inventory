package com.example.inventory.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.inventory.account.ui.AccountScreen
import com.example.inventory.core.composables.SplashScreen
import com.example.inventory.create.ui.CreateScreen
import com.example.inventory.detail.ui.DetailScreen
import com.example.inventory.edit.ui.EditScreen
import com.example.inventory.home.ui.HomeScreen
import com.example.inventory.login.domain.usecase.ObserveAuthStateUseCase
import com.example.inventory.login.ui.LoginScreen
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@Composable
fun AppNavHost(
    observeAuthStateUseCase: ObserveAuthStateUseCase = koinInject()
) {
    val isUserLoggedIn by observeAuthStateUseCase().collectAsState(initial = null)
    val backStack = rememberNavBackStack(NavRoutes.Splash)

    LaunchedEffect(isUserLoggedIn) {
        when (isUserLoggedIn) {
            true -> {
                val current = backStack.lastOrNull()
                if (current == NavRoutes.Splash || current == NavRoutes.Login) {
                    backStack.clear()
                    backStack.add(NavRoutes.Home)
                }
            }

            false -> {
                if (backStack.lastOrNull() != NavRoutes.Splash) {
                    delay(500)
                }
                if (backStack.lastOrNull() != NavRoutes.Login) {
                    backStack.clear()
                    backStack.add(NavRoutes.Login)
                }
            }

            null -> Unit
        }
    }

    val currentRoute = backStack.lastOrNull() as? NavRoutes
    val showBottomBar = currentRoute == NavRoutes.Home || currentRoute == NavRoutes.Account

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                InventoryBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (currentRoute != targetRoute) {
                            backStack.clear()
                            backStack.add(targetRoute)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<NavRoutes.Splash> {
                    SplashScreen()
                }

                entry<NavRoutes.Login> {
                    LoginScreen()
                }

                entry<NavRoutes.Home> {
                    HomeScreen(
                        navigateToCreateScreen = { backStack.add(NavRoutes.Create) },
                        navigateToDetailScreen = { productId ->
                            backStack.add(NavRoutes.Detail(productId = productId))
                        }
                    )
                }

                entry<NavRoutes.Account> {
                    AccountScreen()
                }

                entry<NavRoutes.Create> {
                    CreateScreen(
                        navigateToHome = { backStack.removeLastOrNull() }
                    )
                }

                entry<NavRoutes.Detail> { key ->
                    DetailScreen(
                        productId = key.productId,
                        navigateToEditScreen = { documentId ->
                            backStack.add(NavRoutes.Edit(documentId))
                        },
                        navigateToHome = { backStack.removeLastOrNull() }
                    )
                }

                entry<NavRoutes.Edit> { key ->
                    EditScreen(
                        productId = key.productId,
                        navigateToDetail = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}