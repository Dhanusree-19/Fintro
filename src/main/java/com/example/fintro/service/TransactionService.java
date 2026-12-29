package com.example.fintro.service;

import com.example.fintro.enums.TransactionType;
import com.example.fintro.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    Transaction addIncomeTransaction(Long userId, Transaction transaction, Long categoryId);

    Transaction addExpenseTransaction(Long userId, Transaction transaction, Long categoryId);

    Transaction updateTransaction(Long userId, Long transactionId, Transaction transaction, Long categoryId);

    void deleteTransaction(Long userId, Long transactionId);

    Transaction getTransactionById(Long userId, Long transactionId);

    List<Transaction> getTransactionsByUser(Long userId);

    List<Transaction> getTransactionsByType(Long userId, TransactionType transactionType);

    List<Transaction> getTransactionsByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    BigDecimal getTotalIncome(Long userId);

    BigDecimal getTotalExpenses(Long userId);

    BigDecimal getAvailableBalance(Long userId);

    List<Transaction> getRecentTransactions(Long userId);
}
