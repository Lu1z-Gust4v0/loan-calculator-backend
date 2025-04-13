package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import com.example.loan_calculator.domain.simulation.TermType.MONTHLY
import com.example.loan_calculator.domain.simulation.TermType.YEARLY
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode.HALF_EVEN

@Service
class SimulateLoanUseCase {
    fun perform(params: SimulationParams): Simulation {
        val (principal, interestRate, termType, term) = params

        val (termInMonths, monthlyInterestRate) = when (termType) {
            MONTHLY -> Pair(term, interestRate.div(BigDecimal(100)))
            YEARLY -> Pair(
                term * YEARLY.termInMonths,
                interestRate.div(BigDecimal(100)).div(YEARLY.termInMonths.toBigDecimal())
            )
        }

        val monthlyInstallmentAmount =
            calculateMonthlyInstallmentAmount(principal, monthlyInterestRate, termInMonths)


        return calculateSimulation(principal, monthlyInterestRate, monthlyInstallmentAmount, termInMonths)
    }

    private fun calculateMonthlyInstallmentAmount(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        termInMonths: Int,
    ): BigDecimal {
        val interestPlusOnePowerPeriod = (BigDecimal.ONE + monthlyRate).pow(termInMonths)
        val numerator = monthlyRate * interestPlusOnePowerPeriod
        val denominator = (interestPlusOnePowerPeriod - BigDecimal.ONE)

        return (principal * (numerator / denominator)).setScale(4, HALF_EVEN)
    }

    private fun calculateSimulation(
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
                val interestAmount = (currentPrincipal * monthlyRate).setScale(4, HALF_EVEN)
                val principalDeduction = (monthlyPayment - interestAmount).setScale(4, HALF_EVEN)

                currentPrincipal = (currentPrincipal - principalDeduction).setScale(4, HALF_EVEN)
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
            installments = installments
        )
    }
}