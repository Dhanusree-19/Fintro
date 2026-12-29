package com.example.fintro.service;

import com.example.fintro.model.SavingsGoal;
import java.math.BigDecimal;
import java.util.List;

public interface SavingsGoalService {

    SavingsGoal createSavingsGoal(Long userId, SavingsGoal savingsGoal);

    SavingsGoal updateSavingsGoal(Long userId, Long goalId, SavingsGoal savingsGoal);

    void deleteSavingsGoal(Long userId, Long goalId);

    List<SavingsGoal> getSavingsGoalsByUser(Long userId);

    SavingsGoal getSavingsGoalById(Long userId, Long goalId);

    BigDecimal getTotalSavedAmount(Long userId, Long goalId);

    BigDecimal getRemainingAmount(Long userId, Long goalId);

    BigDecimal getProgressPercentage(Long userId, Long goalId);
}
