package com.example.fintro.dto.request.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fintro.enums.CategoryType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CategoryCreateRequestTest {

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
        CategoryCreateRequest request = new CategoryCreateRequest("Salary", CategoryType.INCOME);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void nullName_hasNotBlankViolation() {
        assertViolation("name", null, CategoryType.EXPENSE);
    }

    @Test
    void emptyName_hasNotBlankViolation() {
        assertViolation("name", "", CategoryType.EXPENSE);
    }

    @Test
    void whitespaceName_hasNotBlankViolation() {
        assertViolation("name", "   ", CategoryType.EXPENSE);
    }

    @Test
    void nullCategoryType_hasNotNullViolation() {
        assertViolation("categoryType", "Groceries", null);
    }

    @Test
    void allFieldsInvalid_returnsExpectedViolations() {
        Set<ConstraintViolation<CategoryCreateRequest>> violations = validator.validate(
                new CategoryCreateRequest(null, null));

        assertEquals(Set.of("name", "categoryType"), propertyPaths(violations));
        assertEquals(2, violations.size());
    }

    private static void assertViolation(String expectedProperty, String name, CategoryType categoryType) {
        Set<ConstraintViolation<CategoryCreateRequest>> violations = validator.validate(
                new CategoryCreateRequest(name, categoryType));

        assertEquals(1, violations.size());
        assertEquals(expectedProperty, violations.iterator().next().getPropertyPath().toString());
    }

    private static Set<String> propertyPaths(Set<ConstraintViolation<CategoryCreateRequest>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}