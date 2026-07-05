package com.taskhub.taskservice.exception

class TaskNotFoundException(id: Long) : RuntimeException("Task with id $id not found")

// "The user id you gave me doesn't exist" - a 400, the caller's mistake.
class InvalidUserException(userId: Long) : RuntimeException("User with id $userId does not exist")

// "I couldn't even reach User Service" - a 503, not the caller's fault.
// Kept distinct from InvalidUserException on purpose: one means "bad input",
// the other means "a dependency is down", and callers should react differently.
class UserServiceUnavailableException(cause: Throwable) :
    RuntimeException("User service is unreachable, please try again later", cause)
