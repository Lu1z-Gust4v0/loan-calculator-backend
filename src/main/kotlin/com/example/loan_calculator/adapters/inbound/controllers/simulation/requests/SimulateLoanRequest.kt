package com.example.loan_calculator.adapters.inbound.controllers.simulation.requests

import com.example.loan_calculator.domain.simulation.SimulationParams

data class SimulateLoanRequest(
    val number1: Int,
    val number2: Int
) {
    fun toDomain() = SimulationParams(
        number1 = number1,
        number2 = number2
    )
}