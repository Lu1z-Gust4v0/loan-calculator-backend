package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode.HALF_EVEN

@Service
class SimulateFixedRateLoanUseCase {
    fun perform(
        params: SimulationParams
    ): Simulation {
        val (principal, yearlyInterestRate, termInMonths) = params

        val monthlyRate = yearlyInterestRate.div(BigDecimal(12)).div(BigDecimal(100))

        val monthlyInstallmentAmount =
            calculateFixedRateLoanInstallment(principal, monthlyRate, termInMonths)

        return calculateFixedLoanSimulation(
            principal,
            monthlyRate,
            monthlyInstallmentAmount,
            termInMonths
        ).copy(params = params)
    }

    private fun calculateFixedRateLoanInstallment(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ): BigDecimal {
        val interestPlusOnePowerPeriod = (BigDecimal.ONE + monthlyRate).pow(termInMonths)
        val numerator = monthlyRate * interestPlusOnePowerPeriod
        val denominator = (interestPlusOnePowerPeriod - BigDecimal.ONE)

        return principal * (numerator / denominator)
    }

    private fun calculateFixedLoanSimulation(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        monthlyPayment: BigDecimal,
        termInMonths: Int,
    ): Simulation {
        val totalPaymentAmount = monthlyPayment.times(termInMonths.toBigDecimal()).setScale(4, HALF_EVEN)
        var totalInterestAmount = BigDecimal.ZERO
        val installments = buildList {
            var currentPrincipal = principal
            for (index in 1..termInMonths) {
                val interestAmount = currentPrincipal * monthlyRate
                val principalDeduction = monthlyPayment - interestAmount

                currentPrincipal -= principalDeduction
                totalInterestAmount += interestAmount

                add(
                    Installment(
                        index = index,
                        paymentAmount = monthlyPayment,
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