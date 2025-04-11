package com.example.loan_calculator.adapters.inbound.controllers.simulation.requests

import com.example.loan_calculator.domain.simulation.PeriodType
import com.example.loan_calculator.domain.simulation.SimulationParams
import java.math.BigDecimal

data class SimulateLoanRequest(
    val principal: BigDecimal,
    val interestRate: BigDecimal,
    val timePeriod: Int,
    val periodType: PeriodType,
) {
    fun toDomain() = SimulationParams(
        principal = principal,
        interestRate = interestRate,
        periodType = periodType,
        timePeriod = timePeriod,
    )
}