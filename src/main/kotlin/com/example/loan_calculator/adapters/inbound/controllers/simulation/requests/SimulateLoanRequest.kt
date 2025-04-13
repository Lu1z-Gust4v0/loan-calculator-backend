package com.example.loan_calculator.adapters.inbound.controllers.simulation.requests

import com.example.loan_calculator.domain.simulation.SimulationParams
import com.example.loan_calculator.domain.simulation.TermType
import java.math.BigDecimal

data class SimulateLoanRequest(
    val principal: BigDecimal,
    val interestRate: BigDecimal,
    val term: Int,
    val termType: TermType,
) {
    fun toDomain() = SimulationParams(
        principal = principal.setScale(4),
        interestRate = interestRate.setScale(4),
        termType = termType,
        term = term,
    )
}