package com.example.librarymanagement.repository;

import com.example.librarymanagement.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByStudent_Id(Long studentId);
    List<Transaction> findByBorrowing_Id(Long borrowingId);
    Optional<Transaction> findByBorrowing_IdAndStudent_IdAndTransNameAndTransDate(
            Long borrowingId,
            Long studentId,
            String transName,
            LocalDate transDate
    );
}
