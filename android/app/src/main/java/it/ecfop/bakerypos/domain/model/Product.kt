package it.ecfop.bakerypos.domain.model

enum class ProductUnit {
    UNIT, WEIGHT
}

data class Category(
    val id: Int,
    val name: String
)

data class Product(
    val id: Int,
    val name: String,
    val code: String,
    val category: Category,
    val unit: ProductUnit,
    val priceGrossCents: Int,
    val vatRate: Double,
    val active: Boolean
)
