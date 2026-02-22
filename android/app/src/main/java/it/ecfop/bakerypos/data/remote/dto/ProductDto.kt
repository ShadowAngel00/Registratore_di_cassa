package it.ecfop.bakerypos.data.remote.dto

data class CategoryDto(
    val id: Int,
    val name: String
)

enum class ProductUnitDto {
    unit, weight
}

data class ProductDto(
    val id: Int,
    val name: String,
    val code: String,
    val category: CategoryDto,
    val unit_type: ProductUnitDto,
    val price_gross_cents: Int,
    val vat_rate: Double,
    val active: Boolean
)
