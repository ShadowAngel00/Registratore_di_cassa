package it.ecfop.bakerypos.util

import java.text.NumberFormat
import java.util.Locale

fun formatCents(cents: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.ITALY)
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(cents.toDouble() / 100.0)
}
