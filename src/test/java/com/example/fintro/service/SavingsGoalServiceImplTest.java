package com.example.fintro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.fintro.model.SavingsContribution;
import com.example.fintro.model.SavingsGoal;
import com.example.fintro.model.User;
import com.example.fintro.repository.SavingsContributionRepository;
import com.example.fintro.repository.SavingsGoalRepository;
import com.example.fintro.repository.UserRepository;
import com.example.fintro.service.SavingsGoalServiceImpl.InvalidSavingsGoalTargetException;
import com.example.fintro.service.SavingsGoalServiceImpl.SavingsGoalHasContributionsException;
import com.example.fintro.service.SavingsGoalServiceImpl.SavingsGoalNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SavingsGoalServiceImplTest {

    private static final Long USER_ID = 14L;
    private static final Long GOAL_ID = 28L;

    @Mock private SavingsGoalRepository savingsGoalRepository;
    @Mock private SavingsContributionRepository savingsContributionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private SavingsGoalServiceImpl savingsGoalService;

    @Test
    void createSavingsGoal_associatesUserAndSavesGoal() {
        // Arrange
        SavingsGoal goal = validGoal(new BigDecimal("500.00"));
        User user = Mockito.mock(User.class);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(savingsGoalRepository.save(goal)).thenReturn(goal);

        // Act
        SavingsGoal result = savingsGoalService.createSavingsGoal(USER_ID, goal);

        // Assert
        assertSame(goal, result);
        verify(goal).setUser(user);
        verify(userRepository).findById(USER_ID);
        verify(savingsGoalRepository).save(goal);
        verifyNoInteractions(savingsContributionRepository);
    }

    @Test
    void createSavingsGoal_rejectsZeroTargetAmount() {
        // Arrange
        SavingsGoal goal = validGoal(new BigDecimal("0.00"));

        // Act + Assert
        assertThrows(InvalidSavingsGoalTargetException.class,
                () -> savingsGoalService.createSavingsGoal(USER_ID, goal));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }

    @Test
    void createSavingsGoal_rejectsNegativeTargetAmount() {
        // Arrange
        SavingsGoal goal = validGoal(new BigDecimal("-1.00"));

        // Act + Assert
        assertThrows(InvalidSavingsGoalTargetException.class,
                () -> savingsGoalService.createSavingsGoal(USER_ID, goal));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }

    @Test
    void getSavingsGoalsByUser_returnsGoalsForThatUser() {
        // Arrange
        List<SavingsGoal> expected = List.of(Mockito.mock(SavingsGoal.class));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(savingsGoalRepository.findByUser_Id(USER_ID)).thenReturn(expected);

        // Act
        List<SavingsGoal> result = savingsGoalService.getSavingsGoalsByUser(USER_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(savingsGoalRepository).findByUser_Id(USER_ID);
    }

    @Test
    void getSavingsGoalById_returnsGoalScopedToUser() {
        // Arrange
        SavingsGoal expected = Mockito.mock(SavingsGoal.class);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(expected));

        // Act
        SavingsGoal result = savingsGoalService.getSavingsGoalById(USER_ID, GOAL_ID);

        // Assert
        assertSame(expected, result);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
    }

    @Test
    void getSavingsGoalById_rejectsGoalNotOwnedByUser() {
        // Arrange
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsGoalNotFoundException.class,
                () -> savingsGoalService.getSavingsGoalById(USER_ID, GOAL_ID));
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(savingsContributionRepository, userRepository);
    }

    @Test
    void getTotalSavedAmount_returnsContributionAggregate() {
        // Arrange
        BigDecimal expected = new BigDecimal("45.25");
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(expected);

        // Act
        BigDecimal result = savingsGoalService.getTotalSavedAmount(USER_ID, GOAL_ID);

        // Assert
        assertEquals(expected, result);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void getRemainingAmount_subtractsSavedAmountFromTarget() {
        // Arrange
        SavingsGoal goal = goalWithTarget(new BigDecimal("200.00"));
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(new BigDecimal("45.25"));

        // Act
        BigDecimal result = savingsGoalService.getRemainingAmount(USER_ID, GOAL_ID);

        // Assert
        assertEquals(new BigDecimal("154.75"), result);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void getProgressPercentage_returnsTwoDecimalHalfUpPercentage() {
        // Arrange
        SavingsGoal goal = goalWithTarget(new BigDecimal("300.00"));
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(new BigDecimal("1.00"));

        // Act
        BigDecimal result = savingsGoalService.getProgressPercentage(USER_ID, GOAL_ID);

        // Assert
        assertEquals(new BigDecimal("0.33"), result);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void calculations_handleGoalWithoutContributionsAsZeroSaved() {
        // Arrange
        SavingsGoal goal = goalWithTarget(new BigDecimal("250.00"));
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(BigDecimal.ZERO);

        // Act
        BigDecimal saved = savingsGoalService.getTotalSavedAmount(USER_ID, GOAL_ID);
        BigDecimal remaining = savingsGoalService.getRemainingAmount(USER_ID, GOAL_ID);
        BigDecimal progress = savingsGoalService.getProgressPercentage(USER_ID, GOAL_ID);

        // Assert
        assertEquals(BigDecimal.ZERO, saved);
        assertEquals(new BigDecimal("250.00"), remaining);
        assertEquals(new BigDecimal("0.00"), progress);
        verify(savingsGoalRepository, Mockito.times(3)).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository, Mockito.times(3))
                .sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void deleteSavingsGoal_deletesGoalWhenItHasNoContributions() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID))
                .thenReturn(List.of());

        // Act
        savingsGoalService.deleteSavingsGoal(USER_ID, GOAL_ID);

        // Assert
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID);
        verify(savingsGoalRepository).delete(goal);
    }

    @Test
    void deleteSavingsGoal_rejectsDeletionWhenContributionsExist() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        List<SavingsContribution> contributions = List.of(Mockito.mock(SavingsContribution.class));
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID))
                .thenReturn(contributions);

        // Act + Assert
        assertThrows(SavingsGoalHasContributionsException.class,
                () -> savingsGoalService.deleteSavingsGoal(USER_ID, GOAL_ID));
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateSavingsGoal_updatesOwnedGoalAndSavesIt() {
        // Arrange
        SavingsGoal existing = Mockito.mock(SavingsGoal.class);
        SavingsGoal changes = validGoal(new BigDecimal("750.00"));
        when(changes.getDescription()).thenReturn("Updated description");
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(existing));
        when(savingsGoalRepository.save(existing)).thenReturn(existing);

        // Act
        SavingsGoal result = savingsGoalService.updateSavingsGoal(USER_ID, GOAL_ID, changes);

        // Assert
        assertSame(existing, result);
        verify(existing).setTitle("Emergency fund");
        verify(existing).setTargetAmount(new BigDecimal("750.00"));
        verify(existing).setTargetDate(LocalDate.of(2027, 12, 31));
        verify(existing).setDescription("Updated description");
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsGoalRepository).save(existing);
        verifyNoInteractions(userRepository, savingsContributionRepository);
    }

    @Test
    void updateSavingsGoal_throwsWhenGoalDoesNotExist() {
        // Arrange
        SavingsGoal changes = validGoal(new BigDecimal("750.00"));
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsGoalNotFoundException.class,
                () -> savingsGoalService.updateSavingsGoal(USER_ID, GOAL_ID, changes));
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(userRepository, savingsContributionRepository);
    }

    @Test
    void updateSavingsGoal_rejectsGoalNotOwnedByUser() {
        // Arrange
        SavingsGoal changes = validGoal(new BigDecimal("750.00"));
        // The ownership-scoped query does not return a goal owned by someone else.
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsGoalNotFoundException.class,
                () -> savingsGoalService.updateSavingsGoal(USER_ID, GOAL_ID, changes));
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(userRepository, savingsContributionRepository);
    }

    @Test
    void createSavingsGoal_rejectsBlankTitle() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(goal.getTitle()).thenReturn("  ");

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> savingsGoalService.createSavingsGoal(USER_ID, goal));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }

    @Test
    void createSavingsGoal_rejectsNullTargetDate() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(goal.getTitle()).thenReturn("Emergency fund");
// Act + Assert
        assertThrows(NullPointerException.class,
                () -> savingsGoalService.createSavingsGoal(USER_ID, goal));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }
    private static SavingsGoal validGoal(BigDecimal target) {
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(goal.getTitle()).thenReturn("Emergency fund");
        when(goal.getTargetAmount()).thenReturn(target);
        when(goal.getTargetDate()).thenReturn(LocalDate.of(2027, 12, 31));
        return goal;
    }

    private static SavingsGoal goalWithTarget(BigDecimal target) {
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(goal.getTargetAmount()).thenReturn(target);
        return goal;
    }
}






