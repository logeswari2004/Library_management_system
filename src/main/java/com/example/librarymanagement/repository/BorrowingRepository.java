package com.example.librarymanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.Borrowing;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    boolean existsByBook_IdAndDateReturnIsNull(Long bookId);
    Optional<Borrowing> findByStudent_IdAndBook_IdAndDateReturnIsNull(Long studentId, Long bookId);
    List<Borrowing> findByStudent_IdAndDateReturnIsNull(Long studentId);
}
