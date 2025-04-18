package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.LoanType.PRICE
import com.example.loan_calculator.domain.simulation.LoanType.SAC
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class SimulateLoanUseCase(
    private val simulateFixedRateLoanUseCase: SimulateFixedRateLoanUseCase,
    private val simulateFixedAmortizationLoanUseCase: SimulateFixedAmortizationLoanUseCase
) {
    fun perform(params: SimulationParams): Simulation {
        val (principal, yearlyInterestRate, termInMonths, loanType) = params

        val monthlyInterestRate = yearlyInterestRate.div(BigDecimal(12)).div(BigDecimal(100))

        return when (loanType) {
            PRICE -> simulateFixedRateLoanUseCase.perform(
                principal = principal,
                monthlyRate = monthlyInterestRate,
                termInMonths = termInMonths
            )

            SAC -> simulateFixedAmortizationLoanUseCase.perform(
                principal = principal,
                monthlyRate = monthlyInterestRate,
                termInMonths = termInMonths
            )
        }

    }

}