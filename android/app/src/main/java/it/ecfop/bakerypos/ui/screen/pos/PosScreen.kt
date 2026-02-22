package it.ecfop.bakerypos.ui.screen.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.ecfop.bakerypos.domain.model.PaymentMethod
import it.ecfop.bakerypos.domain.model.Product
import it.ecfop.bakerypos.util.formatCents

@Composable
fun PosScreen(
    viewModel: PosViewModel,
    operatorId: Int
) {
    val state by viewModel.uiState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "Totale: ${formatCents(state.totalGrossCents)} €",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    items(state.cartItems.size) { index ->
                        val item = state.cartItems[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.product.name)
                                Text(
                                    text = "${item.quantity} x ${formatCents(item.product.priceGrossCents)} €",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = { viewModel.removeCartItem(item.product.id) }) {
                                Text("X")
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = { viewModel.checkout(operatorId, PaymentMethod.CASH) }) {
                        Text("Contanti")
                    }
                    Button(onClick = { viewModel.checkout(operatorId, PaymentMethod.CARD) }) {
                        Text("Carta")
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
            ) {
                CategoryBar(
                    products = state.products,
                    onCategorySelected = {}
                )
                ProductGrid(
                    products = state.products,
                    onProductClick = { product ->
                        viewModel.addProductToCart(product)
                    }
                )
                FunctionBar(
                    onVoidReceipt = { viewModel.clearCart() }
                )
            }
        }
    }
}

@Composable
private fun CategoryBar(
    products: List<Product>,
    onCategorySelected: (Int?) -> Unit
) {
    val categories = products.map { it.category }.distinctBy { it.id }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = { onCategorySelected(null) }) {
            Text("Tutti")
        }
        categories.forEach { category ->
            OutlinedButton(onClick = { onCategorySelected(category.id) }) {
                Text(category.name)
            }
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    onProductClick: (Product) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(products.size) { index ->
            val product = products[index]
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onProductClick(product) }
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = product.name)
                    Text(
                        text = "${formatCents(product.priceGrossCents)} €",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FunctionBar(
    onVoidReceipt: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = onVoidReceipt) {
            Text("Annulla scontrino")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = {}) {
            Text("Sospendi")
        }
        Button(onClick = {}) {
            Text("Apri cassetto")
        }
        Button(onClick = {}) {
            Text("Stampa ultimo")
        }
    }
}
