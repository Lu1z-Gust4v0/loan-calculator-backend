package com.example.loan_calculator.adapters.inbound.controllers.exception

import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class ControllerExceptionHandler : ResponseEntityExceptionHandler() {
    override fun handleExceptionInternal(
        ex: Exception,
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any>? {
        val detail = "$statusCode, req=$request body=$body"

        if (statusCode.is4xxClientError) {
            logger.warn(errorMessage(ex, detail))
            return ResponseEntity(ErrorResponse(ex.localizedMessage), statusCode)
        }

        logError(ex, detail = detail)
        return ResponseEntity(ErrorResponse(), HttpStatus.INTERNAL_SERVER_ERROR)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    fun onConstraintValidationException(
        ex: ConstraintViolationException,
    ): ErrorResponse {
        val errors = ex.constraintViolations.map {
            ErrorDetailResponse(
                error = "Invalid property!",
                message = it.message,
                detail = it.propertyPath.toString()
            )
        }

        return ErrorResponse("Bad request!", errors)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    fun handleIllegalArgumentException(exception: IllegalArgumentException): ErrorResponse {
        logger.warn(errorMessage(exception))
        return ErrorResponse(exception.localizedMessage)
    }

    @ExceptionHandler(IllegalStateException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    fun handleIllegalStateException(exception: IllegalStateException): ErrorResponse {
        logger.warn(errorMessage(exception))
        return ErrorResponse(exception.localizedMessage)
    }

    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ResponseBody
    fun handleUnknownEx(exception: Exception): ErrorResponse {
        logError(exception)
        return ErrorResponse()
    }

    private fun logError(ex: Exception, detail: String? = null) {
        logger.error(errorMessage(ex, detail), ex)
    }

    private fun errorMessage(ex: Exception, detail: String? = null) =
        "[ADVICE][${ex.javaClass.simpleName}] Error with message: ${ex.message} ; detail: $detail"
}