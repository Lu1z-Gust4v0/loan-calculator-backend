package com.example.loan_calculator.domain.simulation

import java.math.BigDecimal


data class SimulationParams(
    val principal: BigDecimal,
    val yearlyInterestRate: BigDecimal,
    val termInMonths: Int,
    val loanType: LoanType
)