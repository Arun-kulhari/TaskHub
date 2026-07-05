package com.taskhub.taskservice.service

import com.taskhub.taskservice.client.UserServiceClient
import com.taskhub.taskservice.dto.TaskRequest
import com.taskhub.taskservice.entity.Task
import com.taskhub.taskservice.entity.TaskStatus
import com.taskhub.taskservice.exception.InvalidUserException
import com.taskhub.taskservice.exception.TaskNotFoundException
import com.taskhub.taskservice.repository.TaskRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.any
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class TaskServiceTest {

    @Mock
    lateinit var taskRepository: TaskRepository

    @Mock
    lateinit var userServiceClient: UserServiceClient

    @Test
    fun `createTask throws when assigned user does not exist`() {
        val service = TaskService(taskRepository, userServiceClient)
        `when`(userServiceClient.userExists(99L)).thenReturn(false)

        val request = TaskRequest(title = "Test task", description = "desc", assignedUserId = 99L)

        assertThrows(InvalidUserException::class.java) {
            service.createTask(request)
        }
    }

    @Test
    fun `createTask saves task when assigned user exists`() {
        val service = TaskService(taskRepository, userServiceClient)
        `when`(userServiceClient.userExists(1L)).thenReturn(true)
        `when`(taskRepository.save(any(Task::class.java))).thenAnswer { it.arguments[0] }

        val request = TaskRequest(title = "Test task", description = "desc", assignedUserId = 1L)
        val result = service.createTask(request)

        assertEquals("Test task", result.title)
        assertEquals(TaskStatus.TODO, result.status)
    }

    @Test
    fun `updateStatus throws when task not found`() {
        val service = TaskService(taskRepository, userServiceClient)
        `when`(taskRepository.findById(5L)).thenReturn(Optional.empty())

        assertThrows(TaskNotFoundException::class.java) {
            service.updateStatus(5L, TaskStatus.DONE)
        }
    }
}
