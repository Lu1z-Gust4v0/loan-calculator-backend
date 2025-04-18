package com.example.loan_calculator.adapters.inbound.controllers.simulation.requests

import com.example.loan_calculator.domain.simulation.LoanType
import com.example.loan_calculator.domain.simulation.SimulationParams
import java.math.BigDecimal

data class SimulateLoanRequest(
    val principal: BigDecimal,
    val yearlyInterestRate: BigDecimal,
    val termInMonths: Int,
    val loanType: LoanType
) {
    fun toDomain() = SimulationParams(
        principal = principal.setScale(4),
        yearlyInterestRate = yearlyInterestRate.setScale(4),
        termInMonths = termInMonths,
        loanType = loanType
    )
}