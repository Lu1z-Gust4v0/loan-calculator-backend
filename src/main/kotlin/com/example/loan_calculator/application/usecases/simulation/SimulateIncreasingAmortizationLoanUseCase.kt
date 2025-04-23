package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service
import java.math.BigDecimal


@Service
class SimulateIncreasingAmortizationLoanUseCase {
    fun perform(
        params: SimulationParams
    ): Simulation {
        val (principal, yearlyInterestRate, termInMonths) = params

        val monthlyRate = yearlyInterestRate.div(BigDecimal(12)).div(BigDecimal(100))

        return calculateIncreasingAmortizationLoan(principal, monthlyRate, termInMonths)
    }

    private fun calculateIncreasingAmortizationLoan(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ): Simulation {
        var totalPaymentAmount = BigDecimal.ZERO
        var totalInterestAmount = BigDecimal.ZERO
        var currentMonthlyPayment = BigDecimal.ZERO

        val installments = buildList {
            var currentPrincipal = principal
            for (index in 1..termInMonths) {
                if (index % 12 == 1) {
                    currentMonthlyPayment = calculateCurrentMonthlyPayment(
                        currentPrincipal,
                        monthlyRate,
                        termInMonths - index + 1
                    )
                }

                val interestAmount = currentPrincipal * monthlyRate
                val principalDeduction = currentMonthlyPayment - interestAmount
                val realDeduction =
                    if (principalDeduction < currentPrincipal) principalDeduction else currentPrincipal
                val realPaymentAmount =
                    if (principalDeduction < currentPrincipal) currentMonthlyPayment else currentPrincipal + interestAmount

                totalPaymentAmount += realPaymentAmount
                currentPrincipal -= realDeduction
                totalInterestAmount += interestAmount

                add(
                    Installment(
                        index = index,
                        paymentAmount = realPaymentAmount,
                        interestAmount = interestAmount,
                        principalDeduction = realDeduction,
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

    private fun calculateCurrentMonthlyPayment(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ) = principal.div(termInMonths.toBigDecimal()) + principal.times(monthlyRate)
}