package com.example.fintro.dto.response.user;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class UserResponseTest {

    @Test
    void storesAndExposesExpectedFields() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 30, 10, 15);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 12, 30, 11, 30);
        UserResponse response = new UserResponse(
                42L, "Ada Lovelace", "ada@example.com", createdAt, updatedAt);

        assertEquals(42L, response.id());
        assertEquals("Ada Lovelace", response.name());
        assertEquals("ada@example.com", response.email());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }

    @Test
    void recordComponentsContainNoPasswordOrRelationships() {
        String[] componentNames = Arrays.stream(UserResponse.class.getRecordComponents())
                .map(component -> component.getName())
                .toArray(String[]::new);

        assertArrayEquals(
                new String[] {"id", "name", "email", "createdAt", "updatedAt"},
                componentNames);
        assertTrue(Arrays.stream(componentNames).noneMatch(name -> name.toLowerCase().contains("password")));
    }

    @Test
    void usesEntityFieldTypes() throws NoSuchMethodException {
        assertEquals(Long.class, UserResponse.class.getMethod("id").getReturnType());
        assertEquals(String.class, UserResponse.class.getMethod("name").getReturnType());
        assertEquals(String.class, UserResponse.class.getMethod("email").getReturnType());
        assertEquals(LocalDateTime.class, UserResponse.class.getMethod("createdAt").getReturnType());
        assertEquals(LocalDateTime.class, UserResponse.class.getMethod("updatedAt").getReturnType());
    }
}