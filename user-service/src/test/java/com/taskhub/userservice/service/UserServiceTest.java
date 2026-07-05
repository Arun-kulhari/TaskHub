package com.taskhub.userservice.service;

import com.taskhub.userservice.dto.UserRequest;
import com.taskhub.userservice.entity.User;
import com.taskhub.userservice.exception.UserNotFoundException;
import com.taskhub.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_savesAndReturnsUser() {
        UserRequest request = new UserRequest();
        request.setName("Arun");
        request.setEmail("arun@example.com");

        when(userRepository.findByEmail("arun@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(request);

        assertEquals("Arun", result.getName());
        assertEquals("arun@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateEmail_throwsIllegalArgument() {
        UserRequest request = new UserRequest();
        request.setName("Arun");
        request.setEmail("arun@example.com");

        when(userRepository.findByEmail("arun@example.com"))
                .thenReturn(Optional.of(new User("Existing User", "arun@example.com")));

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(request));
    }

    @Test
    void getUserById_unknownId_throwsUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
    }
}
