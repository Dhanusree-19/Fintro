package com.example.fintro.dto.request.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fintro.enums.TransactionType;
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

class TransactionUpdateRequestTest {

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
        assertTrue(validator.validate(validRequest()).isEmpty());
    }

    @Test
    void nullTitle_hasNotBlankViolation() {
        assertViolation("title", null, BigDecimal.TEN, LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void emptyTitle_hasNotBlankViolation() {
        assertViolation("title", "", BigDecimal.TEN, LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void whitespaceTitle_hasNotBlankViolation() {
        assertViolation("title", "   ", BigDecimal.TEN, LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void nullAmount_hasNotNullViolation() {
        assertViolation("amount", "Lunch", null, LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void zeroAmount_hasPositiveViolation() {
        assertViolation("amount", "Lunch", BigDecimal.ZERO, LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void negativeAmount_hasPositiveViolation() {
        assertViolation("amount", "Lunch", BigDecimal.ONE.negate(), LocalDate.now(), "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void nullDate_hasNotNullViolation() {
        assertViolation("transactionDate", "Lunch", BigDecimal.TEN, null, "Lunch", TransactionType.EXPENSE, 3L);
    }

    @Test
    void nullTransactionType_hasNotNullViolation() {
        assertViolation("transactionType", "Lunch", BigDecimal.TEN, LocalDate.now(), "Lunch", null, 3L);
    }

    @Test
    void nullCategoryId_hasNotNullViolation() {
        assertViolation("categoryId", "Lunch", BigDecimal.TEN, LocalDate.now(), "Lunch", TransactionType.EXPENSE, null);
    }

    @Test
    void multipleInvalidFields_returnsExpectedViolations() {
        Set<ConstraintViolation<TransactionUpdateRequest>> violations = validator.validate(
                new TransactionUpdateRequest(null, null, null, null, null, null));

        assertEquals(
                Set.of("title", "amount", "transactionDate", "transactionType", "categoryId"),
                propertyPaths(violations));
        assertEquals(5, violations.size());
    }

    private static TransactionUpdateRequest validRequest() {
        return new TransactionUpdateRequest(
                "Lunch", new BigDecimal("12.50"), LocalDate.of(2026, 12, 30),
                "Team lunch", TransactionType.EXPENSE, 3L);
    }

    private static void assertViolation(
            String expectedProperty,
            String title,
            BigDecimal amount,
            LocalDate transactionDate,
            String description,
            TransactionType transactionType,
            Long categoryId) {
        Set<ConstraintViolation<TransactionUpdateRequest>> violations = validator.validate(
                new TransactionUpdateRequest(title, amount, transactionDate, description, transactionType, categoryId));

        assertEquals(1, violations.size());
        assertEquals(expectedProperty, violations.iterator().next().getPropertyPath().toString());
    }

    private static Set<String> propertyPaths(Set<ConstraintViolation<TransactionUpdateRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}