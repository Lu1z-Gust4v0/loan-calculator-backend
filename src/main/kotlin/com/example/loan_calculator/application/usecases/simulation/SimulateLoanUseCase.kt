package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.LoanType.PRICE
import com.example.loan_calculator.domain.simulation.LoanType.SAC
import com.example.loan_calculator.domain.simulation.LoanType.SACRE
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service

@Service
class SimulateLoanUseCase(
    private val simulateFixedRateLoanUseCase: SimulateFixedRateLoanUseCase,
    private val simulateFixedAmortizationLoanUseCase: SimulateFixedAmortizationLoanUseCase,
    private val simulateIncreasingAmortizationLoanUseCase: SimulateIncreasingAmortizationLoanUseCase
) {
    fun perform(params: SimulationParams): Simulation {
        return when (params.loanType) {
            PRICE -> simulateFixedRateLoanUseCase.perform(params)
            SAC -> simulateFixedAmortizationLoanUseCase.perform(params)
            SACRE -> simulateIncreasingAmortizationLoanUseCase.perform(params)
        }
    }
}