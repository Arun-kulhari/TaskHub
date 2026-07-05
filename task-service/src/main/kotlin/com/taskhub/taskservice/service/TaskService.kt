package com.taskhub.taskservice.service

import com.taskhub.taskservice.client.UserServiceClient
import com.taskhub.taskservice.dto.TaskRequest
import com.taskhub.taskservice.entity.Task
import com.taskhub.taskservice.entity.TaskStatus
import com.taskhub.taskservice.exception.InvalidUserException
import com.taskhub.taskservice.exception.TaskNotFoundException
import com.taskhub.taskservice.repository.TaskRepository
import org.springframework.stereotype.Service

@Service
class TaskService(
    private val taskRepository: TaskRepository,
    private val userServiceClient: UserServiceClient
) {

    fun createTask(request: TaskRequest): Task {
        val userId = request.assignedUserId!! // already guaranteed non-null by @Valid at this point

        // Validate against User Service BEFORE touching our own database.
        if (!userServiceClient.userExists(userId)) {
            throw InvalidUserException(userId)
        }

        val task = Task(
            title = request.title,
            description = request.description,
            status = TaskStatus.TODO,
            assignedUserId = userId
        )
        return taskRepository.save(task)
    }

    fun getAllTasks(assignedUserId: Long?): List<Task> {
        return if (assignedUserId != null) {
            taskRepository.findByAssignedUserId(assignedUserId)
        } else {
            taskRepository.findAll()
        }
    }

    fun updateStatus(id: Long, status: TaskStatus): Task {
        val task = taskRepository.findById(id).orElseThrow { TaskNotFoundException(id) }
        task.status = status
        return taskRepository.save(task)
    }

    fun deleteTask(id: Long) {
        if (!taskRepository.existsById(id)) {
            throw TaskNotFoundException(id)
        }
        taskRepository.deleteById(id)
    }
}
