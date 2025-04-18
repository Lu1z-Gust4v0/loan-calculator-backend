package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class SimulateFixedAmortizationLoanUseCase {
    fun perform(
        params: SimulationParams
    ): Simulation {
        val (principal, yearlyInterestRate, termInMonths) = params

        val monthlyRate = yearlyInterestRate.div(BigDecimal(12)).div(BigDecimal(100))

        val fixedAmortization = principal.div(termInMonths.toBigDecimal())

        return simulateFixedAmortizationLoan(
            principal = principal,
            monthlyRate = monthlyRate,
            fixedAmortization = fixedAmortization,
            termInMonths = termInMonths
        ).copy(params = params)
    }

    private fun simulateFixedAmortizationLoan(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        fixedAmortization: BigDecimal,
        termInMonths: Int,
    ): Simulation {
        var totalPaymentAmount = BigDecimal.ZERO
        var totalInterestAmount = BigDecimal.ZERO
        val installments = buildList {
            var currentPrincipal = principal
            for (index in 1..termInMonths) {
                val interestAmount = currentPrincipal * monthlyRate
                val monthlyPayment = fixedAmortization + interestAmount

                currentPrincipal -= fixedAmortization
                totalInterestAmount += interestAmount
                totalPaymentAmount += monthlyPayment

                add(
                    Installment(
                        index = index,
                        paymentAmount = monthlyPayment,
                        interestAmount = interestAmount,
                        principalDeduction = fixedAmortization,
                        principalBalance = currentPrincipal
                    )
                )
            }
        }
        return Simulation(
            totalPaymentAmount = totalPaymentAmount,
            totalInterestAmount = totalInterestAmount,
            installments = installments,
        )
    }
}
