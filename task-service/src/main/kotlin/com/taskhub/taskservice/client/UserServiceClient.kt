package com.taskhub.taskservice.client

import com.taskhub.taskservice.exception.UserServiceUnavailableException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestTemplate

/**
 * This is the whole "microservices" part of the assignment: before we let a
 * task be created, we ask User Service whether the assignee actually exists.
 *
 * Two different failure modes are handled differently on purpose:
 *  - User Service responds with 404          -> that user id just doesn't exist (userExists = false)
 *  - User Service can't be reached at all    -> the dependency itself is down (throw, don't guess)
 * Silently treating "service is down" the same as "user not found" would be
 * misleading - the fix for those two problems is completely different.
 */
@Component
class UserServiceClient(
    private val restTemplate: RestTemplate,
    @Value("\${user-service.base-url}") private val userServiceBaseUrl: String
) {

    fun userExists(userId: Long): Boolean {
        return try {
            restTemplate.getForEntity("$userServiceBaseUrl/users/$userId", String::class.java)
            true
        } catch (ex: HttpClientErrorException.NotFound) {
            false
        } catch (ex: ResourceAccessException) {
            // connection refused / timeout - User Service is unreachable, not just missing this user
            throw UserServiceUnavailableException(ex)
        }
    }
}
