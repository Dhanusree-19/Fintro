package com.example.fintro.service;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.enums.TransactionType;
import com.example.fintro.model.Category;
import com.example.fintro.model.Transaction;
import com.example.fintro.model.User;
import com.example.fintro.repository.CategoryRepository;
import com.example.fintro.repository.TransactionRepository;
import com.example.fintro.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {
        this.transactionRepository = Objects.requireNonNull(transactionRepository, "transactionRepository must not be null");
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.categoryRepository = Objects.requireNonNull(categoryRepository, "categoryRepository must not be null");
    }

    @Override
    @Transactional
    public Transaction addIncomeTransaction(Long userId, Transaction transaction, Long categoryId) {
        return createTransaction(userId, transaction, categoryId, TransactionType.INCOME);
    }

    @Override
    @Transactional
    public Transaction addExpenseTransaction(Long userId, Transaction transaction, Long categoryId) {
        return createTransaction(userId, transaction, categoryId, TransactionType.EXPENSE);
    }

    private Transaction createTransaction(Long userId, Transaction transaction, Long categoryId, TransactionType type) {
        Objects.requireNonNull(transaction, "transaction must not be null");
        validateAmount(transaction.getAmount());
        validateTransactionFields(transaction);
        User user = findUser(userId);
        Category category = findCategory(categoryId, type);
        transaction.setUser(user);
        transaction.setCategory(category);
        transaction.setTransactionType(type);
        return transactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public Transaction updateTransaction(Long userId, Long transactionId, Transaction changes, Long categoryId) {
        Objects.requireNonNull(changes, "transaction must not be null");
        validateAmount(changes.getAmount());
        validateTransactionFields(changes);
        Transaction existing = findOwnedTransaction(userId, transactionId);
        TransactionType type = Objects.requireNonNull(changes.getTransactionType(), "transactionType must not be null");
        Category category = findCategory(categoryId, type);

        existing.setTitle(changes.getTitle());
        existing.setAmount(changes.getAmount());
        existing.setTransactionType(type);
        existing.setTransactionDate(changes.getTransactionDate());
        existing.setDescription(changes.getDescription());
        existing.setCategory(category);
        return transactionRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        findUser(userId);
        Transaction transaction = findOwnedTransaction(userId, transactionId);
        transactionRepository.delete(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Transaction getTransactionById(Long userId, Long transactionId) {
        findUser(userId);
        return findOwnedTransaction(userId, transactionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByUser(Long userId) {
        findUser(userId);
        return transactionRepository.findByUser_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByType(Long userId, TransactionType transactionType) {
        findUser(userId);
        Objects.requireNonNull(transactionType, "transactionType must not be null");
        return transactionRepository.findByUser_IdAndTransactionType(userId, transactionType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        findUser(userId);
        validateDateRange(startDate, endDate);
        return transactionRepository.findByUser_IdAndTransactionDateBetween(userId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalIncome(Long userId) {
        findUser(userId);
        return Objects.requireNonNullElse(
                transactionRepository.sumAmountByUserAndTransactionType(userId, TransactionType.INCOME),
                BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenses(Long userId) {
        findUser(userId);
        return Objects.requireNonNullElse(
                transactionRepository.sumAmountByUserAndTransactionType(userId, TransactionType.EXPENSE),
                BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAvailableBalance(Long userId) {
        return getTotalIncome(userId).subtract(getTotalExpenses(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getRecentTransactions(Long userId) {
        findUser(userId);
        return transactionRepository.findTop10ByUser_IdOrderByTransactionDateDesc(userId);
    }

    private User findUser(Long userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private Category findCategory(Long categoryId, TransactionType transactionType) {
        Objects.requireNonNull(categoryId, "categoryId must not be null");
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
        CategoryType expectedType = transactionType == TransactionType.INCOME
                ? CategoryType.INCOME : CategoryType.EXPENSE;
        if (category.getCategoryType() != expectedType) {
            throw new CategoryTypeMismatchException(transactionType, expectedType);
        }
        return category;
    }

    private Transaction findOwnedTransaction(Long userId, Long transactionId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
        if (!transaction.getUser().getId().equals(userId)) {
            throw new TransactionAccessDeniedException(transactionId);
        }
        return transaction;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException();
        }
    }

    private void validateTransactionFields(Transaction transaction) {
        if (transaction.getTitle() == null || transaction.getTitle().isBlank()) {
            throw new IllegalArgumentException("transaction title must not be blank");
        }
        Objects.requireNonNull(transaction.getTransactionDate(), "transactionDate must not be null");
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
    }

    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(Long id) { super("User not found with id: " + id); }
    }

    public static class CategoryNotFoundException extends RuntimeException {
        public CategoryNotFoundException(Long id) { super("Category not found with id: " + id); }
    }

    public static class TransactionNotFoundException extends RuntimeException {
        public TransactionNotFoundException(Long id) { super("Transaction not found with id: " + id); }
    }

    public static class TransactionAccessDeniedException extends RuntimeException {
        public TransactionAccessDeniedException(Long id) { super("Transaction does not belong to the requested user: " + id); }
    }

    public static class InvalidTransactionAmountException extends RuntimeException {
        public InvalidTransactionAmountException() { super("Transaction amount must be greater than zero"); }
    }

    public static class CategoryTypeMismatchException extends RuntimeException {
        public CategoryTypeMismatchException(TransactionType transactionType, CategoryType expectedType) {
            super(transactionType + " transactions require a " + expectedType + " category");
        }
    }
}
