package com.example.loan_calculator.adapters.inbound.controllers.simulation

import com.example.loan_calculator.adapters.inbound.controllers.simulation.requests.SimulateLoanRequest
import com.example.loan_calculator.adapters.inbound.controllers.simulation.responses.SimulateLoanResponse
import com.example.loan_calculator.application.usecases.simulation.SimulateLoanUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/v1")
class SimulationController(
    private val simulateLoanUseCase: SimulateLoanUseCase
) {
    @PostMapping("/simulate")
    fun simulateLoan(@RequestBody request: SimulateLoanRequest): ResponseEntity<SimulateLoanResponse> {
        val simulation = simulateLoanUseCase.perform(request.toDomain())

        return ResponseEntity(
            SimulateLoanResponse(simulation),
            HttpStatus.OK
        )
    }
}