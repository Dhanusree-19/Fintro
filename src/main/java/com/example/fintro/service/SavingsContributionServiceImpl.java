package com.example.fintro.service;

import com.example.fintro.model.SavingsContribution;
import com.example.fintro.model.SavingsGoal;
import com.example.fintro.repository.SavingsContributionRepository;
import com.example.fintro.repository.SavingsGoalRepository;
import com.example.fintro.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SavingsContributionServiceImpl implements SavingsContributionService {

    private final SavingsContributionRepository savingsContributionRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final UserRepository userRepository;

    public SavingsContributionServiceImpl(
            SavingsContributionRepository savingsContributionRepository,
            SavingsGoalRepository savingsGoalRepository,
            UserRepository userRepository) {
        this.savingsContributionRepository = Objects.requireNonNull(
                savingsContributionRepository, "savingsContributionRepository must not be null");
        this.savingsGoalRepository = Objects.requireNonNull(savingsGoalRepository, "savingsGoalRepository must not be null");
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
    }

    @Override
    @Transactional
    public SavingsContribution addContribution(Long userId, Long goalId, SavingsContribution contribution) {
        Objects.requireNonNull(contribution, "contribution must not be null");
        validateAmount(contribution.getAmount());
        Objects.requireNonNull(contribution.getContributionDate(), "contributionDate must not be null");
        findUser(userId);
        SavingsGoal goal = findOwnedGoal(userId, goalId);
        contribution.setSavingsGoal(goal);
        return savingsContributionRepository.save(contribution);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsContribution> getContributionsForGoal(Long userId, Long goalId) {
        findUser(userId);
        findOwnedGoal(userId, goalId);
        return savingsContributionRepository.findBySavingsGoal_IdAndSavingsGoal_User_Id(goalId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsContribution> getContributionsForGoalOrderedByDate(Long userId, Long goalId) {
        findUser(userId);
        findOwnedGoal(userId, goalId);
        return savingsContributionRepository
                .findBySavingsGoal_IdAndSavingsGoal_User_IdOrderByContributionDateDesc(goalId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalContributions(Long userId, Long goalId) {
        findUser(userId);
        findOwnedGoal(userId, goalId);
        return savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(goalId, userId);
    }

    @Override
    @Transactional
    public void deleteContribution(Long userId, Long contributionId) {
        findUser(userId);
        Objects.requireNonNull(contributionId, "contributionId must not be null");
        SavingsContribution contribution = savingsContributionRepository.findById(contributionId)
                .orElseThrow(() -> new SavingsContributionNotFoundException(contributionId));
        if (!contribution.getSavingsGoal().getUser().getId().equals(userId)) {
            throw new SavingsContributionAccessDeniedException(contributionId);
        }
        savingsContributionRepository.delete(contribution);
    }

    private SavingsGoal findOwnedGoal(Long userId, Long goalId) {
        Objects.requireNonNull(goalId, "goalId must not be null");
        return savingsGoalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new SavingsGoalNotFoundException(goalId));
    }

    private void findUser(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidContributionAmountException();
        }
    }

    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(Long id) { super("User not found with id: " + id); }
    }

    public static class SavingsGoalNotFoundException extends RuntimeException {
        public SavingsGoalNotFoundException(Long id) { super("Savings goal not found for id: " + id); }
    }

    public static class SavingsContributionNotFoundException extends RuntimeException {
        public SavingsContributionNotFoundException(Long id) { super("Savings contribution not found with id: " + id); }
    }

    public static class SavingsContributionAccessDeniedException extends RuntimeException {
        public SavingsContributionAccessDeniedException(Long id) {
            super("Savings contribution does not belong to the requested user: " + id);
        }
    }

    public static class InvalidContributionAmountException extends RuntimeException {
        public InvalidContributionAmountException() { super("Contribution amount must be greater than zero"); }
    }
}
