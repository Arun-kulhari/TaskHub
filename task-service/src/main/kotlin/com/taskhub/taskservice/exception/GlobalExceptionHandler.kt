package com.taskhub.taskservice.exception

import com.taskhub.taskservice.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val messages = ex.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }
        val body = ErrorResponse(status = HttpStatus.BAD_REQUEST.value(), error = "Validation failed", messages = messages)
        return ResponseEntity.badRequest().body(body)
    }

    @ExceptionHandler(TaskNotFoundException::class)
    fun handleTaskNotFound(ex: TaskNotFoundException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(status = HttpStatus.NOT_FOUND.value(), error = "Not Found", messages = listOf(ex.message ?: ""))
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body)
    }

    @ExceptionHandler(InvalidUserException::class)
    fun handleInvalidUser(ex: InvalidUserException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(status = HttpStatus.BAD_REQUEST.value(), error = "Bad Request", messages = listOf(ex.message ?: ""))
        return ResponseEntity.badRequest().body(body)
    }

    @ExceptionHandler(UserServiceUnavailableException::class)
    fun handleUserServiceDown(ex: UserServiceUnavailableException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(status = HttpStatus.SERVICE_UNAVAILABLE.value(), error = "Service Unavailable", messages = listOf(ex.message ?: ""))
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body)
    }
}
