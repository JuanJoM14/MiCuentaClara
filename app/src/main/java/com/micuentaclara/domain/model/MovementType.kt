package com.micuentaclara.domain.model

enum class MovementType {
    EXPENSE,
    INCOME,
    LOAN_GIVEN,
    LOAN_PAYMENT_RECEIVED,
    ADJUSTMENT,
    TRANSFER
}

fun MovementType.displayNameEs(): String {
    return when (this) {
        MovementType.EXPENSE -> "Gasto"
        MovementType.INCOME -> "Ingreso"
        MovementType.LOAN_GIVEN -> "Préstamo entregado"
        MovementType.LOAN_PAYMENT_RECEIVED -> "Pago recibido"
        MovementType.ADJUSTMENT -> "Ajuste"
        MovementType.TRANSFER -> "Transferencia"
    }
}
