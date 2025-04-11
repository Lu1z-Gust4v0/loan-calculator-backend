package com.example.loan_calculator.domain.simulation

import java.math.BigDecimal


data class Installment(
    val index: Int,
    val paymentAmount: BigDecimal,
    val interestAmount: BigDecimal,
    val principalDeduction: BigDecimal,
    val principalBalance: BigDecimal
)