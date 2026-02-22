package it.ecfop.bakerypos.domain.model

enum class PaymentMethod {
    CASH, CARD
}

data class Payment(
    val method: PaymentMethod,
    val amountCents: Int
)
