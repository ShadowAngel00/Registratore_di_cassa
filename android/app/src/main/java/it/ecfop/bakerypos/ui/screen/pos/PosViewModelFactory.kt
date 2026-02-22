package it.ecfop.bakerypos.ui.screen.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import it.ecfop.bakerypos.data.repository.ProductsRepository
import it.ecfop.bakerypos.data.repository.SalesRepository

class PosViewModelFactory(
    private val productsRepository: ProductsRepository,
    private val salesRepository: SalesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PosViewModel::class.java)) {
            return PosViewModel(productsRepository, salesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
