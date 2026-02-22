package it.ecfop.bakerypos.data.repository

import it.ecfop.bakerypos.data.remote.BakeryApiService
import it.ecfop.bakerypos.data.remote.dto.CashSessionCloseDto
import it.ecfop.bakerypos.data.remote.dto.CashSessionDto
import it.ecfop.bakerypos.data.remote.dto.CashSessionOpenDto
import it.ecfop.bakerypos.data.remote.dto.PaymentCreateDto
import it.ecfop.bakerypos.data.remote.dto.PaymentMethodDto
import it.ecfop.bakerypos.data.remote.dto.ReceiptCreateDto
import it.ecfop.bakerypos.data.remote.dto.ReceiptDto
import it.ecfop.bakerypos.data.remote.dto.ReceiptItemCreateDto
import it.ecfop.bakerypos.domain.model.CashSession
import it.ecfop.bakerypos.domain.model.CartItem
import it.ecfop.bakerypos.domain.model.PaymentMethod

class SalesRepository(
    private val api: BakeryApiService,
    private val tokenProvider: () -> String
) {
    suspend fun openCashSession(openingAmountCents: Int): CashSession {
        val token = tokenProvider()
        val dto = api.openCashSession(
            authHeader = "Bearer $token",
            body = CashSessionOpenDto(opening_amount_cents = openingAmountCents)
        )
        return dto.toDomain()
    }

    suspend fun closeCashSession(sessionId: Int, closingAmountCents: Int): CashSession {
        val token = tokenProvider()
        val dto = api.closeCashSession(
            authHeader = "Bearer $token",
            sessionId = sessionId,
            body = CashSessionCloseDto(closing_amount_cents = closingAmountCents)
        )
        return dto.toDomain()
    }

    suspend fun createReceipt(
        sessionId: Int,
        operatorId: Int,
        items: List<CartItem>,
        paymentMethod: PaymentMethod
    ): ReceiptDto {
        val token = tokenProvider()
        val totalGross = items.sumOf { it.lineTotalGrossCents }
        val itemsDto = items.map {
            ReceiptItemCreateDto(
                product_id = it.product.id,
                quantity = it.quantity,
                unit_price_gross_cents = it.product.priceGrossCents,
                discount_gross_cents = 0,
                vat_rate = it.product.vatRate
            )
        }
        val paymentsDto = listOf(
            PaymentCreateDto(
                method = when (paymentMethod) {
                    PaymentMethod.CASH -> PaymentMethodDto.cash
                    PaymentMethod.CARD -> PaymentMethodDto.card
                },
                amount_cents = totalGross
            )
        )
        val body = ReceiptCreateDto(
            cash_session_id = sessionId,
            operator_id = operatorId,
            table_label = null,
            eat_in = false,
            items = itemsDto,
            payments = paymentsDto
        )
        return api.createReceipt(
            authHeader = "Bearer $token",
            body = body
        )
    }
}

private fun CashSessionDto.toDomain(): CashSession {
    return CashSession(
        id = id,
        openingAmountCents = opening_amount_cents,
        active = active
    )
}
