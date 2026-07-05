package com.taskhub.taskservice.controller

import com.taskhub.taskservice.dto.StatusUpdateRequest
import com.taskhub.taskservice.dto.TaskRequest
import com.taskhub.taskservice.dto.TaskResponse
import com.taskhub.taskservice.entity.Task
import com.taskhub.taskservice.service.TaskService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "*")
class TaskController(private val taskService: TaskService) {

    @PostMapping
    fun createTask(@Valid @RequestBody request: TaskRequest): ResponseEntity<TaskResponse> {
        val created = taskService.createTask(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toResponse())
    }

    @GetMapping
    fun getTasks(@RequestParam(required = false) assignedUserId: Long?): List<TaskResponse> {
        return taskService.getAllTasks(assignedUserId).map { it.toResponse() }
    }

    @PutMapping("/{id}/status")
    fun updateStatus(@PathVariable id: Long, @Valid @RequestBody request: StatusUpdateRequest): TaskResponse {
        return taskService.updateStatus(id, request.status!!).toResponse()
    }

    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long): ResponseEntity<Void> {
        taskService.deleteTask(id)
        return ResponseEntity.noContent().build()
    }

    private fun Task.toResponse() = TaskResponse(
        id = this.id!!,
        title = this.title,
        description = this.description,
        status = this.status,
        assignedUserId = this.assignedUserId
    )
}
