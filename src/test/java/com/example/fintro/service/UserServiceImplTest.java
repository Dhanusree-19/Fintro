package com.example.fintro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.fintro.model.User;
import com.example.fintro.repository.UserRepository;
import com.example.fintro.service.UserServiceImpl.DuplicateEmailException;
import com.example.fintro.service.UserServiceImpl.UserNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerUser_encodesPasswordAndReturnsSavedUser() {
        // Arrange
        User user = user("Ada Lovelace", "ada@example.com", "plain-password");
        when(user.getName()).thenReturn("Ada Lovelace");
        when(user.getEmail()).thenReturn("ada@example.com");
        when(user.getPassword()).thenReturn("plain-password");
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(userRepository.save(user)).thenReturn(user);

        // Act
        User result = userService.registerUser(user);

        // Assert
        assertSame(user, result);
        verify(user).setPassword("encoded-password");
        verify(userRepository).existsByEmail("ada@example.com");
        verify(passwordEncoder).encode("plain-password");
        verify(userRepository).save(user);
    }

    @Test
    void registerUser_withDuplicateEmailThrowsDuplicateEmailException() {
        // Arrange
        User user = user("Ada Lovelace", "ada@example.com", "plain-password");
        when(user.getName()).thenReturn("Ada Lovelace");
        when(user.getEmail()).thenReturn("ada@example.com");
        when(user.getPassword()).thenReturn("plain-password");
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        // Act
        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.registerUser(user));

        // Assert
        assertEquals("A user with email 'ada@example.com' already exists", exception.getMessage());
        verify(userRepository).existsByEmail("ada@example.com");
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void getUserById_whenUserExistsReturnsUser() {
        // Arrange
        User expected = user("Ada Lovelace", "ada@example.com", "encoded-password");
        when(userRepository.findById(7L)).thenReturn(Optional.of(expected));

        // Act
        User result = userService.getUserById(7L);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(7L);
    }

    @Test
    void getUserById_whenUserDoesNotExistThrowsUserNotFoundException() {
        // Arrange
        when(userRepository.findById(404L)).thenReturn(Optional.empty());

        // Act
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(404L));

        // Assert
        assertEquals("User not found with id: 404", exception.getMessage());
        verify(userRepository).findById(404L);
    }

    @Test
    void getUserByEmail_whenUserExistsReturnsUser() {
        // Arrange
        User expected = user("Ada Lovelace", "ada@example.com", "encoded-password");
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(expected));

        // Act
        User result = userService.getUserByEmail("ada@example.com");

        // Assert
        assertSame(expected, result);
        verify(userRepository).findByEmail("ada@example.com");
    }

    @Test
    void getUserByEmail_whenUserDoesNotExistThrowsUserNotFoundException() {
        // Arrange
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        // Act
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserByEmail("missing@example.com"));

        // Assert
        assertEquals("User not found with email: missing@example.com", exception.getMessage());
        verify(userRepository).findByEmail("missing@example.com");
    }

    @Test
    void registerUser_withBlankNameThrowsIllegalArgumentException() {
        // Arrange
        User user = user("  ", "ada@example.com", "plain-password");
        when(user.getName()).thenReturn("  ");

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(user));

        // Assert
        assertEquals("name must not be blank", exception.getMessage());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    private static User user(String name, String email, String password) {
        return org.mockito.Mockito.mock(User.class);
    }
}




