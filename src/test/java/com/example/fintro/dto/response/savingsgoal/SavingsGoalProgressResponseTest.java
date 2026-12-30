package com.example.fintro.dto.response.savingsgoal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SavingsGoalProgressResponseTest {

    @Test
    void constructionStoresAndExposesServiceValues() {
        BigDecimal totalSaved = new BigDecimal("1250.40");
        BigDecimal remainingAmount = new BigDecimal("3749.60");
        BigDecimal progressPercentage = new BigDecimal("25.01");
        SavingsGoalProgressResponse response = new SavingsGoalProgressResponse(
                42L, totalSaved, remainingAmount, progressPercentage);

        assertEquals(42L, response.goalId());
        assertEquals(totalSaved, response.totalSaved());
        assertEquals(remainingAmount, response.remainingAmount());
        assertEquals(progressPercentage, response.progressPercentage());
        assertEquals(2, response.progressPercentage().scale());
    }

    @Test
    void containsOnlyExpectedScalarFieldsAndTypes() {
        String[] componentNames = Arrays.stream(SavingsGoalProgressResponse.class.getRecordComponents())
                .map(component -> component.getName())
                .toArray(String[]::new);
        Class<?>[] componentTypes = Arrays.stream(SavingsGoalProgressResponse.class.getRecordComponents())
                .map(component -> component.getType())
                .toArray(Class<?>[]::new);

        assertArrayEquals(
                new String[] {"goalId", "totalSaved", "remainingAmount", "progressPercentage"},
                componentNames);
        assertArrayEquals(
                new Class<?>[] {Long.class, BigDecimal.class, BigDecimal.class, BigDecimal.class},
                componentTypes);
    }
}