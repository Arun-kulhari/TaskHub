package com.taskhub.userservice.dto;

/**
 * What we send back to the client. Kept separate from the entity so the
 * internal JPA model is free to change without breaking the API contract.
 */
public class UserResponse {

    private final Long id;
    private final String name;
    private final String email;

    public UserResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
