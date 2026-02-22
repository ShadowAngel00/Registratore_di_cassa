package it.ecfop.bakerypos.domain.model

data class CashSession(
    val id: Int,
    val openingAmountCents: Int,
    val active: Boolean
)
