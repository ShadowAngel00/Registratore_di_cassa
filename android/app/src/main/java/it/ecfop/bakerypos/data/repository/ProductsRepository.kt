package it.ecfop.bakerypos.data.repository

import it.ecfop.bakerypos.data.remote.BakeryApiService
import it.ecfop.bakerypos.data.remote.dto.ProductUnitDto
import it.ecfop.bakerypos.domain.model.Category
import it.ecfop.bakerypos.domain.model.Product
import it.ecfop.bakerypos.domain.model.ProductUnit

class ProductsRepository(
    private val api: BakeryApiService,
    private val tokenProvider: () -> String
) {
    suspend fun getProducts(): List<Product> {
        val token = tokenProvider()
        val dtos = api.getProducts("Bearer $token")
        return dtos.map { dto ->
            Product(
                id = dto.id,
                name = dto.name,
                code = dto.code,
                category = Category(dto.category.id, dto.category.name),
                unit = when (dto.unit_type) {
                    ProductUnitDto.unit -> ProductUnit.UNIT
                    ProductUnitDto.weight -> ProductUnit.WEIGHT
                },
                priceGrossCents = dto.price_gross_cents,
                vatRate = dto.vat_rate,
                active = dto.active
            )
        }
    }
}
