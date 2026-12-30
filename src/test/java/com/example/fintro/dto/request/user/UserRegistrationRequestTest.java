package com.example.fintro.dto.request.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class UserRegistrationRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void validInput_hasNoViolations() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "Ada Lovelace", "ada@example.com", "plain-password");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void nullName_hasNotBlankViolation() {
        assertViolation("name", null, "ada@example.com", "plain-password");
    }

    @Test
    void emptyName_hasNotBlankViolation() {
        assertViolation("name", "", "ada@example.com", "plain-password");
    }

    @Test
    void whitespaceName_hasNotBlankViolation() {
        assertViolation("name", "   ", "ada@example.com", "plain-password");
    }

    @Test
    void nullEmail_hasNotBlankViolation() {
        assertViolation("email", "Ada Lovelace", null, "plain-password");
    }

    @Test
    void emptyEmail_hasNotBlankViolation() {
        assertViolation("email", "Ada Lovelace", "", "plain-password");
    }

    @Test
    void whitespaceEmail_hasNotBlankAndEmailViolations() {
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(
                new UserRegistrationRequest("Ada Lovelace", "   ", "plain-password"));

        assertEquals(2, violations.size());
        assertEquals(Set.of("email"), propertyPaths(violations));
    }

    @Test
    void invalidEmail_hasEmailViolation() {
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(
                new UserRegistrationRequest("Ada Lovelace", "not-an-email", "plain-password"));

        assertEquals(1, violations.size());
        assertEquals("email", violations.iterator().next().getPropertyPath().toString());
        assertEquals("Email must be a valid email address", violations.iterator().next().getMessage());
    }

    @Test
    void nullPassword_hasNotBlankViolation() {
        assertViolation("password", "Ada Lovelace", "ada@example.com", null);
    }

    @Test
    void emptyPassword_hasNotBlankViolation() {
        assertViolation("password", "Ada Lovelace", "ada@example.com", "");
    }

    @Test
    void whitespacePassword_hasNotBlankViolation() {
        assertViolation("password", "Ada Lovelace", "ada@example.com", "   ");
    }

    @Test
    void allFieldsNull_returnsExpectedViolations() {
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(
                new UserRegistrationRequest(null, null, null));

        assertEquals(Set.of("name", "email", "password"), propertyPaths(violations));
        assertEquals(3, violations.size());
    }

    private static void assertViolation(
            String expectedProperty, String name, String email, String password) {
        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(
                new UserRegistrationRequest(name, email, password));

        assertEquals(1, violations.size());
        assertEquals(expectedProperty, violations.iterator().next().getPropertyPath().toString());
    }

    private static Set<String> propertyPaths(Set<ConstraintViolation<UserRegistrationRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}
