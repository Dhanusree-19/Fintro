package com.example.fintro.dto.request.savingscontribution;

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

class SavingsContributionCreateRequestTest {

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
        assertTrue(validator.validate(validRequest("Monthly deposit")).isEmpty());
    }

    @Test
    void nullAmount_hasNotNullViolation() {
        assertViolation("amount", null, LocalDate.now(), "Monthly deposit");
    }

    @Test
    void zeroAmount_hasPositiveViolation() {
        assertViolation("amount", BigDecimal.ZERO, LocalDate.now(), "Monthly deposit");
    }

    @Test
    void negativeAmount_hasPositiveViolation() {
        assertViolation("amount", BigDecimal.ONE.negate(), LocalDate.now(), "Monthly deposit");
    }

    @Test
    void nullContributionDate_hasNotNullViolation() {
        assertViolation("contributionDate", BigDecimal.TEN, null, "Monthly deposit");
    }

    @Test
    void validNote_hasNoViolations() {
        assertTrue(validator.validate(validRequest("Monthly deposit")).isEmpty());
    }

    @Test
    void nullNote_isAllowed() {
        assertTrue(validator.validate(validRequest(null)).isEmpty());
    }

    @Test
    void multipleInvalidFields_returnsExpectedViolations() {
        Set<ConstraintViolation<SavingsContributionCreateRequest>> violations = validator.validate(
                new SavingsContributionCreateRequest(null, null, null));

        assertEquals(Set.of("amount", "contributionDate"), propertyPaths(violations));
        assertEquals(2, violations.size());
    }

    private static SavingsContributionCreateRequest validRequest(String note) {
        return new SavingsContributionCreateRequest(
                new BigDecimal("250.00"), LocalDate.of(2026, 12, 30), note);
    }

    private static void assertViolation(
            String expectedProperty, BigDecimal amount, LocalDate contributionDate, String note) {
        Set<ConstraintViolation<SavingsContributionCreateRequest>> violations = validator.validate(
                new SavingsContributionCreateRequest(amount, contributionDate, note));

        assertEquals(1, violations.size());
        assertEquals(expectedProperty, violations.iterator().next().getPropertyPath().toString());
    }

    private static Set<String> propertyPaths(Set<ConstraintViolation<SavingsContributionCreateRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}