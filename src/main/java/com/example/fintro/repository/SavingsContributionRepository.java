package com.example.fintro.repository;

import com.example.fintro.model.SavingsContribution;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavingsContributionRepository extends JpaRepository<SavingsContribution, Long> {

    List<SavingsContribution> findBySavingsGoal_IdAndSavingsGoal_User_Id(
            Long savingsGoalId, Long userId);

    List<SavingsContribution> findBySavingsGoal_IdAndSavingsGoal_User_IdOrderByContributionDateDesc(
            Long savingsGoalId, Long userId);

    @Query("select coalesce(sum(c.amount), 0) from SavingsContribution c "
            + "where c.savingsGoal.id = :savingsGoalId and c.savingsGoal.user.id = :userId")
    BigDecimal sumAmountBySavingsGoalIdAndUserId(
            @Param("savingsGoalId") Long savingsGoalId,
            @Param("userId") Long userId);

    List<SavingsContribution> findBySavingsGoal_IdAndSavingsGoal_User_IdAndContributionDateBetween(
            Long savingsGoalId, Long userId, LocalDate startDate, LocalDate endDate);
}