package com.example.fintro.repository;

import com.example.fintro.model.SavingsGoal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findByUser_Id(Long userId);

    Optional<SavingsGoal> findByIdAndUser_Id(Long goalId, Long userId);

    boolean existsByIdAndUser_Id(Long goalId, Long userId);
}