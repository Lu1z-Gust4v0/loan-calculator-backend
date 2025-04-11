package com.example.loan_calculator.application.usecases.simulation

import com.example.loan_calculator.domain.simulation.Installment
import com.example.loan_calculator.domain.simulation.PeriodType.MONTHLY
import com.example.loan_calculator.domain.simulation.PeriodType.YEARLY
import com.example.loan_calculator.domain.simulation.Simulation
import com.example.loan_calculator.domain.simulation.SimulationParams
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode.HALF_EVEN

@Service
class SimulateLoanUseCase {
    fun perform(params: SimulationParams): Simulation {
        val (principal, interestRate, periodType, timePeriod) = params

        val (periodInMonths, monthlyInterestRate) = when (periodType) {
            MONTHLY -> Pair(timePeriod, interestRate)
            YEARLY -> Pair(
                timePeriod * YEARLY.periodInMonths,
                interestRate / YEARLY.periodInMonths.toBigDecimal()
            )
        }

        val monthlyInstallmentAmount =
            calculateMonthlyInstallmentAmount(principal, monthlyInterestRate, periodInMonths)

        val installments =
            calculateInstallments(principal, monthlyInterestRate, monthlyInstallmentAmount, periodInMonths)

        return Simulation(
            totalPaymentAmount = (monthlyInstallmentAmount * periodInMonths.toBigDecimal()).setScale(4, HALF_EVEN),
            installments = installments
        )
    }

    private fun calculateMonthlyInstallmentAmount(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        periodInMonths: Int,
    ): BigDecimal {
        val interestPlusOnePowerPeriod = (BigDecimal.ONE + monthlyRate).pow(periodInMonths)
        val numerator = monthlyRate * interestPlusOnePowerPeriod
        val denominator = interestPlusOnePowerPeriod - BigDecimal.ONE

        return (principal * (numerator / denominator)).setScale(4, HALF_EVEN)
    }

    private fun calculateInstallments(
        principal: BigDecimal,
        monthlyRate: BigDecimal,
        monthlyPayment: BigDecimal,
        periodInMonths: Int,
    ): List<Installment> {
        return buildList {
            var currentPrincipal = principal
            for (index in 1..periodInMonths) {
                val interestAmount = (currentPrincipal * monthlyRate).setScale(4, HALF_EVEN)
                val principalDeduction = (monthlyPayment - interestAmount).setScale(4, HALF_EVEN)

                currentPrincipal = (currentPrincipal - principalDeduction).setScale(4, HALF_EVEN)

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
    }
}