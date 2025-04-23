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

    private fun calculateCurrentInstallment(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ): BigDecimal {
        val interestPlusOnePowerPeriod = (BigDecimal.ONE + monthlyRate).pow(termInMonths)
        val numerator = monthlyRate * interestPlusOnePowerPeriod
        val denominator = (interestPlusOnePowerPeriod - BigDecimal.ONE)

        return principal * (numerator / denominator)
    }

    private fun calculateIncreasingAmortizationLoan(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ): Simulation {
        var totalPaymentAmount = BigDecimal.ZERO
        var totalInterestAmount = BigDecimal.ZERO

        val installments = buildList {
            var currentPrincipal = principal
            var currentMonthlyPayment = calculateCurrentInstallment(
                principal,
                monthlyRate,
                termInMonths
            )
            for (index in 1..termInMonths) {
                if (index % 12 == 0 && index != termInMonths) {
                    currentMonthlyPayment = calculateCurrentInstallment(
                        currentPrincipal,
                        monthlyRate,
                        termInMonths - index
                    )
                }

                val interestAmount = currentPrincipal * monthlyRate
                val installmentAmount = currentMonthlyPayment + interestAmount
                val principalDeduction = currentMonthlyPayment - interestAmount

                currentPrincipal -= principalDeduction
                totalInterestAmount += interestAmount
                totalPaymentAmount += installmentAmount

                add(
                    Installment(
                        index = index,
                        paymentAmount = installmentAmount,
                        interestAmount = interestAmount,
                        principalDeduction = principalDeduction,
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