package com.example.fintro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.enums.TransactionType;
import com.example.fintro.model.Category;
import com.example.fintro.model.Transaction;
import com.example.fintro.model.User;
import com.example.fintro.repository.CategoryRepository;
import com.example.fintro.repository.TransactionRepository;
import com.example.fintro.repository.UserRepository;
import com.example.fintro.service.TransactionServiceImpl.CategoryNotFoundException;
import com.example.fintro.service.TransactionServiceImpl.CategoryTypeMismatchException;
import com.example.fintro.service.TransactionServiceImpl.InvalidTransactionAmountException;
import com.example.fintro.service.TransactionServiceImpl.TransactionAccessDeniedException;
import com.example.fintro.service.TransactionServiceImpl.TransactionNotFoundException;
import com.example.fintro.service.TransactionServiceImpl.UserNotFoundException;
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
class TransactionServiceImplTest {

    private static final Long USER_ID = 11L;
    private static final Long CATEGORY_ID = 21L;
    private static final Long TRANSACTION_ID = 31L;
    private static final LocalDate DATE = LocalDate.of(2026, 5, 10);

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryRepository categoryRepository;
    @InjectMocks private TransactionServiceImpl transactionService;

    @Test
    void addIncomeTransaction_savesIncomeAndAssociatesUserAndCategory() {
        // Arrange
        Transaction transaction = validTransaction("125.50");
        User user = Mockito.mock(User.class);
        Category category = category(CategoryType.INCOME);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
        when(transactionRepository.save(transaction)).thenReturn(transaction);

        // Act
        Transaction result = transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID);

        // Assert
        assertSame(transaction, result);
        verify(transaction).setUser(user);
        verify(transaction).setCategory(category);
        verify(transaction).setTransactionType(TransactionType.INCOME);
        verify(userRepository).findById(USER_ID);
        verify(categoryRepository).findById(CATEGORY_ID);
        verify(transactionRepository).save(transaction);
    }

    @Test
    void addExpenseTransaction_savesExpenseAndAssociatesUserAndCategory() {
        // Arrange
        Transaction transaction = validTransaction("42.75");
        User user = Mockito.mock(User.class);
        Category category = category(CategoryType.EXPENSE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
        when(transactionRepository.save(transaction)).thenReturn(transaction);

        // Act
        Transaction result = transactionService.addExpenseTransaction(USER_ID, transaction, CATEGORY_ID);

        // Assert
        assertSame(transaction, result);
        verify(transaction).setUser(user);
        verify(transaction).setCategory(category);
        verify(transaction).setTransactionType(TransactionType.EXPENSE);
        verify(userRepository).findById(USER_ID);
        verify(categoryRepository).findById(CATEGORY_ID);
        verify(transactionRepository).save(transaction);
    }

    @Test
    void addIncomeTransaction_rejectsZeroAmount() {
        // Arrange
        Transaction transaction = transactionWithAmount("0");

        // Act + Assert
        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID));
        verifyNoInteractions(userRepository, categoryRepository, transactionRepository);
    }

    @Test
    void addExpenseTransaction_rejectsNegativeAmount() {
        // Arrange
        Transaction transaction = transactionWithAmount("-0.01");

        // Act + Assert
        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.addExpenseTransaction(USER_ID, transaction, CATEGORY_ID));
        verifyNoInteractions(userRepository, categoryRepository, transactionRepository);
    }

    @Test
    void addIncomeTransaction_rejectsNonexistentUser() {
        // Arrange
        Transaction transaction = validTransaction("10.00");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UserNotFoundException.class,
                () -> transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID));
        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(categoryRepository, transactionRepository);
    }

    @Test
    void addExpenseTransaction_rejectsNonexistentCategory() {
        // Arrange
        Transaction transaction = validTransaction("10.00");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(CategoryNotFoundException.class,
                () -> transactionService.addExpenseTransaction(USER_ID, transaction, CATEGORY_ID));
        verify(userRepository).findById(USER_ID);
        verify(categoryRepository).findById(CATEGORY_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void addIncomeTransaction_rejectsExpenseCategory() {
        // Arrange
        Transaction transaction = validTransaction("10.00");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        Category expenseCategory = category(CategoryType.EXPENSE);
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(expenseCategory));

        // Act + Assert
        assertThrows(CategoryTypeMismatchException.class,
                () -> transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID));
        verify(categoryRepository).findById(CATEGORY_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void addExpenseTransaction_rejectsIncomeCategory() {
        // Arrange
        Transaction transaction = validTransaction("10.00");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        Category incomeCategory = category(CategoryType.INCOME);
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(incomeCategory));

        // Act + Assert
        assertThrows(CategoryTypeMismatchException.class,
                () -> transactionService.addExpenseTransaction(USER_ID, transaction, CATEGORY_ID));
        verify(categoryRepository).findById(CATEGORY_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void updateTransaction_updatesOwnedTransactionAndSavesIt() {
        // Arrange
        Transaction existing = Mockito.mock(Transaction.class);
        Transaction changes = validTransaction("87.65");
        User owner = user(USER_ID);
        Category category = category(CategoryType.EXPENSE);
        when(existing.getUser()).thenReturn(owner);
        when(changes.getTransactionType()).thenReturn(TransactionType.EXPENSE);
        when(changes.getDescription()).thenReturn("Updated description");
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
        when(transactionRepository.save(existing)).thenReturn(existing);

        // Act
        Transaction result = transactionService.updateTransaction(USER_ID, TRANSACTION_ID, changes, CATEGORY_ID);

        // Assert
        assertSame(existing, result);
        verify(existing).setTitle("Test transaction");
        verify(existing).setAmount(new BigDecimal("87.65"));
        verify(existing).setTransactionType(TransactionType.EXPENSE);
        verify(existing).setTransactionDate(DATE);
        verify(existing).setDescription("Updated description");
        verify(existing).setCategory(category);
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(categoryRepository).findById(CATEGORY_ID);
        verify(transactionRepository).save(existing);
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateTransaction_rejectsTransactionOwnedByAnotherUser() {
        // Arrange
        Transaction existing = Mockito.mock(Transaction.class);
        Transaction changes = validTransaction("87.65");
        User otherOwner = user(USER_ID + 1);
        when(existing.getUser()).thenReturn(otherOwner);
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(existing));

        // Act + Assert
        assertThrows(TransactionAccessDeniedException.class,
                () -> transactionService.updateTransaction(USER_ID, TRANSACTION_ID, changes, CATEGORY_ID));
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(existing).getUser();
        verifyNoInteractions(userRepository, categoryRepository);
        verifyNoMoreInteractions(transactionRepository);
    }

    @Test
    void deleteTransaction_deletesOwnedTransaction() {
        // Arrange
        Transaction existing = ownedTransaction(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(existing));

        // Act
        transactionService.deleteTransaction(USER_ID, TRANSACTION_ID);

        // Assert
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(transactionRepository).delete(existing);
    }

    @Test
    void deleteTransaction_rejectsTransactionOwnedByAnotherUser() {
        // Arrange
        Transaction existing = ownedTransaction(USER_ID + 1);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(existing));

        // Act + Assert
        assertThrows(TransactionAccessDeniedException.class,
                () -> transactionService.deleteTransaction(USER_ID, TRANSACTION_ID));
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(existing).getUser();
        verifyNoMoreInteractions(transactionRepository);
    }

    @Test
    void getTransactionsByUser_returnsUsersTransactions() {
        // Arrange
        List<Transaction> expected = List.of(Mockito.mock(Transaction.class));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findByUser_Id(USER_ID)).thenReturn(expected);

        // Act
        List<Transaction> result = transactionService.getTransactionsByUser(USER_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findByUser_Id(USER_ID);
    }

    @Test
    void getTransactionsByType_usesUserAndType() {
        // Arrange
        List<Transaction> expected = List.of(Mockito.mock(Transaction.class));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findByUser_IdAndTransactionType(USER_ID, TransactionType.INCOME)).thenReturn(expected);

        // Act
        List<Transaction> result = transactionService.getTransactionsByType(USER_ID, TransactionType.INCOME);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findByUser_IdAndTransactionType(USER_ID, TransactionType.INCOME);
    }

    @Test
    void getTransactionsByDateRange_usesUserAndInclusiveRange() {
        // Arrange
        LocalDate start = DATE.minusDays(3);
        LocalDate end = DATE.plusDays(4);
        List<Transaction> expected = List.of(Mockito.mock(Transaction.class));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findByUser_IdAndTransactionDateBetween(USER_ID, start, end)).thenReturn(expected);

        // Act
        List<Transaction> result = transactionService.getTransactionsByDateRange(USER_ID, start, end);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findByUser_IdAndTransactionDateBetween(USER_ID, start, end);
    }

    @Test
    void getRecentTransactions_usesTopTenDescendingRepositoryQuery() {
        // Arrange
        List<Transaction> expected = List.of(Mockito.mock(Transaction.class));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findTop10ByUser_IdOrderByTransactionDateDesc(USER_ID)).thenReturn(expected);

        // Act
        List<Transaction> result = transactionService.getRecentTransactions(USER_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findTop10ByUser_IdOrderByTransactionDateDesc(USER_ID);
    }

    @Test
    void getTotalIncome_returnsIncomeAggregate() {
        // Arrange
        BigDecimal expected = new BigDecimal("300.20");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME)).thenReturn(expected);

        // Act
        BigDecimal result = transactionService.getTotalIncome(USER_ID);

        // Assert
        assertEquals(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME);
    }

    @Test
    void getTotalExpenses_returnsExpenseAggregate() {
        // Arrange
        BigDecimal expected = new BigDecimal("112.45");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE)).thenReturn(expected);

        // Act
        BigDecimal result = transactionService.getTotalExpenses(USER_ID);

        // Assert
        assertEquals(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE);
    }

    @Test
    void getAvailableBalance_subtractsExpensesFromIncome() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME))
                .thenReturn(new BigDecimal("300.20"));
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("112.45"));

        // Act
        BigDecimal result = transactionService.getAvailableBalance(USER_ID);

        // Assert
        assertEquals(new BigDecimal("187.75"), result);
        verify(userRepository, org.mockito.Mockito.times(2)).findById(USER_ID);
        verify(transactionRepository).sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME);
        verify(transactionRepository).sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE);
    }

    @Test
    void retrievalAndAggregateMethods_handleEmptyAndNullAggregateResultsAsZero() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findByUser_Id(USER_ID)).thenReturn(List.of());
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME)).thenReturn(null);
        when(transactionRepository.sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE)).thenReturn(null);

        // Act
        List<Transaction> transactions = transactionService.getTransactionsByUser(USER_ID);
        BigDecimal income = transactionService.getTotalIncome(USER_ID);
        BigDecimal expenses = transactionService.getTotalExpenses(USER_ID);
        BigDecimal balance = transactionService.getAvailableBalance(USER_ID);

        // Assert
        assertEquals(List.of(), transactions);
        assertEquals(BigDecimal.ZERO, income);
        assertEquals(BigDecimal.ZERO, expenses);
        assertEquals(BigDecimal.ZERO, balance);
        verify(transactionRepository).findByUser_Id(USER_ID);
        verify(transactionRepository, org.mockito.Mockito.times(2))
                .sumAmountByUserAndTransactionType(USER_ID, TransactionType.INCOME);
        verify(transactionRepository, org.mockito.Mockito.times(2))
                .sumAmountByUserAndTransactionType(USER_ID, TransactionType.EXPENSE);
    }

    @Test
    void getTransactionById_returnsOwnedTransaction() {
        // Arrange
        Transaction expected = ownedTransaction(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(expected));

        // Act
        Transaction result = transactionService.getTransactionById(USER_ID, TRANSACTION_ID);

        // Assert
        assertSame(expected, result);
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(expected).getUser();
    }

    @Test
    void getTransactionById_throwsWhenTransactionDoesNotExist() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(TransactionNotFoundException.class,
                () -> transactionService.getTransactionById(USER_ID, TRANSACTION_ID));
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findById(TRANSACTION_ID);
    }

    @Test
    void getTransactionById_rejectsTransactionOwnedByAnotherUser() {
        // Arrange
        Transaction transaction = ownedTransaction(USER_ID + 1);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));
        when(transactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(transaction));

        // Act + Assert
        assertThrows(TransactionAccessDeniedException.class,
                () -> transactionService.getTransactionById(USER_ID, TRANSACTION_ID));
        verify(userRepository).findById(USER_ID);
        verify(transactionRepository).findById(TRANSACTION_ID);
        verify(transaction).getUser();
        verifyNoMoreInteractions(transactionRepository);
    }

    @Test
    void getTransactionsByDateRange_rejectsStartDateAfterEndDate() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactionsByDateRange(USER_ID, DATE.plusDays(1), DATE));
        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getTransactionsByDateRange_rejectsNullStartDate() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));

        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> transactionService.getTransactionsByDateRange(USER_ID, null, DATE));
        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void getTransactionsByDateRange_rejectsNullEndDate() {
        // Arrange
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(Mockito.mock(User.class)));

        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> transactionService.getTransactionsByDateRange(USER_ID, DATE, null));
        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void addIncomeTransaction_rejectsBlankTitle() {
        // Arrange
        Transaction transaction = transactionWithAmount("10.00");
        when(transaction.getTitle()).thenReturn("   ");

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID));
        verifyNoInteractions(userRepository, categoryRepository, transactionRepository);
    }

    @Test
    void addIncomeTransaction_rejectsNullTransactionDate() {
        // Arrange
        Transaction transaction = Mockito.mock(Transaction.class);
        when(transaction.getAmount()).thenReturn(new BigDecimal("10.00"));
        when(transaction.getTitle()).thenReturn("Test transaction");

        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> transactionService.addIncomeTransaction(USER_ID, transaction, CATEGORY_ID));
        verifyNoInteractions(userRepository, categoryRepository, transactionRepository);
    }
    private static Transaction transactionWithAmount(String amount) {
        Transaction transaction = Mockito.mock(Transaction.class);
        when(transaction.getAmount()).thenReturn(new BigDecimal(amount));
        return transaction;
    }
    private static Transaction validTransaction(String amount) {
        Transaction transaction = Mockito.mock(Transaction.class);
        when(transaction.getAmount()).thenReturn(new BigDecimal(amount));
        when(transaction.getTitle()).thenReturn("Test transaction");
        when(transaction.getTransactionDate()).thenReturn(DATE);
        return transaction;
    }

    private static User user(Long id) {
        User user = Mockito.mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }

    private static Category category(CategoryType type) {
        Category category = Mockito.mock(Category.class);
        when(category.getCategoryType()).thenReturn(type);
        return category;
    }

    private static Transaction ownedTransaction(Long ownerId) {
        Transaction transaction = Mockito.mock(Transaction.class);
        User owner = user(ownerId);
        when(transaction.getUser()).thenReturn(owner);
        return transaction;
    }
}






