package com.example.fintro.dto.request.savingsgoal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SavingsGoalCreateRequestTest {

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
        SavingsGoalCreateRequest request = validRequest();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void nullTitle_hasNotBlankViolation() {
        assertViolation("title", null, BigDecimal.valueOf(5000), LocalDate.now(), "Emergency fund");
    }

    @Test
    void emptyTitle_hasNotBlankViolation() {
        assertViolation("title", "", BigDecimal.valueOf(5000), LocalDate.now(), "Emergency fund");
    }

    @Test
    void whitespaceTitle_hasNotBlankViolation() {
        assertViolation("title", "   ", BigDecimal.valueOf(5000), LocalDate.now(), "Emergency fund");
    }

    @Test
    void nullTargetAmount_hasNotNullViolation() {
        assertViolation("targetAmount", "Emergency fund", null, LocalDate.now(), "Emergency fund");
    }

    @Test
    void zeroTargetAmount_hasPositiveViolation() {
        assertViolation("targetAmount", "Emergency fund", BigDecimal.ZERO, LocalDate.now(), "Emergency fund");
    }

    @Test
    void negativeTargetAmount_hasPositiveViolation() {
        assertViolation("targetAmount", "Emergency fund", BigDecimal.ONE.negate(), LocalDate.now(), "Emergency fund");
    }

    @Test
    void nullTargetDate_hasNotNullViolation() {
        assertViolation("targetDate", "Emergency fund", BigDecimal.valueOf(5000), null, "Emergency fund");
    }

    @Test
    void multipleInvalidFields_returnsExpectedViolations() {
        Set<ConstraintViolation<SavingsGoalCreateRequest>> violations = validator.validate(
                new SavingsGoalCreateRequest(null, null, null, null));

        assertEquals(Set.of("title", "targetAmount", "targetDate"), propertyPaths(violations));
        assertEquals(3, violations.size());
    }

    private static SavingsGoalCreateRequest validRequest() {
        return new SavingsGoalCreateRequest(
                "Emergency fund", new BigDecimal("5000.00"), LocalDate.of(2027, 12, 31), "Save for emergencies");
    }

    private static void assertViolation(
            String expectedProperty,
            String title,
            BigDecimal targetAmount,
            LocalDate targetDate,
            String description) {
        Set<ConstraintViolation<SavingsGoalCreateRequest>> violations = validator.validate(
                new SavingsGoalCreateRequest(title, targetAmount, targetDate, description));

        assertEquals(1, violations.size());
        assertEquals(expectedProperty, violations.iterator().next().getPropertyPath().toString());
    }

    private static Set<String> propertyPaths(Set<ConstraintViolation<SavingsGoalCreateRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}