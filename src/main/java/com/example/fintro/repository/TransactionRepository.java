package com.example.fintro.repository;

import com.example.fintro.enums.TransactionType;
import com.example.fintro.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser_Id(Long userId);

    List<Transaction> findByUser_IdAndTransactionType(Long userId, TransactionType transactionType);

    List<Transaction> findByUser_IdAndTransactionDateBetween(
            Long userId, LocalDate startDate, LocalDate endDate);

    List<Transaction> findByUser_IdAndTransactionTypeAndTransactionDateBetween(
            Long userId, TransactionType transactionType, LocalDate startDate, LocalDate endDate);

    List<Transaction> findTop10ByUser_IdOrderByTransactionDateDesc(Long userId);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t "
            + "where t.user.id = :userId and t.transactionType = :transactionType")
    BigDecimal sumAmountByUserAndTransactionType(
            @Param("userId") Long userId,
            @Param("transactionType") TransactionType transactionType);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t "
            + "where t.user.id = :userId and t.transactionType = :transactionType "
            + "and t.transactionDate between :startDate and :endDate")
    BigDecimal sumAmountByUserAndTransactionTypeAndTransactionDateBetween(
            @Param("userId") Long userId,
            @Param("transactionType") TransactionType transactionType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}