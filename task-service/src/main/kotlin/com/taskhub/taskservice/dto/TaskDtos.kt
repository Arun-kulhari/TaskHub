package com.taskhub.taskservice.dto

import com.taskhub.taskservice.entity.TaskStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant

// `@field:` targets the backing field explicitly - without it, Bean Validation
// (which inspects fields/getters at runtime) won't see annotations placed on
// a Kotlin data class's constructor parameters.
data class TaskRequest(
    @field:NotBlank(message = "title is required")
    val title: String = "",

    val description: String = "",

    @field:NotNull(message = "assignedUserId is required")
    val assignedUserId: Long? = null
)

data class StatusUpdateRequest(
    @field:NotNull(message = "status is required")
    val status: TaskStatus? = null
)

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val assignedUserId: Long
)

data class ErrorResponse(
    val timestamp: Instant = Instant.now(),
    val status: Int,
    val error: String,
    val messages: List<String>
)
