package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.Simulation
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class SimulateFixedAmortizationLoanUseCase {
    fun perform(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int
    ): Simulation {
        val fixedAmortization = principal.div(termInMonths.toBigDecimal())

        return simulateFixedAmortizationLoan(
            principal = principal,
            monthlyRate = monthlyRate,
            fixedAmortization = fixedAmortization,
            termInMonths = termInMonths
        )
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
            installments = installments
        )
    }
}
