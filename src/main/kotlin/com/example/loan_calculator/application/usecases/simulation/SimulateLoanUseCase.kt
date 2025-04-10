package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service

@Service
class SimulateLoanUseCase {
    fun perform(params: SimulationParams): Simulation {
        val result = params.number1 + params.number2

        return Simulation(result = result)
    }
}