package it.ecfop.bakerypos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import it.ecfop.bakerypos.ui.navigation.NavigationRoot
import it.ecfop.bakerypos.ui.screen.login.LoginViewModel
import it.ecfop.bakerypos.ui.screen.pos.PosViewModel
import it.ecfop.bakerypos.ui.screen.pos.PosViewModelFactory
import it.ecfop.bakerypos.ui.theme.BakeryPosTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BakeryPosTheme {
                val loginViewModel: LoginViewModel = viewModel()
                val posViewModel: PosViewModel = viewModel(
                    factory = PosViewModelFactory(
                        ServiceLocator.productsRepository,
                        ServiceLocator.salesRepository
                    )
                )
                NavigationRoot(
                    loginViewModel = loginViewModel,
                    posViewModel = posViewModel
                )
            }
        }
    }
}
