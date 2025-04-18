package com.example.loan_calculator.adapters.inbound.controllers.simulation.requests

import com.example.loan_calculator.domain.simulation.LoanType
import com.example.loan_calculator.domain.simulation.SimulationParams
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.math.BigDecimal

const val ONE_HUNDRED_YEARS_IN_MONTHS: Long = 1200
const val ONE_MONTH: Long = 1

data class SimulateLoanRequest(
    val principal: BigDecimal,
    val yearlyInterestRate: BigDecimal,
    @field:Min(ONE_MONTH, message = "Term should be at least one month")
    @field:Max(ONE_HUNDRED_YEARS_IN_MONTHS, message = "Term should be at most 100 years")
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