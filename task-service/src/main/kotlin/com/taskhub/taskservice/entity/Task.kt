package com.taskhub.taskservice.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

enum class TaskStatus {
    TODO, IN_PROGRESS, DONE
}

// The kotlin-jpa compiler plugin (see pom.xml) generates the no-arg
// constructor Hibernate needs, so we don't have to write one by hand.
@Entity
class Task(
    var title: String,
    var description: String,

    @Enumerated(EnumType.STRING)
    var status: TaskStatus,

    // Just an id, not a foreign key - this is a different database
    // to user-service's, so there's nothing here for JPA to enforce.
    var assignedUserId: Long
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
