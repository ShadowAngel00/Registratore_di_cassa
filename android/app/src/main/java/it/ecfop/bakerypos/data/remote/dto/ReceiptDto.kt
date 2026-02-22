package it.ecfop.bakerypos.data.remote.dto

enum class PaymentMethodDto {
    cash, card
}

data class ReceiptItemCreateDto(
    val product_id: Int,
    val quantity: Double,
    val unit_price_gross_cents: Int,
    val discount_gross_cents: Int,
    val vat_rate: Double
)

data class PaymentCreateDto(
    val method: PaymentMethodDto,
    val amount_cents: Int
)

data class ReceiptCreateDto(
    val cash_session_id: Int,
    val operator_id: Int,
    val table_label: String?,
    val eat_in: Boolean,
    val items: List<ReceiptItemCreateDto>,
    val payments: List<PaymentCreateDto>
)

data class ReceiptItemDto(
    val id: Int,
    val product_id: Int,
    val quantity: Double,
    val unit_price_gross_cents: Int,
    val discount_gross_cents: Int,
    val total_net_cents: Int,
    val total_tax_cents: Int,
    val total_gross_cents: Int
)

data class PaymentDto(
    val id: Int,
    val method: PaymentMethodDto,
    val amount_cents: Int
)

data class ReceiptDto(
    val id: Int,
    val cash_session_id: Int,
    val number: Int,
    val created_at: String,
    val operator_id: Int,
    val total_net_cents: Int,
    val total_tax_cents: Int,
    val total_gross_cents: Int,
    val table_label: String?,
    val eat_in: Boolean,
    val items: List<ReceiptItemDto>,
    val payments: List<PaymentDto>
)
