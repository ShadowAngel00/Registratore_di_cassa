package it.ecfop.bakerypos.domain.model

data class CartItem(
    val product: Product,
    val quantity: Double
) {
    val lineTotalGrossCents: Int
        get() = (product.priceGrossCents * quantity).toInt()
}
