package it.ecfop.bakerypos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import it.ecfop.bakerypos.ui.screen.login.LoginScreen
import it.ecfop.bakerypos.ui.screen.login.LoginViewModel
import it.ecfop.bakerypos.ui.screen.pos.PosScreen
import it.ecfop.bakerypos.ui.screen.pos.PosViewModel

enum class Screen {
    Login, Pos
}

@Composable
fun NavigationRoot(
    loginViewModel: LoginViewModel,
    posViewModel: PosViewModel
) {
    val currentScreen = remember { mutableStateOf(Screen.Login) }

    when (currentScreen.value) {
        Screen.Login -> LoginScreen(
            viewModel = loginViewModel,
            onLoggedIn = {
                posViewModel.openSession(0)
                posViewModel.loadProducts()
                currentScreen.value = Screen.Pos
            }
        )

        Screen.Pos -> PosScreen(
            viewModel = posViewModel,
            operatorId = 1
        )
    }
}
