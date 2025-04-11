package com.example.loan_calculator.domain.simulation

import java.math.BigDecimal


data class SimulationParams(
    val principal: BigDecimal,
    val interestRate: BigDecimal,
    val periodType: PeriodType,
    val timePeriod: Int,
)