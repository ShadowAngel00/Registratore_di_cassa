package it.ecfop.bakerypos.ui.screen.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.ecfop.bakerypos.data.repository.ProductsRepository
import it.ecfop.bakerypos.data.repository.SalesRepository
import it.ecfop.bakerypos.domain.model.CartItem
import it.ecfop.bakerypos.domain.model.PaymentMethod
import it.ecfop.bakerypos.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PosUiState(
    val loading: Boolean = false,
    val products: List<Product> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val totalGrossCents: Int = 0,
    val activeSessionId: Int? = null,
    val error: String? = null
)

class PosViewModel(
    private val productsRepository: ProductsRepository,
    private val salesRepository: SalesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val products = productsRepository.getProducts()
                _uiState.update { it.copy(loading = false, products = products) }
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun openSession(openingAmountCents: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val session = salesRepository.openCashSession(openingAmountCents)
                _uiState.update { it.copy(loading = false, activeSessionId = session.id) }
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun addProductToCart(product: Product, quantity: Double = 1.0) {
        val current = _uiState.value
        val existing = current.cartItems.find { it.product.id == product.id }
        val newCart = if (existing != null) {
            current.cartItems.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
            }
        } else {
            current.cartItems + CartItem(product, quantity)
        }
        val total = newCart.sumOf { it.lineTotalGrossCents }
        _uiState.update { it.copy(cartItems = newCart, totalGrossCents = total) }
    }

    fun removeCartItem(productId: Int) {
        val newCart = _uiState.value.cartItems.filterNot { it.product.id == productId }
        val total = newCart.sumOf { it.lineTotalGrossCents }
        _uiState.update { it.copy(cartItems = newCart, totalGrossCents = total) }
    }

    fun clearCart() {
        _uiState.update { it.copy(cartItems = emptyList(), totalGrossCents = 0) }
    }

    fun checkout(operatorId: Int, paymentMethod: PaymentMethod) {
        val state = _uiState.value
        val sessionId = state.activeSessionId ?: return
        if (state.cartItems.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                salesRepository.createReceipt(
                    sessionId = sessionId,
                    operatorId = operatorId,
                    items = state.cartItems,
                    paymentMethod = paymentMethod
                )
                clearCart()
                _uiState.update { it.copy(loading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
