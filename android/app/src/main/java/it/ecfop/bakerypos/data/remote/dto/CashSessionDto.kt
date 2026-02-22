package it.ecfop.bakerypos.data.remote.dto

data class CashSessionOpenDto(
    val opening_amount_cents: Int
)

data class CashSessionCloseDto(
    val closing_amount_cents: Int
)

data class CashSessionDto(
    val id: Int,
    val opened_at: String,
    val closed_at: String?,
    val opening_amount_cents: Int,
    val closing_amount_cents: Int?,
    val expected_amount_cents: Int?,
    val difference_cents: Int?,
    val active: Boolean
)
