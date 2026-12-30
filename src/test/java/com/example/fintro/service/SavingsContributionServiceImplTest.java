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
import com.example.fintro.service.SavingsContributionServiceImpl.InvalidContributionAmountException;
import com.example.fintro.service.SavingsContributionServiceImpl.SavingsGoalNotFoundException;
import com.example.fintro.service.SavingsContributionServiceImpl.SavingsContributionAccessDeniedException;
import com.example.fintro.service.SavingsContributionServiceImpl.SavingsContributionNotFoundException;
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
class SavingsContributionServiceImplTest {

    private static final Long USER_ID = 17L;
    private static final Long GOAL_ID = 29L;
    private static final LocalDate CONTRIBUTION_DATE = LocalDate.of(2026, 6, 15);

    @Mock private SavingsContributionRepository savingsContributionRepository;
    @Mock private SavingsGoalRepository savingsGoalRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private SavingsContributionServiceImpl savingsContributionService;

    @Test
    void addContribution_associatesOwnedGoalAndSavesContribution() {
        // Arrange
        SavingsContribution contribution = contribution("75.40");
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.save(contribution)).thenReturn(contribution);

        // Act
        SavingsContribution result = savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution);

        // Assert
        assertSame(contribution, result);
        verify(contribution).setSavingsGoal(goal);
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).save(contribution);
    }

    @Test
    void addContribution_rejectsZeroAmount() {
        // Arrange
        SavingsContribution contribution = contributionWithAmount("0.00");

        // Act + Assert
        assertThrows(InvalidContributionAmountException.class,
                () -> savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }

    @Test
    void addContribution_rejectsNegativeAmount() {
        // Arrange
        SavingsContribution contribution = contributionWithAmount("-0.01");

        // Act + Assert
        assertThrows(InvalidContributionAmountException.class,
                () -> savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }

    @Test
    void addContribution_rejectsNonexistentGoal() {
        // Arrange
        SavingsContribution contribution = contribution("20.00");
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsGoalNotFoundException.class,
                () -> savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution));
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(savingsContributionRepository);
    }

    @Test
    void addContribution_rejectsGoalNotOwnedByUser() {
        // Arrange
        SavingsContribution contribution = contribution("20.00");
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        // The ownership-scoped repository lookup does not return another user's goal.
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsGoalNotFoundException.class,
                () -> savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution));
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verifyNoInteractions(savingsContributionRepository);
    }

    @Test
    void getContributionsForGoal_returnsContributionsForOwnedGoal() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        List<SavingsContribution> expected = List.of(Mockito.mock(SavingsContribution.class));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID))
                .thenReturn(expected);

        // Act
        List<SavingsContribution> result = savingsContributionService.getContributionsForGoal(USER_ID, GOAL_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).findBySavingsGoal_IdAndSavingsGoal_User_Id(GOAL_ID, USER_ID);
    }

    @Test
    void getContributionsForGoalOrderedByDate_usesDescendingDateRepositoryQuery() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        List<SavingsContribution> expected = List.of(Mockito.mock(SavingsContribution.class));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository
                .findBySavingsGoal_IdAndSavingsGoal_User_IdOrderByContributionDateDesc(GOAL_ID, USER_ID))
                .thenReturn(expected);

        // Act
        List<SavingsContribution> result = savingsContributionService
                .getContributionsForGoalOrderedByDate(USER_ID, GOAL_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository)
                .findBySavingsGoal_IdAndSavingsGoal_User_IdOrderByContributionDateDesc(GOAL_ID, USER_ID);
    }

    @Test
    void getTotalContributions_returnsBigDecimalAggregate() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        BigDecimal expected = new BigDecimal("125.65");
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(expected);

        // Act
        BigDecimal result = savingsContributionService.getTotalContributions(USER_ID, GOAL_ID);

        // Assert
        assertEquals(expected, result);
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void getTotalContributions_returnsZeroWhenGoalHasNoContributions() {
        // Arrange
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsGoalRepository.findByIdAndUser_Id(GOAL_ID, USER_ID)).thenReturn(Optional.of(goal));
        // The repository query uses COALESCE, so no rows produce zero.
        when(savingsContributionRepository.sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID))
                .thenReturn(BigDecimal.ZERO);

        // Act
        BigDecimal result = savingsContributionService.getTotalContributions(USER_ID, GOAL_ID);

        // Assert
        assertEquals(BigDecimal.ZERO, result);
        verify(userRepository).existsById(USER_ID);
        verify(savingsGoalRepository).findByIdAndUser_Id(GOAL_ID, USER_ID);
        verify(savingsContributionRepository).sumAmountBySavingsGoalIdAndUserId(GOAL_ID, USER_ID);
    }

    @Test
    void deleteContribution_deletesContributionOwnedByUser() {
        // Arrange
        SavingsContribution contribution = Mockito.mock(SavingsContribution.class);
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        User owner = Mockito.mock(User.class);
        when(owner.getId()).thenReturn(USER_ID);
        when(goal.getUser()).thenReturn(owner);
        when(contribution.getSavingsGoal()).thenReturn(goal);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsContributionRepository.findById(40L)).thenReturn(Optional.of(contribution));

        // Act
        savingsContributionService.deleteContribution(USER_ID, 40L);

        // Assert
        verify(userRepository).existsById(USER_ID);
        verify(savingsContributionRepository).findById(40L);
        verify(contribution).getSavingsGoal();
        verify(goal).getUser();
        verify(owner).getId();
        verify(savingsContributionRepository).delete(contribution);
    }

    @Test
    void deleteContribution_throwsWhenContributionDoesNotExist() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsContributionRepository.findById(40L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(SavingsContributionNotFoundException.class,
                () -> savingsContributionService.deleteContribution(USER_ID, 40L));
        verify(userRepository).existsById(USER_ID);
        verify(savingsContributionRepository).findById(40L);
    }

    @Test
    void deleteContribution_rejectsContributionOwnedByAnotherUser() {
        // Arrange
        SavingsContribution contribution = Mockito.mock(SavingsContribution.class);
        SavingsGoal goal = Mockito.mock(SavingsGoal.class);
        User otherOwner = Mockito.mock(User.class);
        when(otherOwner.getId()).thenReturn(USER_ID + 1);
        when(goal.getUser()).thenReturn(otherOwner);
        when(contribution.getSavingsGoal()).thenReturn(goal);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(savingsContributionRepository.findById(40L)).thenReturn(Optional.of(contribution));

        // Act + Assert
        assertThrows(SavingsContributionAccessDeniedException.class,
                () -> savingsContributionService.deleteContribution(USER_ID, 40L));
        verify(userRepository).existsById(USER_ID);
        verify(savingsContributionRepository).findById(40L);
        verify(contribution).getSavingsGoal();
        verify(goal).getUser();
        verify(otherOwner).getId();
        verify(savingsContributionRepository, Mockito.never()).delete(contribution);
    }

    @Test
    void addContribution_rejectsNullContributionDate() {
        // Arrange
        SavingsContribution contribution = Mockito.mock(SavingsContribution.class);
        when(contribution.getAmount()).thenReturn(new BigDecimal("12.00"));

        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> savingsContributionService.addContribution(USER_ID, GOAL_ID, contribution));
        verifyNoInteractions(userRepository, savingsGoalRepository, savingsContributionRepository);
    }
    private static SavingsContribution contributionWithAmount(String amount) {
        SavingsContribution contribution = Mockito.mock(SavingsContribution.class);
        when(contribution.getAmount()).thenReturn(new BigDecimal(amount));
        return contribution;
    }
    private static SavingsContribution contribution(String amount) {
        SavingsContribution contribution = Mockito.mock(SavingsContribution.class);
        when(contribution.getAmount()).thenReturn(new BigDecimal(amount));
        when(contribution.getContributionDate()).thenReturn(CONTRIBUTION_DATE);
        return contribution;
    }
}



