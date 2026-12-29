package com.example.fintro.service;

import com.example.fintro.model.SavingsContribution;
import java.math.BigDecimal;
import java.util.List;

public interface SavingsContributionService {

    SavingsContribution addContribution(Long userId, Long goalId, SavingsContribution contribution);

    List<SavingsContribution> getContributionsForGoal(Long userId, Long goalId);

    List<SavingsContribution> getContributionsForGoalOrderedByDate(Long userId, Long goalId);

    BigDecimal getTotalContributions(Long userId, Long goalId);

    void deleteContribution(Long userId, Long contributionId);
}
