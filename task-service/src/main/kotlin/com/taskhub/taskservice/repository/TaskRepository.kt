package com.taskhub.taskservice.repository

import com.taskhub.taskservice.entity.Task
import org.springframework.data.jpa.repository.JpaRepository

interface TaskRepository : JpaRepository<Task, Long> {
    fun findByAssignedUserId(assignedUserId: Long): List<Task>
}
