package com.example.loan_calculator.domain.simulation

import java.math.BigDecimal

data class Simulation(
    val totalPaymentAmount: BigDecimal,
    val installments: List<Installment>
)