package com.example.fintro.service;

import com.example.fintro.model.SavingsContribution;
import com.example.fintro.model.SavingsGoal;
import com.example.fintro.model.User;
import com.example.fintro.repository.SavingsContributionRepository;
import com.example.fintro.repository.SavingsGoalRepository;
import com.example.fintro.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SavingsGoalServiceImpl implements SavingsGoalService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final SavingsGoalRepository savingsGoalRepository;
    private final SavingsContributionRepository savingsContributionRepository;
    private final UserRepository userRepository;

    public SavingsGoalServiceImpl(
            SavingsGoalRepository savingsGoalRepository,
            SavingsContributionRepository savingsContributionRepository,
            UserRepository userRepository) {
        this.savingsGoalRepository = Objects.requireNonNull(savingsGoalRepository, "savingsGoalRepository must not be null");
        this.savingsContributionRepository = Objects.requireNonNull(
                savingsContributionRepository, "savingsContributionRepository must not be null");
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
    }

    @Override
    @Transactional
    public SavingsGoal createSavingsGoal(Long userId, SavingsGoal savingsGoal) {
        Objects.requireNonNull(savingsGoal, "savingsGoal must not be null");
        validateGoalFields(savingsGoal);
        validateTargetAmount(savingsGoal.getTargetAmount());
        User user = findUser(userId);
        savingsGoal.setUser(user);
        return savingsGoalRepository.save(savingsGoal);
    }

    @Override
    @Transactional
    public SavingsGoal updateSavingsGoal(Long userId, Long goalId, SavingsGoal changes) {
        Objects.requireNonNull(changes, "savingsGoal must not be null");
        validateGoalFields(changes);
        validateTargetAmount(changes.getTargetAmount());
        SavingsGoal existing = findOwnedGoal(userId, goalId);
        existing.setTitle(changes.getTitle());
        existing.setTargetAmount(changes.getTargetAmount());
        existing.setTargetDate(changes.getTargetDate());
        existing.setDescription(changes.getDescription());
        return savingsGoalRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteSavingsGoal(Long userId, Long goalId) {
        SavingsGoal goal = findOwnedGoal(userId, goalId);
        List<SavingsContribution> contributions = savingsContributionRepository
                .findBySavingsGoal_IdAndSavingsGoal_User_Id(goalId, userId);
        if (!contributions.isEmpty()) {
            throw new SavingsGoalHasContributionsException(goalId);
        }
        savingsGoalRepository.delete(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsGoal> getSavingsGoalsByUser(Long userId) {
        findUser(userId);
        return savingsGoalRepository.findByUser_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public SavingsGoal getSavingsGoalById(Long userId, Long goalId) {
        return findOwnedGoal(userId, goalId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalSavedAmount(Long userId, Long goalId) {
        findOwnedGoal(userId, goalId);
        return savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(goalId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getRemainingAmount(Long userId, Long goalId) {
        SavingsGoal goal = findOwnedGoal(userId, goalId);
        return goal.getTargetAmount().subtract(
                savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(goalId, userId));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getProgressPercentage(Long userId, Long goalId) {
        SavingsGoal goal = findOwnedGoal(userId, goalId);
        BigDecimal totalSaved = savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(goalId, userId);
        return totalSaved.multiply(ONE_HUNDRED).divide(goal.getTargetAmount(), 2, RoundingMode.HALF_UP);
    }

    private User findUser(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private SavingsGoal findOwnedGoal(Long userId, Long goalId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(goalId, "goalId must not be null");
        return savingsGoalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new SavingsGoalNotFoundException(goalId));
    }

    private void validateTargetAmount(BigDecimal targetAmount) {
        if (targetAmount == null || targetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidSavingsGoalTargetException();
        }
    }

    private void validateGoalFields(SavingsGoal savingsGoal) {
        if (savingsGoal.getTitle() == null || savingsGoal.getTitle().isBlank()) {
            throw new IllegalArgumentException("savings goal title must not be blank");
        }
        Objects.requireNonNull(savingsGoal.getTargetDate(), "targetDate must not be null");
    }

    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(Long id) { super("User not found with id: " + id); }
    }

    public static class SavingsGoalNotFoundException extends RuntimeException {
        public SavingsGoalNotFoundException(Long id) { super("Savings goal not found for id: " + id); }
    }

    public static class InvalidSavingsGoalTargetException extends RuntimeException {
        public InvalidSavingsGoalTargetException() { super("Savings goal target amount must be greater than zero"); }
    }

    public static class SavingsGoalHasContributionsException extends RuntimeException {
        public SavingsGoalHasContributionsException(Long id) {
            super("Savings goal cannot be deleted while it has contributions: " + id);
        }
    }
}
